package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

/**
 * User profile table.
 * Sensitive PII Notice: [cnic] and [cnicPhotoUri] represent highly sensitive citizen identifiers.
 * Must be stored in restricted, access-controlled storage in production and never logged or exposed in public buckets.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val cnic: String,
    val cnicPhotoUri: String = "",
    val phone: String,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val areaId: String = "",
    val areaName: String = "",
    val profession: String = "",
    val yearsExperience: Int = 0,
    val verificationStatus: String = STATUS_PENDING, // "pending_verification", "verified", "rejected"
    val xp: Int = 0,
    val level: String = "Heritage Trainee",
    val role: String = ROLE_CITIZEN, // "CITIZEN", "GOVERNMENT"
    val rating: Float = 0.0f
) {
    companion object {
        const val STATUS_PENDING = "pending_verification"
        const val STATUS_VERIFIED = "verified"
        const val STATUS_REJECTED = "rejected"

        const val ROLE_CITIZEN = "CITIZEN"
        const val ROLE_GOVERNMENT = "GOVERNMENT"
    }
}

/**
 * Government Union Council Area boundary table.
 */
@Entity(tableName = "areas")
data class AreaEntity(
    @PrimaryKey val id: String,
    val name: String,
    val centerLat: Double,
    val centerLng: Double,
    val radiusKm: Double,
    val code: String = ""
)

/**
 * Daily craft & culture task assigned to a citizen.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val date: String, // e.g. "2026-08-08"
    val heading: String,
    val fullText: String,
    val expiryTimeMillis: Long,
    val isSubmitted: Boolean = false
)

/**
 * Citizen submission for a daily task.
 */
@Entity(tableName = "submissions")
data class SubmissionEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val userId: String,
    val userName: String,
    val userProfession: String,
    val submittedText: String,
    val timestamp: Long,
    val xpAwarded: Int = 100
)

/**
 * Weekly AI analysis and escalation report table.
 */
@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val areaId: String,
    val weekIdentifier: String,
    val generatedTimestamp: Long,
    val perStoryAnalysisJson: String,
    val escalationReviewJson: String,
    val summaryText: String
)

@JsonClass(generateAdapter = true)
data class StoryAnalysis(
    val submissionId: String,
    val userName: String,
    val userProfession: String,
    val verbatimText: String,
    val tags: List<String>,
    val userFraming: String,
    val aiCulturalImpactCritique: String
)

@JsonClass(generateAdapter = true)
data class EscalationRecommendation(
    val submissionId: String,
    val userName: String,
    val userProfession: String,
    val isRecommended: Boolean,
    val justification: String
)
