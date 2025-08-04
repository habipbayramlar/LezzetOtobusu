package com.example.lezzetotobusu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lezzetotobusu.R;

import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.ViewHolder> {

    private final List<String> ingredientList;
    private final OnDeleteClick listener;

    public interface OnDeleteClick {
        void onDelete(int position);
    }

    public IngredientAdapter(List<String> ingredientList, OnDeleteClick listener) {
        this.ingredientList = ingredientList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingredient, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.textName.setText(ingredientList.get(position));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(position));
    }

    @Override
    public int getItemCount() {
        return ingredientList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName;
        Button   btnDelete;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName  = itemView.findViewById(R.id.textIngredientName);
            btnDelete = itemView.findViewById(R.id.buttonDeleteIngredient);
        }
    }
}
