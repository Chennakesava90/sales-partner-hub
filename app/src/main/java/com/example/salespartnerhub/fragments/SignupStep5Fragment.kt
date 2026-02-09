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
import com.google.firebase.firestore.FieldValue

class SignupStep5Fragment : Fragment() {

    private val viewModel: SignupViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.signup_step5, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etWorkDistrict = view.findViewById<TextInputEditText>(R.id.etWorkDistrict)
        val etWorkArea = view.findViewById<TextInputEditText>(R.id.etWorkArea)
        val etWorkZone = view.findViewById<TextInputEditText>(R.id.etWorkZone)
        val btnSubmit = view.findViewById<MaterialButton>(R.id.btnSubmit)

        btnSubmit.setOnClickListener {
            val uid = FirebaseAuth.getInstance().uid.orEmpty()
            val workDistrict = etWorkDistrict.text?.toString().orEmpty().trim()
            val workArea = etWorkArea.text?.toString().orEmpty().trim()
            val workZone = etWorkZone.text?.toString().orEmpty().trim()

            if (uid.isEmpty()) {
                Toast.makeText(requireContext(), "Session expired", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }
            if (workDistrict.isEmpty() || workArea.isEmpty() || workZone.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "workDistrict" to workDistrict,
                "workMandal" to workArea,
                "preferredWorkingZone" to workZone,
                "verificationStatus" to "pending",
                "profileComplete" to true,
                "submittedAt" to FieldValue.serverTimestamp()
            )
            viewModel.saveStep(requireContext(), uid, data) { ok, msg ->
                if (ok) {
                    findNavController().navigate(R.id.verificationPendingFragment)
                } else {
                    Toast.makeText(requireContext(), msg ?: "Failed to save", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
