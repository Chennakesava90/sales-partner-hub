package com.example.salespartnerhub.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.salespartnerhub.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final String TAG = "HomeActivity";

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private TextView tvLocation;
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle drawerToggle;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // --- Existing UI and Firebase Setup (Preserved) ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        drawerLayout = findViewById(R.id.drawerLayout);
        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this::onNavigationItemSelected);

        // --- Corrected Location Implementation ---
        tvLocation = findViewById(R.id.tvLocation);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                // The last location in the list is the newest
                Location lastLocation = locationResult.getLastLocation();
                if (lastLocation != null) {
                    getAddressFromCoordinates(lastLocation.getLatitude(), lastLocation.getLongitude());
                }
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Start the permission check and location flow when the activity is active
        checkLocationPermissionAndProceed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop location updates to save battery when the activity is not in the foreground
        stopLocationUpdates();
    }

    // --- Core Permission and GPS Logic ---

    private void checkLocationPermissionAndProceed() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            // Permission is already granted, check if GPS is enabled and start updates
            checkGpsAndStartUpdates();
        } else if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
            // Permission was denied before. Show a rationale explaining why we need it.
            new AlertDialog.Builder(this)
                    .setTitle("Location Permission Needed")
                    .setMessage("This app needs the Location permission to show your current area and city. Please grant the permission.")
                    .setPositiveButton("OK", (dialog, which) -> requestLocationPermission())
                    .create()
                    .show();
        } else {
            // Permission has not been asked for yet or was permanently denied. Request it directly.
            requestLocationPermission();
        }
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission was just granted.
                checkGpsAndStartUpdates();
            } else {
                // Permission was denied. Check if it was denied permanently.
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                    // User selected "Don't ask again". Guide them to app settings.
                    new AlertDialog.Builder(this)
                            .setTitle("Location Permission Required")
                            .setMessage("You have permanently denied location permission. To enable it, you must go to the app settings.")
                            .setPositiveButton("Go to Settings", (dialog, which) -> {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                Uri uri = Uri.fromParts("package", getPackageName(), null);
                                intent.setData(uri);
                                startActivity(intent);
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> {
                                tvLocation.setText("Location Disabled");
                            })
                            .create()
                            .show();
                } else {
                    // Permission was denied for this session.
                    tvLocation.setText("Permission Denied");
                    Toast.makeText(this, "Location permission is required.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void checkGpsAndStartUpdates() {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager != null && !locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            // GPS is disabled, prompt user to enable it.
            new AlertDialog.Builder(this)
                    .setTitle("GPS is Disabled")
                    .setMessage("Please enable GPS to get real-time location updates.")
                    .setPositiveButton("Enable GPS", (dialog, which) -> startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                    .setNegativeButton("Cancel", (dialog, which) -> tvLocation.setText("GPS Disabled"))
                    .show();
        } else {
            // GPS is enabled and permission is granted. Start updates.
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000) // Update every 5 seconds
                .setMinUpdateIntervalMillis(2000) // Fastest update every 2 seconds
                .build();

        // Double-check permission before making the call (required by linter)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return; // Should not happen due to the logic flow, but good practice.
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    private void getAddressFromCoordinates(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                String area = address.getSubLocality(); // E.g., a neighborhood or sector
                String city = address.getLocality();      // E.g., "Kadapa"
                String state = address.getAdminArea();     // E.g., "Andhra Pradesh"

                StringBuilder displayAddress = new StringBuilder();
                if (area != null && !area.isEmpty()) {
                    displayAddress.append(area).append(", ");
                }
                if (city != null && !city.isEmpty()) {
                    displayAddress.append(city).append(", ");
                }
                if (state != null && !state.isEmpty()) {
                    displayAddress.append(state);
                }

                // Clean up trailing comma and space if present
                String finalAddress = displayAddress.toString().replaceAll(",\\s*$", "");

                tvLocation.setText(finalAddress);
            } else {
                tvLocation.setText("Location address not found");
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder service failed", e);
            tvLocation.setText("Cannot get address");
        }
    }


    // --- Existing Navigation and Logout Methods (Preserved) ---

    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            logout();
            return true;
        }
        // Handle other navigation items if any
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(HomeActivity.this, SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
