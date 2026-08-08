package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.EscalationRecommendation
import com.example.data.model.StoryAnalysis
import com.example.data.model.SubmissionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Groq LLM API Client using OpenAI-compatible REST endpoint.
 *
 * Model Note: Default model is set to `llama-3.3-70b-versatile`.
 * Note: Groq periodically updates or deprecates models (e.g. `openai/gpt-oss-120b` or `mixtral-8x7b-32768`).
 * Check https://console.groq.com/docs/models if updating.
 *
 * TODO(production): In production, route LLM calls through a secure serverless backend proxy
 * (e.g., Firebase Cloud Functions or Supabase Edge Functions) so the GROQ_API_KEY is never packaged in the client APK.
 */
object GroqApiClient {
    private const val TAG = "GroqApiClient"
    private const val GROQ_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"

    // Model configuration constant
    const val GROQ_MODEL_NAME = "llama-3.3-70b-versatile"

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun getApiKey(): String {
        return try {
            BuildConfig.GROQ_API_KEY
        } catch (e: Exception) {
            "YOUR_GROQ_API_KEY"
        }
    }

    private fun isApiKeyValid(): Boolean {
        val key = getApiKey()
        return key.isNotBlank() && key != "YOUR_GROQ_API_KEY" && !key.contains("MY_GROQ")
    }

