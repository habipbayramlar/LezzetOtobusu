package com.example.lezzetotobusu.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.lezzetotobusu.R;
import com.example.lezzetotobusu.RecipeDetailActivity;
import com.example.lezzetotobusu.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private final List<Recipe> recipeList = new ArrayList<>();

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);

        holder.textTitle.setText(recipe.getTitle());

        String ingredients = recipe.getIngredients();
        holder.textSummary.setText(
                (ingredients != null && !ingredients.isEmpty())
                        ? ingredients.split("\\n")[0]
                        : ""
        );

        if (recipe.getImageUri() != null && !recipe.getImageUri().isEmpty()) {
            Glide.with(holder.imgThumb.getContext())
                    .load(recipe.getImageUri())
                    .placeholder(R.drawable.rounded_image)
                    .into(holder.imgThumb);
        } else {
            holder.imgThumb.setImageResource(R.drawable.rounded_image);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), RecipeDetailActivity.class);

            intent.putExtra("recipeId", recipe.getId());

            intent.putExtra("title",       recipe.getTitle());
            intent.putExtra("ingredients", recipe.getIngredients());
            intent.putExtra("steps",       recipe.getSteps());
            intent.putExtra("imageUri",    recipe.getImageUri());
            intent.putExtra("category",    recipe.getCategory());

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    public void setRecipeList(List<Recipe> list) {
        recipeList.clear();
        recipeList.addAll(list);
        notifyDataSetChanged();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView imgThumb;
        TextView textTitle, textSummary;

        RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb    = itemView.findViewById(R.id.imgThumb);
            textTitle   = itemView.findViewById(R.id.textTitle);
            textSummary = itemView.findViewById(R.id.textSummary);
        }
    }
}
