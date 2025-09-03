package com.example.carme;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;


import org.checkerframework.framework.qual.DefaultQualifier;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private RecyclerView rvMakes;
    private RecyclerView rvModels;
    private RecyclerView rvListings;

    private MakeAdapter makeAdapter;
    private ModelAdapter modelAdapter;
    private ListingAdapter listingAdapter;

    private String selectedMakeId = null;

    @SuppressLint("NonConstantResourceId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        rvMakes = findViewById(R.id.rv_makes);
        rvModels = findViewById(R.id.rv_models);
        rvListings = findViewById(R.id.rv_listings);

        makeAdapter = new MakeAdapter(new ArrayList<>(), new MakeAdapter.OnMakeClickListener() {
            @Override
            public void onMakeClick(Make make) {
                loadModelsForMake(make);
            }
        });
        modelAdapter = new ModelAdapter(new ArrayList<>());

        rvMakes.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvMakes.setAdapter(makeAdapter);

        rvModels.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvModels.setAdapter(modelAdapter);

        listingAdapter = new ListingAdapter();
        rvListings.setLayoutManager(new LinearLayoutManager(this));
        rvListings.setAdapter(listingAdapter);
        loadAllListings();

        loadMakes();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_auctions) {
                return true;
            }
            return false;
        });



        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }

        TextView labelPopularMakes = findViewById(R.id.label_top_categories);
        TextView labelAllListings = findViewById(R.id.label_all_listings);

        labelPopularMakes.setOnClickListener(v -> {
            if (rvMakes.getVisibility() == View.VISIBLE) {
                rvMakes.setVisibility(View.GONE);
                rvModels.setVisibility(View.GONE);
            } else {
                rvMakes.setVisibility(View.VISIBLE);
                rvModels.setVisibility(View.VISIBLE);
            }
        });

        labelAllListings.setOnClickListener(v -> {
            if (rvListings.getVisibility() == View.VISIBLE) {
                rvListings.setVisibility(View.GONE);
                } else {
                rvListings.setVisibility(View.VISIBLE);
            }
            });

    }

    private void loadMakes() {
        db.collection("Makes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Make> makes = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String name = doc.getString("name");
                        if (name == null) name = doc.getId();
                        makes.add(new Make(name, doc.getId()));
                    }
                    makeAdapter.update(makes);
                    if (!makes.isEmpty()) {
                        Make first = makes.get(0);
                        selectedMakeId = first.getId();
                        makeAdapter.setSelectedId(selectedMakeId);
                        loadModelsForMake(first);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to load makes.", Toast.LENGTH_SHORT).show();
                    Log.e("MainActivity", "loadMakes failed", e);
                });
    }

    private void loadModelsForMake(Make make) {
        selectedMakeId = make.getId();
        makeAdapter.setSelectedId(selectedMakeId);
        db.collection("Makes")
                .document(make.getId())
                .collection("Models")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Model> models = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String name = doc.getString("name");
                        if (name == null) name = doc.getId();
                        models.add(new Model(name, doc.getId()));
                    }
                    modelAdapter.update(models);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to load models for " + make.getName(), Toast.LENGTH_SHORT).show();
                    Log.e("MainActivity", "loadModels failed", e);
                });
    }

    private void loadAllListings() {
        Log.d("MainActivity", "Loading listings...");
        db.collection("listings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        Log.w("MainActivity", "No listings found.");
                        Toast.makeText(this, "No listings available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Listing> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Listing l = doc.toObject(Listing.class);
                        if (l != null) {
                            Log.d("MainActivity", "Loaded: " + l.getTitle());
                            list.add(l);
                        } else {
                            Log.w("MainActivity", "Null listing from doc ID: " + doc.getId());
                        }
                    }
                    listingAdapter.update(list);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load listings", Toast.LENGTH_SHORT).show();
                    Log.e("MainActivity", "loadAllListings failed", e);
                });
    }



    public static class MakeAdapter extends RecyclerView.Adapter<MakeAdapter.MakeVH> {

        public interface OnMakeClickListener {
            void onMakeClick(Make make);
        }

        private List<Make> makes;
        private final OnMakeClickListener listener;
        private String selectedId = null;

        public MakeAdapter(List<Make> makes, OnMakeClickListener listener) {
            this.makes = makes;
            this.listener = listener;
        }

        public void update(List<Make> newMakes) {
            this.makes = newMakes;
            notifyDataSetChanged();
        }

        public void setSelectedId(String id) {
            this.selectedId = id;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public MakeVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_make, parent, false);
            return new MakeVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull MakeVH holder, int position) {
            Make make = makes.get(position);
            holder.name.setText(make.getName());
            if (make.getId().equals(selectedId)) {
                holder.name.setAlpha(1f);
                holder.itemView.setElevation(8f);
            } else {
                holder.name.setAlpha(0.7f);
                holder.itemView.setElevation(0f);
            }
            holder.itemView.setOnClickListener(v -> listener.onMakeClick(make));
        }

        @Override
        public int getItemCount() {
            return makes.size();
        }

        static class MakeVH extends RecyclerView.ViewHolder {
            TextView name;

            public MakeVH(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.make_name);
            }
        }
    }

    public static class ModelAdapter extends RecyclerView.Adapter<ModelAdapter.ModelVH> {

        private List<Model> models;

        public ModelAdapter(List<Model> models) {
            this.models = models;
        }

        public void update(List<Model> newModels) {
            this.models = newModels;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ModelVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_model, parent, false);
            return new ModelVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ModelVH holder, int position) {
            Model m = models.get(position);
            holder.name.setText(m.getName());
        }

        @Override
        public int getItemCount() {
            return models.size();
        }

        static class ModelVH extends RecyclerView.ViewHolder {
            TextView name;

            public ModelVH(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.model_name);
            }
        }
    }

    public static class ListingAdapter extends RecyclerView.Adapter<ListingAdapter.VH> {
        private final List<Listing> items = new ArrayList<>();

        public void update(List<Listing> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_car_listing, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Listing l = items.get(position);

            String title = (l.getMake() != null ? l.getMake() : "") + " " + (l.getModel() != null ? l.getModel() : "");
            holder.title.setText(title.trim());

            String location = l.getLocation() != null ? l.getLocation() : "-";

            String sub = location + " · " + l.getMileage() + " km · " + l.getYear();
            holder.sub.setText(sub);

            holder.price.setText("$" + String.format("%,d", l.getPrice()));
        }


        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView title, sub, price;

            public VH(@NonNull View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.listing_title);
                sub = itemView.findViewById(R.id.listing_sub);
                price = itemView.findViewById(R.id.listing_price);
            }
        }
    }
}
