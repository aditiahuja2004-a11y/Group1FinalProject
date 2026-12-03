package com.example.nutrilicious;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {
    private Context context;
    private ArrayList<RecipeModel> recipes;

    public RecipeAdapter(Context context, ArrayList<RecipeModel> recipes) {
        this.context = context;
        this.recipes = recipes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.customforgenre, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecipeModel recipe = recipes.get(position);
        holder.recipeName.setText(recipe.getName());
        holder.recipeDuration.setText("Duration: " + recipe.getDuration());

        String ingredients = recipe.getIngredients();
        holder.recipeIngredients.setText("Ingredients: " +
                (ingredients == null || ingredients.trim().isEmpty()
                        ? "Not available yet" : ingredients));

        // Fallback: show a clear message if the instructions are missing
        if (recipe.getSteps() == null || recipe.getSteps().trim().isEmpty()) {
            holder.recipeSteps.setText("Preparation instructions are not available for this recipe yet.");
        } else {
            holder.recipeSteps.setText("Preparation instructions:\n" + recipe.getSteps());
        }

        // Fallback: show a clear message if there is no video link
        if (recipe.getVideoLink() == null || recipe.getVideoLink().trim().isEmpty()) {
            holder.recipeVideoLink.setText("No video available for this recipe.");
            holder.recipeVideoLink.setOnClickListener(null);
        } else {
            holder.recipeVideoLink.setText(recipe.getVideoLink());
            holder.recipeVideoLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent videoIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(recipe.getVideoLink()));
                    context.startActivity(videoIntent);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView recipeName, recipeDuration, recipeIngredients, recipeSteps, recipeVideoLink;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeName = itemView.findViewById(R.id.recipe_name);
            recipeDuration = itemView.findViewById(R.id.recipe_duration);
            recipeIngredients = itemView.findViewById(R.id.recipe_ingredients);
            recipeSteps = itemView.findViewById(R.id.recipe_steps);
            recipeVideoLink = itemView.findViewById(R.id.recipe_video_link);
        }
    }
}
