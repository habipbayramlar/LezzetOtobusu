package com.example.lezzetotobusu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lezzetotobusu.adapter.RecipeAdapter;
import com.example.lezzetotobusu.database.AppDatabase;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private AppDatabase database;
    private Spinner spinnerCategoryFilter;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCrate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerCategoryFilter = findViewById(R.id.spinnerCategoryFilter);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.categories_array,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoryFilter.setAdapter(spinnerAdapter);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter();
        recyclerView.setAdapter(adapter);

        fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddRecipeActivity.class);
            startActivity(intent);
        });

        database = AppDatabase.getInstance(this);

        database.recipeDao().getAllRecipes().observe(this, recipes -> adapter.setRecipeList(recipes));

        spinnerCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = parent.getItemAtPosition(position).toString();

                if (selectedCategory.equals("Hepsi")) {
                    database.recipeDao().getAllRecipes().observe(MainActivity.this, recipes -> adapter.setRecipeList(recipes));
                } else {
                    database.recipeDao().getRecipesByCategory(selectedCategory).observe(MainActivity.this, recipes -> adapter.setRecipeList(recipes));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                database.recipeDao().getAllRecipes().observe(MainActivity.this, recipes -> adapter.setRecipeList(recipes));
            }
        });
    }
}