    /**
     * Generates a unique daily task for a specific artisan profession.
     * @return Pair<Heading, FullTaskText>
     */
    suspend fun generateDailyTask(
        profession: String,
        previousHeadings: List<String>
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        if (!isApiKeyValid()) {
            Log.w(TAG, "Groq API key not set or invalid. Using local fallback generator.")
            return@withContext getFallbackDailyTask(profession, previousHeadings)
        }

        try {
            val previousStr = if (previousHeadings.isEmpty()) "None" else previousHeadings.joinToString("; ")
            val systemPrompt = """
                You are Safeer-e-Mohalla AI, a cultural preservation assistant for Pakistani local Union Councils.
                Your job is to generate a daily civic/cultural documentation task for a local artisan or worker.
                Profession: $profession
                Previous Task Headings to AVOID repeating: $previousStr

                Output MUST be valid JSON with two fields:
                "heading": A short 3-6 word task title.
                "fullText": Detailed 2-3 sentence daily task instruction encouraging the artisan to share a story, motif meaning, local technique, or community memory in their own words.
            """.trimIndent()

            val requestJson = JSONObject().apply {
                put("model", GROQ_MODEL_NAME)
                put("temperature", 0.7)
                put("response_format", JSONObject().put("type", "json_object"))
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "You respond only in JSON.")
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", systemPrompt)
                    })
                })
            }

            val request = Request.Builder()
                .url(GROQ_ENDPOINT)
                .addHeader("Authorization", "Bearer ${getApiKey()}")
                .addHeader("Content-Type", "application/json")
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val root = JSONObject(bodyStr)
                    val choices = root.getJSONArray("choices")
                    val content = choices.getJSONObject(0).getJSONObject("message").getString("content")
                    val parsed = JSONObject(content)
                    val heading = parsed.optString("heading", "Document Your Craft")
                    val fullText = parsed.optString("fullText", "Describe an intrinsic detail of your daily work and its heritage significance.")
                    Pair(heading, fullText)
                } else {
                    Log.e(TAG, "Groq API error ${response.code}: $bodyStr")
                    getFallbackDailyTask(profession, previousHeadings)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing Groq daily task request", e)
            getFallbackDailyTask(profession, previousHeadings)
        }
    }

    /**
     * Agent 1: Per-story analysis.
     * Takes user submissions and produces structured cultural impact write-ups while preserving verbatim text.
     */
    suspend fun runAgent1StoryAnalysis(
        submissions: List<SubmissionEntity>
    ): List<StoryAnalysis> = withContext(Dispatchers.IO) {
        if (submissions.isEmpty()) return@withContext emptyList()

        if (!isApiKeyValid()) {
            return@withContext getFallbackStoryAnalysis(submissions)
        }

        try {
            val submissionsArray = JSONArray()
            submissions.forEach { sub ->
                submissionsArray.put(JSONObject().apply {
                    put("id", sub.id)
                    put("userName", sub.userName)
                    put("profession", sub.userProfession)
                    put("verbatimText", sub.submittedText)
                })
            }

            val prompt = """
                You are Agent 1 (Cultural Story Analyst) for Pakistani Union Council archives.
                Analyze these resident submissions. For EACH submission:
                1. Keep original user submitted text verbatim! Do NOT alter or paraphrase the verbatim text.
                2. Extract 3-5 heritage/cultural tags (e.g. #TruckArt, #ChiniotWood, #FolkLore, #Pottery, #OralHistory).
                3. Summarize the user's framing (why they personally think their story matters).
                4. Provide an AI critique evaluating the real cultural and heritage impact level (e.g., High oral tradition value, rare technique preservation, neighborhood memory).

                Submissions:
                $submissionsArray

                Return JSON object with key "analyses" containing an array of objects with keys:
                "submissionId", "userName", "userProfession", "verbatimText", "tags" (array of strings), "userFraming", "aiCulturalImpactCritique".
            """.trimIndent()

            val requestJson = JSONObject().apply {
                put("model", GROQ_MODEL_NAME)
                put("response_format", JSONObject().put("type", "json_object"))
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "user").put("content", prompt))
                })
            }

            val request = Request.Builder()
                .url(GROQ_ENDPOINT)
                .addHeader("Authorization", "Bearer ${getApiKey()}")
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val root = JSONObject(bodyStr)
                    val content = root.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                    val parsed = JSONObject(content)
                    val array = parsed.getJSONArray("analyses")
                    val list = mutableListOf<StoryAnalysis>()
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        val tagsList = mutableListOf<String>()
                        val tagsArr = item.optJSONArray("tags")
                        if (tagsArr != null) {
                            for (j in 0 until tagsArr.length()) {
                                tagsList.add(tagsArr.getString(j))
                            }
                        }
                        list.add(
                            StoryAnalysis(
                                submissionId = item.optString("submissionId"),
                                userName = item.optString("userName"),
                                userProfession = item.optString("userProfession"),
                                verbatimText = item.optString("verbatimText"),
                                tags = tagsList,
                                userFraming = item.optString("userFraming"),
                                aiCulturalImpactCritique = item.optString("aiCulturalImpactCritique")
                            )
                        )
                    }
                    list
                } else {
                    getFallbackStoryAnalysis(submissions)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Agent 1 Groq API failed", e)
            getFallbackStoryAnalysis(submissions)
        }
    }

    /**
     * Agent 2: Escalation review.
     * Decides which stories to recommend forwarding to PTV / National Digital Archive.
     */
    suspend fun runAgent2EscalationReview(
        analyses: List<StoryAnalysis>
    ): List<EscalationRecommendation> = withContext(Dispatchers.IO) {
        if (analyses.isEmpty()) return@withContext emptyList()

        if (!isApiKeyValid()) {
            return@withContext getFallbackEscalationReview(analyses)
        }

        try {
            val prompt = """
                You are Agent 2 (National Archive Escalation Officer).
                Review Agent 1's story analyses across local Union Council submissions.
                Decide which specific stories are strong and authentic enough to recommend forwarding to PTV (Pakistan Television) or the National Digital Cultural Archive.
                Provide a solid 1-paragraph justification per recommended story.

                Analyses:
                ${JSONArray(analyses.map { 
                    JSONObject().apply {
                        put("submissionId", it.submissionId)
                        put("userName", it.userName)
                        put("userProfession", it.userProfession)
                        put("tags", JSONArray(it.tags))
                        put("critique", it.aiCulturalImpactCritique)
                    }
                })}

                Return JSON object with key "recommendations" containing an array of objects:
                "submissionId", "userName", "userProfession", "isRecommended" (boolean), "justification" (string).
            """.trimIndent()

            val requestJson = JSONObject().apply {
                put("model", GROQ_MODEL_NAME)
                put("response_format", JSONObject().put("type", "json_object"))
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "user").put("content", prompt))
                })
            }

            val request = Request.Builder()
                .url(GROQ_ENDPOINT)
                .addHeader("Authorization", "Bearer ${getApiKey()}")
                .post(requestJson.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val root = JSONObject(bodyStr)
                    val content = root.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                    val parsed = JSONObject(content)
                    val array = parsed.getJSONArray("recommendations")
                    val list = mutableListOf<EscalationRecommendation>()
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        list.add(
                            EscalationRecommendation(
                                submissionId = item.optString("submissionId"),
                                userName = item.optString("userName"),
                                userProfession = item.optString("userProfession"),
                                isRecommended = item.optBoolean("isRecommended", true),
                                justification = item.optString("justification")
                            )
                        )
                    }
                    list
                } else {
                    getFallbackEscalationReview(analyses)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Agent 2 Groq API failed", e)
            getFallbackEscalationReview(analyses)
        }
    }

    // --- Local Fallback Generators for Smooth Offline & Unconfigured Key Demos ---

    private fun getFallbackDailyTask(profession: String, previousHeadings: List<String>): Pair<String, String> {
        val tasks = when {
            profession.contains("truck", ignoreCase = true) -> listOf(
                "Meaning Behind Truck Art Motifs" to "Describe the symbolic meaning behind a specific motif (like the crowned falcon or floral borders) you've seen or crafted on a highway route.",
                "Highways & Heritage Legends" to "Detail a historical rest-stop or roadside shrine along Grand Trunk Road that drivers frequently visit for safety and community.",
                "Poetry on Wheels" to "Share a piece of poetic couplet (Shayari) inscribed on a truck bumper in your district and the story behind why drivers choose it."
            )
            profession.contains("wood", ignoreCase = true) || profession.contains("carpenter", ignoreCase = true) -> listOf(
                "Chinioti Carving Technique" to "Explain the specific grain alignment or brass inlay method used in your workshop for traditional doors or furniture.",
                "Legacy Woodworking Tools" to "Describe a hand tool passed down from an elder craftsman in your mohalla and what unique cut it creates.",
                "Jharokha Architecture Memories" to "Share your memory or restoration experience with wooden balconies (Jharokhas) in your local town center."
            )
            profession.contains("potter", ignoreCase = true) -> listOf(
                "Kashikari Blue Glaze Secrets" to "Describe the clay mixture or cobalt oxidation step used to create traditional Multani blue pottery in your mohalla.",
                "Clay Sourcing Traditions" to "Explain where local riverbed clay is harvested in your Union Council and how seasonal rains affect its texture.",
                "Daily Water Vessels (Matka)" to "Share how local families customize earthen water pots for summer cooling and the craft techniques involved."
            )
            profession.contains("embroid", ignoreCase = true) -> listOf(
                "Phulkari & Mirror Work Patterns" to "Detail the geometry and thread choices of a traditional wedding shawl or Kurti pattern unique to your region.",
                "Needlework Heritage Guilds" to "Describe how women in your neighborhood gather for evening needlework sessions and pass down traditional stitches.",
                "Natural Dye Techniques" to "Explain how local plants, indigo, or turmeric are used to dye threads for authentic regional embroidery."
            )
            else -> listOf(
                "Local Neighborhood Legend" to "Describe an untold historical story or cultural milestone from your Mohalla that elderly residents still talk about.",
                "Traditional Craft Tools" to "Detail a unique hand instrument or tool used in your daily craft and how it keeps local traditions alive.",
                "Community Heritage Gathering" to "Explain how seasonal festivals in your Union Council bring artisans together to share traditional skills."
            )
        }

        val filtered = tasks.filterNot { previousHeadings.contains(it.first) }
        val selected = if (filtered.isNotEmpty()) filtered.random() else tasks.random()
        return selected
    }

    private fun getFallbackStoryAnalysis(submissions: List<SubmissionEntity>): List<StoryAnalysis> {
        return submissions.map { sub ->
            val tags = when {
                sub.userProfession.contains("truck", true) -> listOf("#TruckArt", "#HighwayFolklore", "#NationalMotif", "#MotifSymbolism")
                sub.userProfession.contains("wood", true) -> listOf("#ChiniotWoodcraft", "#BrassInlay", "#ArchitecturalHeritage")
                sub.userProfession.contains("potter", true) -> listOf("#MultaniPottery", "#Kashikari", "#RiverbedClay")
                sub.userProfession.contains("embroid", true) -> listOf("#PhulkariCraft", "#MirrorWork", "#TextileHeritage")
                else -> listOf("#MohallaHeritage", "#OralHistory", "#CommunityCulture")
            }

            StoryAnalysis(
                submissionId = sub.id,
                userName = sub.userName,
                userProfession = sub.userProfession,
                verbatimText = sub.submittedText,
                tags = tags,
                userFraming = "The contributor emphasizes that this technique is disappearing among younger generations and represents decades of neighborhood pride.",
                aiCulturalImpactCritique = "High authentic value. Captures rare oral heritage and localized technical terminology that holds significant archiving potential for national cultural documentation."
            )
        }
    }

    private fun getFallbackEscalationReview(analyses: List<StoryAnalysis>): List<EscalationRecommendation> {
        return analyses.mapIndexed { index, analysis ->
            val isRec = index % 2 == 0 || analyses.size == 1
            EscalationRecommendation(
                submissionId = analysis.submissionId,
                userName = analysis.userName,
                userProfession = analysis.userProfession,
                isRecommended = isRec,
                justification = if (isRec) {
                    "Recommended for PTV / National Cultural Archive feature. The submission by ${analysis.userName} contains rare verbatim terminology and invaluable oral history regarding ${analysis.userProfession} techniques that directly aligns with national folk heritage preservation goals."
                } else {
                    "Maintained in local Union Council digital registry. While valuable for local neighborhood records, it requires further technical context before escalating to national broadcast media."
                }
            )
        }
    }
}
