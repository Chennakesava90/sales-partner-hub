package com.example.salespartnerhub.models

data class Partner(
        val fullName: String = "",
        val phone: String = "",
        val email: String = "",
        val address: String = "",
        val city: String = "",
        val district: String = "",
        val state: String = "",
        val bankName: String = "",
        val accountNumber: String = "",
        val ifscCode: String = "",
        val workDistrict: String = "",
        val workMandal: String = "",
        val workRadiusKm: Int = 0,
        val verificationStatus: String = "pending", // "pending" | "approved"
        val online: Boolean = false,
        val completedDemos: Int = 0,
        val totalEarnings: Double = 0.0,
        val performancePercentage: Double = 0.0
)