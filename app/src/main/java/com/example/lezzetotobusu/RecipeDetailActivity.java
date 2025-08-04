package com.example.lezzetotobusu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.lezzetotobusu.database.AppDatabase;
import com.example.lezzetotobusu.model.Recipe;

public class RecipeDetailActivity extends AppCompatActivity {

    private Recipe currentRecipe;
    private AppDatabase database;

    private ImageView imageRecipe;
    private TextView textTitle, textIngredients, textSteps;
    private Button buttonDelete, buttonEdit;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        database = AppDatabase.getInstance(this);

        imageRecipe = findViewById(R.id.imageRecipe);
        textTitle = findViewById(R.id.textTitle);
        textIngredients = findViewById(R.id.textIngredients);
        textSteps = findViewById(R.id.textSteps);

        buttonDelete = findViewById(R.id.buttonDelete);
        buttonEdit = findViewById(R.id.buttonEdit);

        int recipeId = getIntent().getIntExtra("recipeId", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "Tarif bulunamadı", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        new Thread(() -> {
            currentRecipe = database.recipeDao().getRecipeById(recipeId);
            runOnUiThread(() -> {
                if (currentRecipe != null) {
                    updateUI(currentRecipe);
                } else {
                    Toast.makeText(this, "Tarif bulunamadı", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();

        buttonDelete.setOnClickListener(v -> {
            if (currentRecipe != null) {
                new Thread(() -> {
                    database.recipeDao().deleteRecipe(currentRecipe);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Tarif silindi", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }).start();
            }
        });

        buttonEdit.setOnClickListener(v -> {
            if (currentRecipe != null) {
                Intent intent = new Intent(RecipeDetailActivity.this, AddRecipeActivity.class);
                intent.putExtra("recipeId", currentRecipe.getId());
                startActivity(intent);
                finish();
            }
        });
    }

    private void updateUI(Recipe recipe) {
        textTitle.setText(recipe.getTitle());
        textIngredients.setText(recipe.getIngredients());
        textSteps.setText(recipe.getSteps());

        String imageUri = recipe.getImageUri();
        if (imageUri != null && !imageUri.isEmpty()) {
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.rounded_image)
                    .into(imageRecipe);
        } else {
            imageRecipe.setImageResource(R.drawable.rounded_image);
        }
    }
}
