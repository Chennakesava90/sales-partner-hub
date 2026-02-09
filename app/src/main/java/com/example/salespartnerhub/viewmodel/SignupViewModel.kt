package com.example.salespartnerhub.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salespartnerhub.utils.isNetworkAvailable
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream

sealed class UploadState {
    object Idle : UploadState()
    object Uploading : UploadState()
    data class Success(val url: String) : UploadState()
    data class Error(val message: String) : UploadState()
}

class SignupViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _profileImageState = MutableLiveData<UploadState>(UploadState.Idle)
    val profileImageState: LiveData<UploadState> = _profileImageState

    private val _documentState = MutableLiveData<UploadState>(UploadState.Idle)
    val documentState: LiveData<UploadState> = _documentState

    fun uploadProfileImage(context: Context, uid: String, imageUri: Uri) {
        if (!isNetworkAvailable(context)) {
            _profileImageState.value = UploadState.Error("No internet connection. Please connect to continue.")
            return
        }

        _profileImageState.value = UploadState.Uploading
        val ref = storage.reference.child("profile_images/$uid/profile.jpg")
        ref.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload failed")
                }
                ref.downloadUrl
            }
            .addOnSuccessListener { uri ->
                _profileImageState.value = UploadState.Success(uri.toString())
            }
            .addOnFailureListener { e ->
                _profileImageState.value = UploadState.Error(e.localizedMessage ?: "Upload failed")
            }
    }

    fun uploadProfileImage(context: Context, uid: String, bitmap: Bitmap) {
        if (!isNetworkAvailable(context)) {
            _profileImageState.value = UploadState.Error("No internet connection. Please connect to continue.")
            return
        }
        _profileImageState.value = UploadState.Uploading
        val ref = storage.reference.child("profile_images/$uid/profile.jpg")
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
        val bytes = stream.toByteArray()
        ref.putBytes(bytes)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload failed")
                }
                ref.downloadUrl
            }
            .addOnSuccessListener { uri ->
                _profileImageState.value = UploadState.Success(uri.toString())
            }
            .addOnFailureListener { e ->
                _profileImageState.value = UploadState.Error(e.localizedMessage ?: "Upload failed")
            }
    }

    fun uploadDocument(context: Context, uid: String, documentUri: Uri) {
        if (!isNetworkAvailable(context)) {
            _documentState.value = UploadState.Error("No internet connection. Please connect to continue.")
            return
        }
        _documentState.value = UploadState.Uploading
        val ref = storage.reference.child("documents/$uid/document")
        ref.putFile(documentUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload failed")
                }
                ref.downloadUrl
            }
            .addOnSuccessListener { uri ->
                _documentState.value = UploadState.Success(uri.toString())
            }
            .addOnFailureListener { e ->
                _documentState.value = UploadState.Error(e.localizedMessage ?: "Upload failed")
            }
    }

    fun saveStep(context: Context, uid: String, data: Map<String, Any>, onComplete: (Boolean, String?) -> Unit) {
        if (!isNetworkAvailable(context)) {
            onComplete(false, "No internet connection. Please connect to continue.")
            return
        }
        db.collection("partners").document(uid)
            .set(data, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e.localizedMessage) }
    }
}
