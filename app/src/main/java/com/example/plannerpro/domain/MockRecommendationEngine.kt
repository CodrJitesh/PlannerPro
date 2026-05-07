package com.example.plannerpro.domain

import com.example.plannerpro.data.mock.CareerRecommendation
import com.example.plannerpro.data.mock.ResourceLink
import com.example.plannerpro.data.mock.RoadmapStep
import com.example.plannerpro.data.mock.UserProfile

object MockRecommendationEngine {
    fun recommend(profile: UserProfile): CareerRecommendation {
        val prefersAiTrack = profile.interests.any {
            it.contains("AI", ignoreCase = true) || it.contains("Data", ignoreCase = true)
        }
        val prefersDesignTrack = profile.interests.any {
            it.contains("Design", ignoreCase = true) || it.contains("UI", ignoreCase = true)
        }
        val beginner = profile.skillLevel <= 2

        return when {
            prefersAiTrack -> aiTrack(beginner)
            prefersDesignTrack -> designTrack(beginner)
            else -> appDevTrack(beginner)
        }
    }

    private fun aiTrack(beginner: Boolean): CareerRecommendation {
        val foundation = if (beginner) {
            "Start with fundamentals before moving into machine learning."
        } else {
            "You can move quickly into project-based AI specialization."
        }
        return CareerRecommendation(
            summary = foundation,
            careers = listOf("Data Analyst", "ML Engineer (Entry)", "AI Product Analyst"),
            requiredSkills = listOf("Python", "Statistics", "SQL", "Prompt Engineering", "Model Evaluation"),
            roadmap = listOf(
                RoadmapStep("Month 1", "Python basics + data handling", 0.2f),
                RoadmapStep("Month 2", "Statistics + SQL mini projects", 0.45f),
                RoadmapStep("Month 3", "ML basics + portfolio case study", 0.7f),
                RoadmapStep("Month 4", "Interview prep + capstone", 1f),
            ),
            resources = listOf(
                ResourceLink("Kaggle Learn", "https://www.kaggle.com/learn"),
                ResourceLink("Google ML Crash Course", "https://developers.google.com/machine-learning/crash-course"),
            ),
        )
    }

    private fun designTrack(beginner: Boolean): CareerRecommendation {
        val foundation = if (beginner) {
            "Focus on visual fundamentals and UX basics."
        } else {
            "Focus on advanced interaction design and portfolio depth."
        }
        return CareerRecommendation(
            summary = foundation,
            careers = listOf("UI Designer", "UX Designer", "Product Designer (Junior)"),
            requiredSkills = listOf("Design Principles", "Wireframing", "Figma", "Usability Testing", "Design Systems"),
            roadmap = listOf(
                RoadmapStep("Month 1", "Design principles + redesign challenge", 0.25f),
                RoadmapStep("Month 2", "UX flows + wireframes", 0.5f),
                RoadmapStep("Month 3", "High-fidelity mockups + prototypes", 0.75f),
                RoadmapStep("Month 4", "Portfolio + storytelling", 1f),
            ),
            resources = listOf(
                ResourceLink("Material Design", "https://m3.material.io/"),
                ResourceLink("Figma Learn", "https://help.figma.com/hc/en-us/categories/360002051613-Learn-design"),
            ),
        )
    }

    private fun appDevTrack(beginner: Boolean): CareerRecommendation {
        val foundation = if (beginner) {
            "Build core coding confidence with guided projects."
        } else {
            "Target full app builds and interview-level problem solving."
        }
        return CareerRecommendation(
            summary = foundation,
            careers = listOf("Android Developer", "Frontend Engineer", "Software Developer (Entry)"),
            requiredSkills = listOf("Kotlin", "Jetpack Compose", "Git/GitHub", "APIs", "Problem Solving"),
            roadmap = listOf(
                RoadmapStep("Month 1", "Kotlin + Android basics", 0.2f),
                RoadmapStep("Month 2", "Compose UI + reusable components", 0.45f),
                RoadmapStep("Month 3", "State management + API mock integration", 0.7f),
                RoadmapStep("Month 4", "Portfolio app + interview prep", 1f),
            ),
            resources = listOf(
                ResourceLink("Android Developers", "https://developer.android.com/"),
                ResourceLink("Kotlin Docs", "https://kotlinlang.org/docs/home.html"),
            ),
        )
    }
}
