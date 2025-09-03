package com.example.carme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    TextView tvName, tvEmail;
    Button btnEditProfile, btnAddCar, btnLogout, btnSeeMyCars;
    ImageView imageProfile;

    FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        imageProfile = findViewById(R.id.imageProfile);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnAddCar = findViewById(R.id.btnAddCar);
        btnLogout = findViewById(R.id.btnLogout);
        btnSeeMyCars = findViewById(R.id.btnSeeMyCars);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user!= null) {
            tvEmail.setText(user.getEmail());
            if (user.getDisplayName() != null) {
                tvName.setText(user.getDisplayName());
            }
        }

        btnAddCar.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, AddCarActivity.class));
        });

        btnEditProfile.setOnClickListener(v -> {
        });

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });

        btnSeeMyCars.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MyCarsActivity.class);
            startActivity(intent);
        });
    }
}
