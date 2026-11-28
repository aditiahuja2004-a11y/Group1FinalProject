package com.example.nutrilicious;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ExerciseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise);

        RecyclerView exerciseRecyclerView = findViewById(R.id.exercise_recycler);
        exerciseRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Dummy data for the exercise videos
        ArrayList<VideoModel> exerciseVideos = new ArrayList<>();
        exerciseVideos.add(new VideoModel("Exercise 1", "https://terabox.com/s/1mrWEkQBewNksr_A6r_yMJw"));
        exerciseVideos.add(new VideoModel("Exercise 2", "https://terabox.com/s/1KmadCfSXxrl0pQ-0az2yYw"));
        exerciseVideos.add(new VideoModel("Exercise 3", "https://terabox.com/s/1V4PoWhedxFzDMGagab7REg"));
        exerciseVideos.add(new VideoModel("Exercise 4", "https://terabox.com/s/1SHpGOVWVmrvTg9q-6cbLAA"));
        exerciseVideos.add(new VideoModel("Exercise 5", "https://terabox.com/s/1gnKgkmYkG1wU_U2Bp75Nng"));

        ExerciseAdapter adapter = new ExerciseAdapter(this, exerciseVideos);
        exerciseRecyclerView.setAdapter(adapter);

        // Set up the Back to Home button
        Button backToHomeButton = findViewById(R.id.back_to_home_button);
        backToHomeButton.setOnClickListener(v -> {
            Intent intent = new Intent(ExerciseActivity.this, HomePage.class);
            startActivity(intent);
            finish();
        });
    }
}

