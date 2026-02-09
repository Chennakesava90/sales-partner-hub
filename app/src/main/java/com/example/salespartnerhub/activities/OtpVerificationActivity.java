package com.example.salespartnerhub.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.salespartnerhub.R;

public class OtpVerificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        String phoneNumber = getIntent().getStringExtra("phoneNumber");
    }
}
