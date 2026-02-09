package com.example.salespartnerhub.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salespartnerhub.R
import com.example.salespartnerhub.viewmodel.AuthState
import com.example.salespartnerhub.viewmodel.AuthViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginFragment : Fragment() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.activity_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tilPhone = view.findViewById<TextInputLayout>(R.id.tilPhone)
        val etPhone = view.findViewById<TextInputEditText>(R.id.etPhone)
        val btnSendOtp = view.findViewById<MaterialButton>(R.id.btnSendOtp)

        btnSendOtp.setOnClickListener {
            val raw = etPhone.text?.toString().orEmpty().trim()
            val digits = raw.filter { it.isDigit() }
            if (digits.length != 10) {
                tilPhone.error = getString(R.string.invalid_mobile)
                return@setOnClickListener
            }
            tilPhone.error = null
            val phone = "+91$digits"
            viewModel.sendOtp(requireActivity(), phone)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.SendingOtp -> {
                    btnSendOtp.isEnabled = false
                    btnSendOtp.text = getString(R.string.send_otp) + "..."
                }
                is AuthState.OtpSent -> {
                    btnSendOtp.isEnabled = true
                    btnSendOtp.text = getString(R.string.send_otp)
                    val args = Bundle().apply {
                        putString("verificationId", state.verificationId)
                        putString("phone", "+91${etPhone.text?.toString().orEmpty().filter { it.isDigit() }}")
                    }
                    findNavController().navigate(R.id.otpVerificationFragment, args)
                }
                is AuthState.Error -> {
                    btnSendOtp.isEnabled = true
                    btnSendOtp.text = getString(R.string.send_otp)
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
                else -> {
                    btnSendOtp.isEnabled = true
                    btnSendOtp.text = getString(R.string.send_otp)
                }
            }
        }
    }
}
