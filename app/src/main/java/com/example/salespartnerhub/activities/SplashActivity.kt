package com.example.salespartnerhub.activities

import android.Manifest
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.salespartnerhub.MainActivity
import com.example.salespartnerhub.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 300
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val imgLogo = findViewById<ImageView>(R.id.imgLogo)
        startZoomOutAnimation(imgLogo)
    }

    /* ===================== ANIMATION ===================== */

    private fun startZoomOutAnimation(logo: ImageView) {

        val scaleUpX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.6f, 1f)
        val scaleUpY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.6f, 1f)

        val arriveSet = AnimatorSet().apply {
            playTogether(scaleUpX, scaleUpY)
            duration = 550
            interpolator = AccelerateDecelerateInterpolator()
        }

        val scaleDownX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 0.85f)
        val scaleDownY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 0.85f)
        val fadeOut = ObjectAnimator.ofFloat(logo, View.ALPHA, 1f, 0f)

        val exitSet = AnimatorSet().apply {
            playTogether(scaleDownX, scaleDownY, fadeOut)
            duration = 550
            interpolator = AccelerateDecelerateInterpolator()
        }

        AnimatorSet().apply {
            playSequentially(arriveSet, exitSet)
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    checkLocationPermission()
                }
            })
            start()
        }
    }

    /* ===================== LOCATION PERMISSION ===================== */

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            navigateNext()
            return
        }

        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            AlertDialog.Builder(this)
                .setTitle("Location Permission Required")
                .setMessage("We need your location to show accurate area details.")
                .setPositiveButton("Allow") { _, _ ->
                    requestLocationPermission()
                }
                .setNegativeButton("Cancel") { _, _ ->
                    navigateNext()
                }
                .show()
        } else {
            requestLocationPermission()
        }
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty()
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                navigateNext()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Permission Needed")
                    .setMessage("Please enable location permission from settings.")
                    .setPositiveButton("Open Settings") { _, _ ->
                        startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:$packageName")
                            }
                        )
                        navigateNext()
                    }
                    .setNegativeButton("Skip") { _, _ ->
                        navigateNext()
                    }
                    .show()
            }
        }
    }

    /* ===================== EXISTING NAVIGATION LOGIC (UNCHANGED) ===================== */

    private fun navigateNext() {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser == null) {
            goTo("login")
            return
        }

        if (!isOnline()) {
            goTo("login")
            return
        }

        val uid = currentUser.uid
        val db = FirebaseFirestore.getInstance()

        db.collection("partners").document(uid).get()
            .addOnSuccessListener { snapshot ->

                if (!snapshot.exists()) {
                    val data = hashMapOf(
                        "uid" to uid,
                        "phone" to (currentUser.phoneNumber ?: ""),
                        "profileComplete" to false,
                        "verificationStatus" to "pending"
                    )
                    db.collection("partners").document(uid).set(data)
                    goTo("signup")
                    return@addOnSuccessListener
                }

                val profileComplete = snapshot.getBoolean("profileComplete") ?: false
                val status = snapshot.getString("verificationStatus") ?: "pending"

                when {
                    !profileComplete -> goTo("signup")
                    status == "approved" -> goTo("home")
                    else -> goTo("pending")
                }
            }
            .addOnFailureListener {
                goTo("login")
            }
    }

    private fun goTo(destination: String) {
        startActivity(
            Intent(this, MainActivity::class.java)
                .putExtra("startDestination", destination)
        )
        finish()
    }

    /* ===================== NETWORK CHECK ===================== */

    private fun isOnline(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
