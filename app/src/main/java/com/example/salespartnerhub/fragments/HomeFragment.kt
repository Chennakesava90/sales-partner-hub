package com.example.salespartnerhub.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.Manifest
import android.content.pm.PackageManager
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.core.content.ContextCompat
import com.example.salespartnerhub.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import android.location.Geocoder
import java.util.Locale

class HomeFragment : Fragment() {

    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null
    private var tvLocation: TextView? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        tvLocation = requireActivity().findViewById(R.id.tvLocation)
        if (tvLocation == null) {
            tvLocation = view.findViewById(R.id.tvLocation)
        }
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val loc = locationResult.lastLocation ?: return
                val lat = loc.latitude
                val lng = loc.longitude
                tvLocation?.text = String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng)
                try {
                    val geocoder = Geocoder(requireContext(), Locale.getDefault())
                    val list = geocoder.getFromLocation(lat, lng, 1)
                    if (list != null && list.isNotEmpty()) {
                        val a = list[0]
                        val area = a.subLocality
                        val city = a.locality
                        val state = a.adminArea
                        val sb = StringBuilder()
                        if (!area.isNullOrEmpty()) sb.append(area).append(", ")
                        if (!city.isNullOrEmpty()) sb.append(city).append(", ")
                        if (!state.isNullOrEmpty()) sb.append(state)
                        val addr = sb.toString().replace(Regex(",\\s*$"), "")
                        if (addr.isNotEmpty()) tvLocation?.text = addr
                    }
                } catch (_: Exception) { }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
    }

    private fun startLocationUpdates() {
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return
        fusedLocationClient?.requestLocationUpdates(req, locationCallback!!, requireActivity().mainLooper)
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { fusedLocationClient?.removeLocationUpdates(it) }
    }
}
