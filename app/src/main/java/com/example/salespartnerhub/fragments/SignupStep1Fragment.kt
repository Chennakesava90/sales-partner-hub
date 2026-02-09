package com.example.salespartnerhub.fragments

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salespartnerhub.R
import com.example.salespartnerhub.viewmodel.SignupViewModel
import com.example.salespartnerhub.viewmodel.UploadState
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import java.security.MessageDigest

class SignupStep1Fragment : Fragment() {

    private val viewModel: SignupViewModel by viewModels()
    private var profileImageUrl: String = ""
    private var latestBitmap: Bitmap? = null
    private var latestUri: Uri? = null

    private val pickGallery = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            latestUri = uri
            viewModel.uploadProfileImage(requireContext(), FirebaseAuth.getInstance().uid ?: "", uri)
        }
    }

    private val takeCamera = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            latestBitmap = bitmap
            viewModel.uploadProfileImage(requireContext(), FirebaseAuth.getInstance().uid ?: "", bitmap)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.signup_step1, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val imgProfile = view.findViewById<ImageView>(R.id.imgProfile)
        val btnPickImage = view.findViewById<MaterialButton>(R.id.btnPickImage)
        val etFirstName = view.findViewById<TextInputEditText>(R.id.etFirstName)
        val etLastName = view.findViewById<TextInputEditText>(R.id.etLastName)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)

        btnPickImage.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Upload Profile Image")
                .setItems(arrayOf("Camera", "Gallery")) { _, which ->
                    if (which == 0) {
                        takeCamera.launch(null)
                    } else {
                        pickGallery.launch("image/*")
                    }
                }
                .show()
        }

        viewModel.profileImageState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UploadState.Success -> {
                    profileImageUrl = state.url
                    if (latestBitmap != null) {
                        imgProfile.setImageBitmap(latestBitmap)
                    } else if (latestUri != null) {
                        imgProfile.setImageURI(latestUri)
                    }
                }
                is UploadState.Error -> Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                else -> {}
            }
        }

        btnNext.setOnClickListener {
            val uid = FirebaseAuth.getInstance().uid.orEmpty()
            val firstName = etFirstName.text?.toString().orEmpty().trim()
            val lastName = etLastName.text?.toString().orEmpty().trim()
            val email = etEmail.text?.toString().orEmpty().trim()
            val password = etPassword.text?.toString().orEmpty().trim()

            if (uid.isEmpty()) {
                Toast.makeText(requireContext(), "Session expired", Toast.LENGTH_LONG).show()
                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.length < 6) {
                Toast.makeText(requireContext(), "Fill all fields (password 6+ chars)", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "firstName" to firstName,
                "lastName" to lastName,
                "email" to email,
                "passwordHash" to sha256(password),
                "profileImageUrl" to profileImageUrl, // Will be empty if no image is uploaded
                "profileComplete" to false
            )

            viewModel.saveStep(requireContext(), uid, data) { ok, msg ->
                if (ok) {
                    findNavController().navigate(R.id.signupStep2Fragment)
                } else {
                    Toast.makeText(requireContext(), msg ?: "Failed to save", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
