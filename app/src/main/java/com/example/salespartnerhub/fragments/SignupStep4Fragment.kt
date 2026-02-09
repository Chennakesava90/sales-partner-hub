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
import com.example.salespartnerhub.viewmodel.SignupViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class SignupStep4Fragment : Fragment() {

    private val viewModel: SignupViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.signup_step4, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etBankName = view.findViewById<TextInputEditText>(R.id.etBankName)
        val etAccountHolder = view.findViewById<TextInputEditText>(R.id.etAccountHolder)
        val etAccountNumber = view.findViewById<TextInputEditText>(R.id.etAccountNumber)
        val etIfsc = view.findViewById<TextInputEditText>(R.id.etIfsc)
        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)

        btnNext.setOnClickListener {
            val uid = FirebaseAuth.getInstance().uid.orEmpty()
            val bankName = etBankName.text?.toString().orEmpty().trim()
            val accountHolder = etAccountHolder.text?.toString().orEmpty().trim()
            val accountNumber = etAccountNumber.text?.toString().orEmpty().trim()
            val ifsc = etIfsc.text?.toString().orEmpty().trim()

            if (uid.isEmpty()) {
                Toast.makeText(requireContext(), "Session expired", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }
            if (bankName.isEmpty() || accountHolder.isEmpty() || accountNumber.isEmpty() || ifsc.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "bankName" to bankName,
                "accountHolderName" to accountHolder,
                "accountNumber" to accountNumber,
                "ifscCode" to ifsc
            )
            viewModel.saveStep(requireContext(), uid, data) { ok, msg ->
                if (ok) {
                    findNavController().navigate(R.id.signupStep5Fragment)
                } else {
                    Toast.makeText(requireContext(), msg ?: "Failed to save", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
