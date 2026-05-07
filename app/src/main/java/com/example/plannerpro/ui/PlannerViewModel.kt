package com.example.plannerpro.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plannerpro.data.mock.CareerRecommendation
import com.example.plannerpro.data.mock.UserProfile
import com.example.plannerpro.domain.GeminiRecommendationService
import kotlinx.coroutines.launch

class PlannerViewModel : ViewModel() {
    var profile by mutableStateOf(UserProfile())
        private set

    var recommendation by mutableStateOf<CareerRecommendation?>(null)
        private set

    var isGenerating by mutableStateOf(false)
        private set

    var generateError by mutableStateOf<String?>(null)
        private set

    var savedCourses by mutableStateOf<List<SavedCourse>>(emptyList())
        private set

    val educationOptions = listOf("High School", "Diploma", "Undergraduate", "Postgraduate")
    val interestOptions = listOf("Android", "AI & Data", "UI/UX Design", "Web Development", "Cybersecurity")
    val careerGoalOptions = listOf("Get internship", "Job-ready in 6 months", "Build startup idea", "Explore best-fit career")

    fun updateName(value: String) {
        profile = profile.copy(name = value)
    }

    fun updateEducation(value: String) {
        profile = profile.copy(educationLevel = value)
    }

    fun toggleInterest(value: String) {
        profile = profile.copy(
            interests = if (profile.interests.contains(value)) {
                profile.interests - value
            } else {
                profile.interests + value
            },
        )
    }

    fun updateCareerGoal(value: String) {
        profile = profile.copy(careerGoal = value)
    }

    fun updateSkillLevel(value: Int) {
        profile = profile.copy(skillLevel = value.coerceIn(1, 5))
    }

    fun updateStudyDateLabel(value: String) {
        profile = profile.copy(studyDateLabel = value)
    }

    fun updateStudyTimeLabel(value: String) {
        profile = profile.copy(studyTimeLabel = value)
    }

    fun resetProfile() {
        profile = UserProfile()
        recommendation = null
    }

    fun applySampleProfile() {
        profile = UserProfile(
            name = "Aarav",
            educationLevel = "Undergraduate",
            interests = setOf("AI & Data", "Android"),
            careerGoal = "Job-ready in 6 months",
            skillLevel = 3,
            studyDateLabel = "15/05/2026",
            studyTimeLabel = "07:30 PM",
        )
        recommendation = null
    }

    fun toggleSavedCourse(course: SavedCourse) {
        savedCourses = if (savedCourses.any { it.id == course.id }) {
            savedCourses.filterNot { it.id == course.id }
        } else {
            savedCourses + course
        }
    }

    fun isCourseSaved(courseId: Int): Boolean {
        return savedCourses.any { it.id == courseId }
    }

    fun canGenerate(): Boolean {
        return profile.educationLevel.isNotBlank() &&
            profile.interests.isNotEmpty() &&
            profile.careerGoal.isNotBlank()
    }

    fun generateRecommendation(onCompleted: () -> Unit) {
        if (!canGenerate() || isGenerating) return
        viewModelScope.launch {
            isGenerating = true
            generateError = null
            try {
                recommendation = GeminiRecommendationService.generate(profile)
                isGenerating = false
                onCompleted()
            } catch (e: Exception) {
                generateError = e.message
                isGenerating = false
            }
        }
    }
}

data class SavedCourse(
    val id: Int,
    val title: String,
    val subtitle: String,
    val videoUrl: String,
)
