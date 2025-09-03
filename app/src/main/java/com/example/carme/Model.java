package com.example.carme;

public class Model {
    private String name;
    private String id;

    public Model() {}

    public Model(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }
}
