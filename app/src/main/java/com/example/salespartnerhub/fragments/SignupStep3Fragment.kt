package com.example.salespartnerhub.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salespartnerhub.R
import com.example.salespartnerhub.viewmodel.SignupViewModel
import com.example.salespartnerhub.viewmodel.UploadState
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class SignupStep3Fragment : Fragment() {

    private val viewModel: SignupViewModel by viewModels()
    private var documentUrl: String = ""

    private val pickDocument = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewModel.uploadDocument(requireContext(), FirebaseAuth.getInstance().uid ?: "", uri)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.signup_step3, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etAadhaar = view.findViewById<TextInputEditText>(R.id.etAadhaar)
        val etEducation = view.findViewById<MaterialAutoCompleteTextView>(R.id.etEducation)
        val etCollege = view.findViewById<TextInputEditText>(R.id.etCollege)
        val etYear = view.findViewById<TextInputEditText>(R.id.etYear)
        val etPercentage = view.findViewById<TextInputEditText>(R.id.etPercentage)
        val btnUploadDoc = view.findViewById<MaterialButton>(R.id.btnUploadDoc)
        val tvDocStatus = view.findViewById<TextView>(R.id.tvDocStatus)
        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)

        val educationOptions = arrayOf("Inter", "Diploma", "Degree", "Others")
        etEducation.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, educationOptions))

        // Update button text
        btnUploadDoc.text = "Upload Document (Optional)"

        btnUploadDoc.setOnClickListener {
            pickDocument.launch("*/*")
        }

        viewModel.documentState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UploadState.Success -> {
                    documentUrl = state.url
                    tvDocStatus.text = "Document uploaded successfully"
                }
                is UploadState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    tvDocStatus.text = "Upload failed. You can skip for now."
                }
                else -> {}
            }
        }

        btnNext.setOnClickListener {
            val uid = FirebaseAuth.getInstance().uid.orEmpty()
            val aadhaar = etAadhaar.text?.toString().orEmpty().trim()
            val education = etEducation.text?.toString().orEmpty().trim()
            val college = etCollege.text?.toString().orEmpty().trim()
            val year = etYear.text?.toString().orEmpty().trim()
            val percentage = etPercentage.text?.toString().orEmpty().trim()

            if (uid.isEmpty()) {
                Toast.makeText(requireContext(), "Session expired", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }
            // Ensure all text fields are filled, but do not check for documentUrl
            if (aadhaar.isEmpty() || education.isEmpty() || college.isEmpty() || year.isEmpty() || percentage.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all details to continue", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "aadhaarNumber" to aadhaar,
                "educationLevel" to education,
                "collegeName" to college,
                "yearOfPassing" to year,
                "percentage" to percentage,
                "documentUrl" to documentUrl // Will be an empty string if skipped
            )
            viewModel.saveStep(requireContext(), uid, data) { ok, msg ->
                if (ok) {
                    findNavController().navigate(R.id.signupStep4Fragment)
                } else {
                    Toast.makeText(requireContext(), msg ?: "Failed to save", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
