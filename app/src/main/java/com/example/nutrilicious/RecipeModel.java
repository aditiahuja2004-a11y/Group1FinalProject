package com.example.nutrilicious;

import java.io.Serializable;

public class RecipeModel implements Serializable {
    private String name;
    private String duration;
    private String ingredients;
    private String steps;
    private String videoLink;

    public RecipeModel(String name, String duration, String steps, String videoLink) {
        this(name, duration, "", steps, videoLink);
    }

    public RecipeModel(String name, String duration, String ingredients, String steps, String videoLink) {
        this.ingredients = ingredients;
        this.name = name;
        this.duration = duration;
        this.steps = steps;
        this.videoLink = videoLink;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getSteps() {
        return steps;
    }

    public void setSteps(String steps) {
        this.steps = steps;
    }

    public String getVideoLink() {
        return videoLink;
    }

    public void setVideoLink(String videoLink) {
        this.videoLink = videoLink;
    }
}

