package com.example.nutrilicious;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ContentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AccountStore.requireSession(this)) return;
        setContentView(R.layout.activity_content);



        RecyclerView recipeRecyclerView = findViewById(R.id.recipe_container);
        TextView emptyMessage = findViewById(R.id.empty_message);

        // Retrieve data from Intent
        Intent intent = getIntent();
        String genreName = intent.getStringExtra("genre_name");
        ArrayList<RecipeModel> recipes = (ArrayList<RecipeModel>) intent.getSerializableExtra("recipes");
        Button backToHomeButton = findViewById(R.id.back_to_home_button);
        backToHomeButton.setOnClickListener(v ->
        { Intent intent1 = new Intent(ContentActivity.this, HomePage.class);
            startActivity(intent1); finish(); });

        // Fallback: if there are no recipes to show, display a clear message
        // instead of a blank screen (this also avoids a crash if the list is missing)
        if (recipes == null || recipes.isEmpty()) {
            recipeRecyclerView.setVisibility(View.GONE);
            emptyMessage.setVisibility(View.VISIBLE);
        } else {
            // Set up the RecyclerView
            recipeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            RecipeAdapter recipeAdapter = new RecipeAdapter(this, recipes);
            recipeRecyclerView.setAdapter(recipeAdapter);
        }
    }
}

