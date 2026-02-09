package com.example.salespartnerhub

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val startDestination = intent.getStringExtra("startDestination") ?: "login"
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController
        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)

        val destinationId = when (startDestination) {
            "home" -> R.id.homeFragment
            "pending" -> R.id.verificationPendingFragment
            "signup" -> R.id.signupStep1Fragment
            "otp" -> R.id.otpVerificationFragment
            else -> R.id.loginFragment
        }
        navGraph.setStartDestination(destinationId)
        navController.graph = navGraph
    }
}
