package com.example.carme;

import android.view.LayoutInflater;

public class Listing {

    private String title;
    private String make;
    private String model;
    private String location;
    private String imageUrl;
    private long price;
    private int year;
    private long mileage;
    private com.google.firebase.Timestamp createdAt;

    public Listing() {}

    public String getTitle() { return title; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public long getPrice() { return price; }
    public int getYear() { return year; }
    public long getMileage() { return mileage; }
    public String getLocation() { return location; }
    public String getImageUrl() { return imageUrl; }
    public com.google.firebase.Timestamp getCreatedAt() { return createdAt; }
}
