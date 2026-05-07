package com.example.plannerpro.data.mock

data class UserProfile(
    val name: String = "",
    val educationLevel: String = "",
    val interests: Set<String> = emptySet(),
    val careerGoal: String = "",
    val skillLevel: Int = 3,
    val studyDateLabel: String = "Not set",
    val studyTimeLabel: String = "Not set",
)

data class ResourceLink(
    val title: String,
    val url: String,
)

data class RoadmapStep(
    val title: String,
    val detail: String,
    val completion: Float,
)

data class CareerRecommendation(
    val summary: String,
    val careers: List<String>,
    val requiredSkills: List<String>,
    val roadmap: List<RoadmapStep>,
    val resources: List<ResourceLink>,
)
