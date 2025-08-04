package com.example.lezzetotobusu.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.lezzetotobusu.model.Recipe;

import java.util.List;

@Dao
public interface RecipeDao {


    @Insert
    void insertRecipe(Recipe recipe);

    @Delete
    void deleteRecipe(Recipe recipe);

    @Update
    void updateRecipe(Recipe recipe);



    @Query("SELECT * FROM Recipe ORDER BY id DESC")
    LiveData<List<Recipe>> getAllRecipes();

    @Query("SELECT * FROM Recipe WHERE category = :category ORDER BY id DESC")
    LiveData<List<Recipe>> getRecipesByCategory(String category);

    @Query("SELECT * FROM Recipe WHERE id = :id LIMIT 1")
    Recipe getRecipeById(int id);


}
