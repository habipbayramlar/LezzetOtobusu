package com.example.lezzetotobusu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lezzetotobusu.adapter.RecipeAdapter;
import com.example.lezzetotobusu.database.AppDatabase;
import com.example.lezzetotobusu.model.Recipe;

import java.util.List;

public class RecipeListActivity extends AppCompatActivity implements OnRecipeClickListener {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        recyclerView = findViewById(R.id.recyclerViewRecipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        database = AppDatabase.getInstance(this);

        loadRecipes();
    }

    private void loadRecipes() {
        new Thread(() -> {
            List<Recipe> recipes = database.recipeDao().getAllRecipes();
            runOnUiThread(() -> {
                if (recipes.isEmpty()) {
                    Toast.makeText(this, "Henüz tarif eklenmedi", Toast.LENGTH_SHORT).show();
                }
                adapter = new RecipeAdapter(recipes, this);
                recyclerView.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    public void onRecipeClick(Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra("recipeId", recipe.getId());
        startActivity(intent);
    }
}
