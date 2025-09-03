package com.example.carme;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class MyCarsActivity extends AppCompatActivity {

    private RecyclerView rvMyCars;
    private MainActivity.ListingAdapter listingAdapter;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private final List<String> documentIds = new ArrayList<>();


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_cars);
        

        rvMyCars = findViewById(R.id.rv_my_cars);
        rvMyCars.setLayoutManager(new LinearLayoutManager(this));
        listingAdapter = new MainActivity.ListingAdapter();
        rvMyCars.setAdapter(listingAdapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadMyCars();
    }

    private void loadMyCars() {
        String currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (currentUserId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("listings")
                .whereEqualTo("userId", currentUserId)
                .orderBy("createdAt", Query.Direction.DESCENDING) // temporarily comment out
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Listing> myCars = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Listing car = doc.toObject(Listing.class);
                        if (car != null) {
                            myCars.add(car);
                        }
                    }
                    listingAdapter.update(myCars);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load your cars: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
