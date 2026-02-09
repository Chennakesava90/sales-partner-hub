package com.example.salespartnerhub.fragments

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salespartnerhub.R
import com.example.salespartnerhub.viewmodel.AuthState
import com.example.salespartnerhub.viewmodel.AuthViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class OtpVerificationFragment : Fragment() {

    private val viewModel: AuthViewModel by viewModels()
    private var countDownTimer: CountDownTimer? = null
    private var verificationId: String = ""
    private var phone: String = ""
    private var navigating = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.activity_otp_verification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etOtp = view.findViewById<TextInputEditText>(R.id.etOtp)
        val btnVerify = view.findViewById<MaterialButton>(R.id.btnVerify)
        val btnResend = view.findViewById<MaterialButton>(R.id.btnResend)
        val tvTimer = view.findViewById<TextView>(R.id.tvTimer)

        verificationId = arguments?.getString("verificationId").orEmpty()
        phone = arguments?.getString("phone").orEmpty()

        btnVerify.setOnClickListener {
            val code = etOtp.text?.toString().orEmpty().trim()
            if (code.length != 6) {
                etOtp.error = getString(R.string.otp_hint)
                return@setOnClickListener
            }
            viewModel.verifyWithCode(verificationId, code)
        }

        btnResend.setOnClickListener {
            viewModel.sendOtp(requireActivity(), phone, true)
            startTimer(tvTimer)
        }

        startTimer(tvTimer)

        viewModel.navigationDest.observe(viewLifecycleOwner) { destId ->
            if (navigating) return@observe
            navigating = true
            findNavController().navigate(destId)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Verified -> {
                    val uid = state.user?.uid
                    if (uid == null || navigating) {
                        return@observe
                    }
                    // navigating = true // Wait for checkUserStatus
                    viewModel.checkUserStatus(requireContext(), uid, phone)
                }
                is AuthState.Offline -> {
                    Toast.makeText(requireContext(), "You are offline. Check internet connection.", Toast.LENGTH_LONG).show()
                }
                is AuthState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }

    private fun startTimer(tvTimer: TextView) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                tvTimer.text = "Resend in ${seconds}s"
            }

            override fun onFinish() {
                tvTimer.text = "You can resend OTP"
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
    }
}
