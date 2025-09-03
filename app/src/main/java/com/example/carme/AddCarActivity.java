package com.example.carme;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddCarActivity extends AppCompatActivity {

    private EditText brandInput, modelInput, yearInput, mileageInput, priceInput, engineSizeInput, descriptionInput, phoneInput;
    private Spinner transmissionSpinner, fuelSpinner;
    private CheckBox cb1, cb2, cb3;
    private Button submitButton;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_car);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        brandInput = findViewById(R.id.brandEditText);
        modelInput = findViewById(R.id.modelEditText);
        yearInput = findViewById(R.id.yearEditText);
        mileageInput = findViewById(R.id.mileageEditText);
        priceInput = findViewById(R.id.priceEditText);
        engineSizeInput = findViewById(R.id.engineSizeEditText);
        descriptionInput = findViewById(R.id.descriptionEditText);
        phoneInput = findViewById(R.id.phoneEditText);

        transmissionSpinner = findViewById(R.id.transmissionSpinner);
        fuelSpinner = findViewById(R.id.fuelSpinner);

        cb1 = findViewById(R.id.feature1CheckBox);
        cb2 = findViewById(R.id.feature2CheckBox);
        cb3 = findViewById(R.id.feature3CheckBox);

        submitButton = findViewById(R.id.submitButton);

        submitButton.setOnClickListener(v -> saveCarToFirestore());
    }

    private void saveCarToFirestore() {
        String brand = brandInput.getText().toString().trim();
        String model = modelInput.getText().toString().trim();
        String yearStr = yearInput.getText().toString().trim();
        String mileageStr = mileageInput.getText().toString().trim();
        String priceStr = priceInput.getText().toString().trim();
        String engineSize = engineSizeInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        String transmission = transmissionSpinner.getSelectedItem().toString();
        String fuel = fuelSpinner.getSelectedItem().toString();

        boolean f1 = cb1.isChecked();
        boolean f2 = cb2.isChecked();
        boolean f3 = cb3.isChecked();

        if (brand.isEmpty() || model.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int year;
        long mileage, price;
        try {
            year = Integer.parseInt(yearStr);
            mileage = Long.parseLong(mileageStr.isEmpty() ? "0" : mileageStr);
            price = Long.parseLong(priceStr.isEmpty() ? "0" : priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for year, mileage, and price", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = brand + " " + model;
        String location = "Unknown";

        Map<String, Object> car = new HashMap<>();

        car.put("title", title);
        car.put("location", location);

        car.put("brand", brand);
        car.put("model", model);
        car.put("year", year);
        car.put("mileage", mileage);
        car.put("price", price);
        car.put("engineSize", engineSize);
        car.put("description", description);
        car.put("phone", phone);
        car.put("transmission", transmission);
        car.put("fuel", fuel);
        car.put("feature1", f1);
        car.put("feature2", f2);
        car.put("feature3", f3);
        car.put("userId", auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "unknown");

        car.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection("listings")
                .add(car)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Car listed successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to list car: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
