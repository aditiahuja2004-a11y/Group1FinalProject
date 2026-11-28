package com.example.nutrilicious;

import java.io.Serializable;
import java.util.ArrayList;

public class genremodel implements Serializable {
    private int image;
    private String genrename;
    private ArrayList<RecipeModel> recipes;

    public genremodel(int image, String genrename, ArrayList<RecipeModel> recipes) {
        this.image = image;
        this.genrename = genrename;
        this.recipes = recipes;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public String getGenrename() {
        return genrename;
    }

    public void setGenrename(String genrename) {
        this.genrename = genrename;
    }

    public ArrayList<RecipeModel> getRecipes() {
        return recipes;
    }

    public void setRecipes(ArrayList<RecipeModel> recipes) {
        this.recipes = recipes;
    }
}
