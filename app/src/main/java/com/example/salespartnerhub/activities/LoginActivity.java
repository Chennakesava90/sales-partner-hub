package com.example.salespartnerhub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.salespartnerhub.R;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        EditText phoneEditText = findViewById(R.id.etPhone);

        findViewById(R.id.btnSendOtp).setOnClickListener(v -> {
            String phoneNumber = "+91" + phoneEditText.getText().toString();
            if (phoneNumber.length() == 13) {
                Intent intent = new Intent(LoginActivity.this, OtpVerificationActivity.class);
                intent.putExtra("phoneNumber", phoneNumber);
                startActivity(intent);
            } else {
                Toast.makeText(LoginActivity.this, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
