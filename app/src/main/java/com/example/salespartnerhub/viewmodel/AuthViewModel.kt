package com.example.salespartnerhub.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salespartnerhub.R
import com.example.salespartnerhub.utils.isNetworkAvailable
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

sealed class AuthState {
    object Idle : AuthState()
    object SendingOtp : AuthState()
    data class OtpSent(val verificationId: String, val token: PhoneAuthProvider.ForceResendingToken?) : AuthState()
    data class Verified(val user: com.google.firebase.auth.FirebaseUser?) : AuthState()
    data class Error(val message: String) : AuthState()
    object Offline : AuthState()
}

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> = _state

    private val _navigationDest = MutableLiveData<Int>()
    val navigationDest: LiveData<Int> = _navigationDest

    fun sendOtp(activity: android.app.Activity, phone: String, forceResend: Boolean = false) {
        _state.value = AuthState.SendingOtp

        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    signInWithCredential(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    _state.value = AuthState.Error(e.localizedMessage ?: "Verification failed")
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    resendToken = token
                    _state.value = AuthState.OtpSent(verificationId, token)
                }
            })

        if (forceResend && resendToken != null) {
            builder.setForceResendingToken(resendToken!!)
        }

        val options = builder.build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyWithCode(verificationId: String, code: String) {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                _state.value = AuthState.Verified(result.user)
            }
            .addOnFailureListener { e ->
                _state.value = AuthState.Error(e.localizedMessage ?: "Sign in failed")
            }
    }

    fun checkUserStatus(context: Context, uid: String, phone: String) {
        if (!isNetworkAvailable(context)) {
            _state.value = AuthState.Offline
            return
        }

        val docRef = db.collection("partners").document(uid)
        
        docRef.get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                     val data = hashMapOf(
                        "uid" to uid,
                        "phone" to phone,
                        "profileComplete" to false,
                        "verificationStatus" to "pending"
                    )
                    docRef.set(data)
                        .addOnSuccessListener {
                             _navigationDest.postValue(R.id.signupStep1Fragment)
                        }
                        .addOnFailureListener { e ->
                            _state.postValue(AuthState.Error(e.localizedMessage ?: "Failed to create profile"))
                        }
                } else {
                    val profileComplete = snapshot.getBoolean("profileComplete") ?: false
                    val status = snapshot.getString("verificationStatus") ?: "pending"
                    
                    val destination = when {
                        !profileComplete -> R.id.signupStep1Fragment
                        status == "approved" -> R.id.homeFragment
                        else -> R.id.verificationPendingFragment
                    }
                    _navigationDest.postValue(destination)
                }
            }
            .addOnFailureListener { e ->
                _state.postValue(AuthState.Error(e.localizedMessage ?: "Profile check failed"))
            }
    }
}
