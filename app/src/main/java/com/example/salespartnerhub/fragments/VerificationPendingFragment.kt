package com.example.salespartnerhub.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.salespartnerhub.R
import com.example.salespartnerhub.utils.isNetworkAvailable
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.FirebaseFirestore

class VerificationPendingFragment : Fragment() {

    private var listener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.activity_pending, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvStatus = view.findViewById<TextView>(R.id.tvPendingStatus)
        val tvReason = view.findViewById<TextView>(R.id.tvPendingReason)

        val uid = FirebaseAuth.getInstance().uid.orEmpty()
        if (uid.isEmpty()) {
            findNavController().navigate(R.id.loginFragment)
            return
        }

        val docRef = FirebaseFirestore.getInstance().collection("partners").document(uid)
        
        if (!isNetworkAvailable(requireContext())) {
            tvStatus.text = "Status: Offline"
            tvReason.text = "Please connect to the internet to check verification status."
            return
        }

        listener = docRef.addSnapshotListener { snapshot, _ ->
            if (snapshot == null || !snapshot.exists()) {
                tvStatus.text = "Status: Pending"
                return@addSnapshotListener
            }
            val status = snapshot.getString("verificationStatus") ?: "pending"
            when (status) {
                "approved" -> findNavController().navigate(R.id.homeFragment)
                "rejected" -> {
                    tvStatus.text = "Status: Rejected"
                    val reason = snapshot.getString("rejectionReason").orEmpty()
                    tvReason.text = if (reason.isEmpty()) "Reason not provided" else reason
                }
                else -> {
                    tvStatus.text = "Status: Pending"
                    tvReason.text = ""
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
        listener = null
    }
}
