package com.example.lezzetotobusu.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity
public class Recipe {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String ingredients;
    private String steps;
    private String imageUri;
    private String category;

    public Recipe() {}

    @Ignore
    public Recipe(String title, String ingredients, String steps, String imageUri, String category) {
        this.title = title;
        this.ingredients = ingredients;
        this.steps = steps;
        this.imageUri = imageUri;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
