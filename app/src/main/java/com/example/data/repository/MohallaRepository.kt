package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.GroqApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class MohallaRepository(
    private val userDao: UserDao,
    private val areaDao: AreaDao,
    private val taskDao: TaskDao,
    private val submissionDao: SubmissionDao,
    private val reportDao: ReportDao,
    private val preferencesManager: PreferencesManager
) {
    val themeModeFlow: Flow<String> = preferencesManager.themeModeFlow
    val languageFlow: Flow<String> = preferencesManager.languageFlow
    val currentUserIdFlow: Flow<String> = preferencesManager.currentUserIdFlow
    val currentRoleFlow: Flow<String> = preferencesManager.currentRoleFlow
    val whatsappOfficerNumberFlow: Flow<String> = preferencesManager.whatsappOfficerNumberFlow

    fun getUserByIdFlow(userId: String): Flow<UserEntity?> = userDao.getUserByIdFlow(userId)
    suspend fun getUserById(userId: String): UserEntity? = userDao.getUserById(userId)

    val allCitizensFlow: Flow<List<UserEntity>> = userDao.getAllCitizensFlow()
    val pendingCitizensFlow: Flow<List<UserEntity>> = userDao.getPendingCitizensFlow()
    val allAreasFlow: Flow<List<AreaEntity>> = areaDao.getAllAreasFlow()
    val allSubmissionsFlow: Flow<List<SubmissionEntity>> = submissionDao.getAllSubmissionsFlow()
    val allReportsFlow: Flow<List<ReportEntity>> = reportDao.getAllReportsFlow()

    fun getTasksForUserFlow(userId: String): Flow<List<TaskEntity>> = taskDao.getTasksForUserFlow(userId)
    fun getSubmissionsForUserFlow(userId: String): Flow<List<SubmissionEntity>> = submissionDao.getSubmissionsForUserFlow(userId)

    suspend fun setThemeMode(mode: String) = preferencesManager.setThemeMode(mode)
    suspend fun setLanguage(lang: String) = preferencesManager.setLanguage(lang)
    suspend fun setUserSession(userId: String, role: String) = preferencesManager.setUserSession(userId, role)
    suspend fun setWhatsappOfficerNumber(number: String) = preferencesManager.setWhatsappOfficerNumber(number)
    suspend fun clearSession() = preferencesManager.clearSession()

    // Citizen Registration
    suspend fun registerCitizen(
        name: String,
        cnic: String,
        cnicPhotoUri: String,
        phone: String,
        lat: Double?,
        lng: Double?,
        areaId: String,
        areaName: String,
        profession: String,
        yearsExperience: Int
    ): UserEntity = withContext(Dispatchers.IO) {
        val id = "user_${System.currentTimeMillis()}"
        val newUser = UserEntity(
            id = id,
            name = name,
            cnic = cnic,
            cnicPhotoUri = cnicPhotoUri,
            phone = phone,
            locationLat = lat,
            locationLng = lng,
            areaId = areaId,
            areaName = areaName,
            profession = profession,
            yearsExperience = yearsExperience,
            verificationStatus = UserEntity.STATUS_PENDING,
            xp = 0,
            level = "Heritage Trainee",
            role = UserEntity.ROLE_CITIZEN,
            rating = 0.0f
        )
        userDao.insertOrUpdateUser(newUser)
        preferencesManager.setUserSession(id, UserEntity.ROLE_CITIZEN)
        newUser
    }

    // Government Verification
    suspend fun verifyCitizen(userId: String, isApproved: Boolean) = withContext(Dispatchers.IO) {
        val status = if (isApproved) UserEntity.STATUS_VERIFIED else UserEntity.STATUS_REJECTED
        userDao.updateVerificationStatus(userId, status)
    }

    // Update Rating
    suspend fun updateCitizenRating(userId: String, rating: Float) = withContext(Dispatchers.IO) {
        userDao.updateRating(userId, rating)
    }

    // Task Generation
    suspend fun generateDailyTaskForUser(userId: String): TaskEntity = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: throw IllegalArgumentException("User not found")
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Check if task exists for today
        val existing = taskDao.getTaskForUserAndDate(userId, todayStr)
        if (existing != null) return@withContext existing

        val previousHeadings = taskDao.getPreviousHeadingsForUser(userId)
        val (heading, fullText) = GroqApiClient.generateDailyTask(user.profession, previousHeadings)

        // Expiry at 11:59 PM today
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }

        val newTask = TaskEntity(
            id = "task_${System.currentTimeMillis()}",
            userId = userId,
            date = todayStr,
            heading = heading,
            fullText = fullText,
            expiryTimeMillis = calendar.timeInMillis,
            isSubmitted = false
        )
        taskDao.insertOrUpdateTask(newTask)
        newTask
    }

    // Task Submission
    suspend fun submitTaskResponse(
        taskId: String,
        userId: String,
        submittedText: String
    ): SubmissionEntity = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: throw IllegalArgumentException("User not found")
        val timestamp = System.currentTimeMillis()

        // Verification Guard for Gamification (XP)
        val isVerified = user.verificationStatus == UserEntity.STATUS_VERIFIED
        val xpToAward = if (isVerified) 100 else 0

        val submission = SubmissionEntity(
            id = "sub_${System.currentTimeMillis()}",
            taskId = taskId,
            userId = userId,
            userName = user.name,
            userProfession = user.profession,
            submittedText = submittedText,
            timestamp = timestamp,
            xpAwarded = xpToAward
        )

        submissionDao.insertSubmission(submission)
        taskDao.markSubmitted(taskId)

        if (xpToAward > 0) {
            userDao.addXp(userId, xpToAward)
        }

        submission
    }

    // Area setup
    suspend fun saveArea(name: String, centerLat: Double, centerLng: Double, radiusKm: Double): AreaEntity = withContext(Dispatchers.IO) {
        val area = AreaEntity(
            id = "area_uc12",
            name = name,
            centerLat = centerLat,
            centerLng = centerLng,
            radiusKm = radiusKm,
            code = "UC12"
        )
        areaDao.insertOrUpdateArea(area)
        area
    }

    // Government AI Analysis & Weekly Report Generation
    suspend fun runWeeklyAiAnalysis(areaId: String): ReportEntity = withContext(Dispatchers.IO) {
        val submissions = submissionDao.getAllSubmissions()

        // Pass 1: Agent 1 Story Analysis
        val storyAnalyses = GroqApiClient.runAgent1StoryAnalysis(submissions)

        // Pass 2: Agent 2 Escalation Review
        val escalationRecs = GroqApiClient.runAgent2EscalationReview(storyAnalyses)

        // Format summary text preserving verbatim user texts
        val summaryBuilder = StringBuilder()
        summaryBuilder.append("MOHALLA MIND - WEEKLY CULTURAL HERITAGE REPORT\n")
        summaryBuilder.append("Union Council Area ID: $areaId\n")
        summaryBuilder.append("Generated Date: ${SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())}\n")
        summaryBuilder.append("Total Submissions Reviewed: ${submissions.size}\n\n")

        summaryBuilder.append("=== VERBATIM CULTURAL SUBMISSIONS & AGENT 1 ANALYSIS ===\n")
        storyAnalyses.forEachIndexed { idx, analysis ->
            summaryBuilder.append("${idx + 1}. Contributor: ${analysis.userName} (${analysis.userProfession})\n")
            summaryBuilder.append("   Tags: ${analysis.tags.joinToString(", ")}\n")
            summaryBuilder.append("   VERBATIM USER STORY:\n   \"${analysis.verbatimText}\"\n")
            summaryBuilder.append("   User Framing: ${analysis.userFraming}\n")
            summaryBuilder.append("   AI Cultural Impact Critique: ${analysis.aiCulturalImpactCritique}\n\n")
        }

        summaryBuilder.append("=== AGENT 2 NATIONAL ARCHIVE ESCALATION RECOMMENDATIONS ===\n")
        escalationRecs.forEachIndexed { idx, rec ->
            val recStatus = if (rec.isRecommended) "RECOMMENDED FOR PTV / NATIONAL ARCHIVE" else "KEPT IN LOCAL UC DIGITAL REGISTRY"
            summaryBuilder.append("${idx + 1}. ${rec.userName} (${rec.userProfession}) -> $recStatus\n")
            summaryBuilder.append("   Justification: ${rec.justification}\n\n")
        }

        val storyAnalysesJson = JSONArray().apply {
            storyAnalyses.forEach { item ->
                put(JSONObject().apply {
                    put("submissionId", item.submissionId)
                    put("userName", item.userName)
                    put("userProfession", item.userProfession)
                    put("verbatimText", item.verbatimText)
                    put("tags", JSONArray(item.tags))
                    put("userFraming", item.userFraming)
                    put("aiCulturalImpactCritique", item.aiCulturalImpactCritique)
                })
            }
        }.toString()

        val escalationRecsJson = JSONArray().apply {
            escalationRecs.forEach { item ->
                put(JSONObject().apply {
                    put("submissionId", item.submissionId)
                    put("userName", item.userName)
                    put("userProfession", item.userProfession)
                    put("isRecommended", item.isRecommended)
                    put("justification", item.justification)
                })
            }
        }.toString()

        val report = ReportEntity(
            id = "rep_${System.currentTimeMillis()}",
            areaId = areaId,
            weekIdentifier = "Week of ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())}",
            generatedTimestamp = System.currentTimeMillis(),
            perStoryAnalysisJson = storyAnalysesJson,
            escalationReviewJson = escalationRecsJson,
            summaryText = summaryBuilder.toString()
        )

        reportDao.insertReport(report)
        report
    }

    // Seed Demo Data for zero-friction hackathon testing
    suspend fun seedDemoData() = withContext(Dispatchers.IO) {
        // 1. Seed Area
        val uc12Area = AreaEntity(
            id = "area_uc12",
            name = "UC-12, Model Town, Lahore",
            centerLat = 31.4822,
            centerLng = 74.3210,
            radiusKm = 3.5,
            code = "UC12-LHR"
        )
        areaDao.insertOrUpdateArea(uc12Area)

        // 2. Seed Government Operator Account
        val govUser = UserEntity(
            id = "gov_admin",
            name = "Operator Tariq Mahmood",
            cnic = "35202-1234567-1",
            cnicPhotoUri = "android.resource://com.example/drawable/ic_launcher_foreground",
            phone = "+923001234567",
            locationLat = 31.4822,
            locationLng = 74.3210,
            areaId = "area_uc12",
            areaName = "UC-12, Model Town, Lahore",
            profession = "Union Council Secretary",
            yearsExperience = 12,
            verificationStatus = UserEntity.STATUS_VERIFIED,
            xp = 500,
            level = "Senior Administrator",
            role = UserEntity.ROLE_GOVERNMENT,
            rating = 5.0f
        )
        userDao.insertOrUpdateUser(govUser)

        // 3. Seed 5 Citizen Profiles (Truck Driver, Painter, Woodworker, Embroiderer, Potter)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val expiryMillis = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis

        val citizens = listOf(
            UserEntity(
                id = "user_truck_driver",
                name = "Ustadh Rashid Khan",
                cnic = "35201-9876543-1",
                cnicPhotoUri = "sample_cnic_truck.png",
                phone = "+923019876543",
                locationLat = 31.4830,
                locationLng = 74.3220,
                areaId = "area_uc12",
                areaName = "UC-12, Model Town, Lahore",
                profession = "Truck Art Master",
                yearsExperience = 22,
                verificationStatus = UserEntity.STATUS_VERIFIED,
                xp = 400,
                level = "Master Preservationist",
                role = UserEntity.ROLE_CITIZEN,
                rating = 4.8f
            ),
            UserEntity(
                id = "user_woodworker",
                name = "Mian Ahmad Woodcraft",
                cnic = "35202-4567890-3",
                cnicPhotoUri = "sample_cnic_wood.png",
                phone = "+923024567890",
                locationLat = 31.4815,
                locationLng = 74.3205,
                areaId = "area_uc12",
                areaName = "UC-12, Model Town, Lahore",
                profession = "Chinioti Wood Carver",
                yearsExperience = 18,
                verificationStatus = UserEntity.STATUS_VERIFIED,
                xp = 300,
                level = "Culture Chronicler",
                role = UserEntity.ROLE_CITIZEN,
                rating = 4.6f
            ),
            UserEntity(
                id = "user_potter",
                name = "Shahid Multani Potter",
                cnic = "35203-1122334-5",
                cnicPhotoUri = "sample_cnic_potter.png",
                phone = "+923031122334",
                locationLat = 31.4828,
                locationLng = 74.3215,
                areaId = "area_uc12",
                areaName = "UC-12, Model Town, Lahore",
                profession = "Kashikari Blue Potter",
                yearsExperience = 15,
                verificationStatus = UserEntity.STATUS_VERIFIED,
                xp = 250,
                level = "Culture Chronicler",
                role = UserEntity.ROLE_CITIZEN,
                rating = 4.7f
            ),
            UserEntity(
                id = "user_embroiderer",
                name = "Bano Begum",
                cnic = "35204-5566778-9",
                cnicPhotoUri = "sample_cnic_embroidery.png",
                phone = "+923045566778",
                locationLat = 31.4800,
                locationLng = 74.3190,
                areaId = "area_uc12",
                areaName = "UC-12, Model Town, Lahore",
                profession = "Phulkari Embroidery Artisan",
                yearsExperience = 25,
                verificationStatus = UserEntity.STATUS_VERIFIED,
                xp = 500,
                level = "Grand Heritage Artisan",
                role = UserEntity.ROLE_CITIZEN,
                rating = 4.9f
            ),
            UserEntity(
                id = "user_painter",
                name = "Zubair Miniature Painter",
                cnic = "35205-9988776-2",
                cnicPhotoUri = "sample_cnic_painter.png",
                phone = "+923059988776",
                locationLat = 31.4850,
                locationLng = 74.3250,
                areaId = "area_uc12",
                areaName = "UC-12, Model Town, Lahore",
                profession = "Mughal Miniature Painter",
                yearsExperience = 10,
                verificationStatus = UserEntity.STATUS_PENDING, // Pending verification for review demo!
                xp = 100,
                level = "Heritage Trainee",
                role = UserEntity.ROLE_CITIZEN,
                rating = 4.2f
            )
        )

        citizens.forEach { user -> userDao.insertOrUpdateUser(user) }

        // Seed Tasks and Submissions for the verified citizens
        val sampleTasksAndSubs = listOf(
            Triple(
                "user_truck_driver",
                "Falcon Crown & Highway Motifs",
                "Describe the symbolic meaning behind the crowned falcon on highway trucks and why drivers choose it."
            ) to "The crowned falcon painted on truck cabin doors represents speed, vigilance, and divine protection along the long desert highways between Karachi and Peshawar. I painted this emblem on over 80 Bedford trucks in Lahore's Badami Bagh truck yard.",

            Triple(
                "user_woodworker",
                "Jharokha Brass Inlay Method",
                "Detail the traditional brass wire inlay technique used on Chinioti dark rosewood frames."
            ) to "We groove the seasoned Sheesham wood with fine hand chisels, then hammer pure brass wire into the tracks before polishing with walnut husk oil. This technique originated 200 years ago in Chiniot and prevents warping in extreme heat.",

            Triple(
                "user_potter",
                "Cobalt Oxide Kashikari Glaze",
                "Explain how Multani blue pottery glaze achieves its deep sapphire hue."
            ) to "The deep blue glaze is created by grinding natural cobalt ore sourced from Baluchistan into copper slag and quartz powder. Fire at 1100°C gives Kashikari tiles their weather-resistant gloss that lasts centuries on shrines.",

            Triple(
                "user_embroiderer",
                "Phulkari Floral Memory Stitches",
                "Detail the geometric silk thread counts used in Punjabi Phulkari shawls."
            ) to "Phulkari shawls are embroidered from the reverse side using untwisted silk thread (Pat) on coarse handwoven cotton (Khaddar). Every motif—like the Marigold or Peacock—tells a story of a daughter's wedding blessings."
        )

        sampleTasksAndSubs.forEachIndexed { idx, pair ->
            val (userInfo, submittedText) = pair
            val (uId, heading, fullText) = userInfo
            val user = citizens.find { it.id == uId }!!

            val taskId = "task_demo_$idx"
            val subId = "sub_demo_$idx"

            val task = TaskEntity(
                id = taskId,
                userId = uId,
                date = todayStr,
                heading = heading,
                fullText = fullText,
                expiryTimeMillis = expiryMillis,
                isSubmitted = true
            )
            taskDao.insertOrUpdateTask(task)

            val sub = SubmissionEntity(
                id = subId,
                taskId = taskId,
                userId = uId,
                userName = user.name,
                userProfession = user.profession,
                submittedText = submittedText,
                timestamp = System.currentTimeMillis() - (idx * 3600000L)
            )
            submissionDao.insertSubmission(sub)
        }
    }
}
