package com.simats.physiotherapist.ui.models

import androidx.compose.ui.graphics.vector.ImageVector

data class Therapist(
    val id: String,
    val name: String,
    val specialty: String,
    val rating: Double,
    val reviewCount: Int,
    val experience: Int,
    val price: Int,
    val time: Int,
    val bio: String,
    val services: List<String>,
    val hospital: String = "",
    val area: String = "",
    val city: String = "",
    val isAvailableNow: Boolean = false,
    val isVerified: Boolean = false,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

val sampleTherapists = listOf(
    Therapist(
        "1",
        "Dr. Arjun Kumar",
        "Orthopedic Specialist",
        4.9,
        128,
        10,
        850,
        15,
        "Specialist in sports injuries and post-operative orthopedic recovery with 10+ years of experience.",
        listOf("Joint Mobilization", "Post-Op Rehab", "Sports Therapy")
    ),
    Therapist(
        "2",
        "Dr. Sarah Smith",
        "Neurological Physiotherapist",
        4.8,
        96,
        8,
        1200,
        22,
        "Expert in stroke rehabilitation and managing chronic neurological conditions.",
        listOf("Stroke Rehab", "Balance Training", "Neuro-Muscular Therapy")
    ),
    Therapist(
        "3",
        "Dr. Robert Fox",
        "Pediatric Physiotherapist",
        4.7,
        150,
        12,
        950,
        18,
        "Dedicated to child physical development and managing congenital conditions.",
        listOf("Developmental Therapy", "Posture Correction", "Pediatric Massage")
    ),
    Therapist(
        "4",
        "Dr. Jane Cooper",
        "Geriatric Specialist",
        4.9,
        210,
        15,
        750,
        10,
        "Focuses on elderly care, mobility improvement, and fall prevention.",
        listOf("Mobility Training", "Pain Management", "Strength Building")
    )
)
