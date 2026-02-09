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

class SignupStep2Fragment : Fragment() {

    private val viewModel: SignupViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.signup_step2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etAddress = view.findViewById<TextInputEditText>(R.id.etAddress)
        val etDistrict = view.findViewById<TextInputEditText>(R.id.etDistrict)
        val etState = view.findViewById<TextInputEditText>(R.id.etState)
        val etPincode = view.findViewById<TextInputEditText>(R.id.etPincode)
        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)

        btnNext.setOnClickListener {
            val uid = FirebaseAuth.getInstance().uid.orEmpty()
            val address = etAddress.text?.toString().orEmpty().trim()
            val district = etDistrict.text?.toString().orEmpty().trim()
            val state = etState.text?.toString().orEmpty().trim()
            val pincode = etPincode.text?.toString().orEmpty().trim()

            if (uid.isEmpty()) {
                Toast.makeText(requireContext(), "Session expired", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }
            if (address.isEmpty() || district.isEmpty() || state.isEmpty() || pincode.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "address" to address,
                "district" to district,
                "state" to state,
                "pincode" to pincode
            )
            viewModel.saveStep(requireContext(), uid, data) { ok, msg ->
                if (ok) {
                    findNavController().navigate(R.id.signupStep3Fragment)
                } else {
                    Toast.makeText(requireContext(), msg ?: "Failed to save", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
