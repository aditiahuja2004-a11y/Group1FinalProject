package com.example.nutrilicious;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HomePage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AccountStore.requireSession(this)) return;
        setContentView(R.layout.activity_home_page);
        ImageButton exerciseButton = findViewById(R.id.exercise_button);
        exerciseButton.setOnClickListener(v ->
        { Intent intent = new Intent(HomePage.this, ExerciseActivity.class);
            startActivity(intent); });
        ImageButton noteButton = findViewById(R.id.notes);
        noteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(HomePage.this, NotesActivity.class);
                startActivity(intent);
            }
        });
        ImageButton healthbtn=findViewById(R.id.healthtracker);
        healthbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent2=new Intent(HomePage.this, HealthTracker.class);
                startActivity(intent2);
            }
        });
        ImageButton profbtn=findViewById(R.id.profile);
        profbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent4=new Intent(HomePage.this, Profile.class);
                startActivity(intent4);
            }
        });



        TextView userTextView = findViewById(R.id.user);
        try { userTextView.setText("Hey " + AccountStore.profile(this).optString("name", AccountStore.username())); }
        catch (RuntimeException e) { AccountStore.signOut(); AccountStore.requireSession(this); return; }
        findViewById(R.id.logout_button).setOnClickListener(v -> {
            AccountStore.signOut();
            AccountStore.requireSession(this);
        });

        ArrayList<genremodel> arrayList = new ArrayList<>();
        arrayList.add(new genremodel(R.drawable.breakfastimg, "Breakfast", getBreakfastRecipes()));
        arrayList.add(new genremodel(R.drawable.lunch, "Lunch", getLunchRecipes()));
        arrayList.add(new genremodel(R.drawable.dinner, "Dinner", getDinnerRecipes()));
        arrayList.add(new genremodel(R.drawable.snack, "Snack", getSnackRecipes()));
        arrayList.add(new genremodel(R.drawable.dessert, "Dessert", getDessertRecipes()));
        arrayList.add(new genremodel(R.drawable.soup, "Soups", getSoupRecipes()));
        arrayList.add(new genremodel(R.drawable.beverage, "Beverages", getBeverageRecipes()));
        arrayList.add(new genremodel(R.drawable.vegan, "All Vegan", getVeganRecipes()));

        RecyclerView recyclerView = findViewById(R.id.recycler);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        genreadapter adapter = new genreadapter(this, arrayList);
        recyclerView.setAdapter(adapter);
    }

    private ArrayList<RecipeModel> getBreakfastRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Avocado Toast with Poached Egg",
                "20 mins",
                "Bread, avocado, salt, pepper, lime juice, water, vinegar, egg",
                "1. Toast bread slices.\n" +
                        "2. Cut avocado in half.\n" +
                        "3. Remove pit and scoop avocado.\n" +
                        "4. Mash avocado in a bowl.\n" +
                        "5. Add salt, pepper, and lime juice.\n" +
                        "6. Spread avocado on toast.\n" +
                        "7. Bring water to a simmer.\n" +
                        "8. Add vinegar to water.\n" +
                        "9. Crack egg into a bowl.\n" +
                        "10. Slide egg into simmering water.\n" +
                        "11. Cook egg for 3 minutes.\n" +
                        "12. Remove egg with a slotted spoon.\n" +
                        "13. Place poached egg on avocado toast.\n" +
                        "14. Sprinkle with salt and pepper.\n" +
                        "15. Serve immediately.",
                "https://terabox.com/s/1kMNvgTJtWxK7DindN431qg"
        ));

        recipes.add(new RecipeModel(
                "Greek Yoghurt Parfait with Berries and Almonds",
                "10 mins",
                "Greek yogurt, mixed berries, sliced almonds, honey (optional)",
                "1. Layer Greek yogurt in a glass.\n" +
                        "2. Add a layer of mixed berries.\n" +
                        "3. Sprinkle sliced almonds on top.\n" +
                        "4. Repeat layers if desired.\n" +
                        "5. Drizzle with honey if desired.",
                "https://terabox.com/s/1rJeayYvH9SSljzvInGw0bA"
        ));

        recipes.add(new RecipeModel(
                "Oatmeal with Banana and Fruits",
                "5 mins",
                "Oatmeal, banana, mixed fruits, honey or maple syrup (optional)",
                "1. Cook oatmeal according to package instructions.\n" +
                        "2. Slice banana and add to oatmeal.\n" +
                        "3. Top with mixed fruits.\n" +
                        "4. Drizzle with honey or maple syrup if desired.\n" +
                        "5. Serve warm.",
                "https://terabox.com/s/1ggGouJWtw_jKtsCbE8vWtw"
        ));

        recipes.add(new RecipeModel(
                "Veggie Scramble with Spinach and Feta",
                "15 mins",
                "Eggs, olive oil, spinach, feta cheese",
                "1. Beat eggs in a bowl.\n" +
                        "2. Heat a pan and add olive oil.\n" +
                        "3. Add spinach and cook until wilted.\n" +
                        "4. Pour in the eggs and scramble.\n" +
                        "5. Add crumbled feta cheese.\n" +
                        "6. Cook until eggs are done.\n" +
                        "7. Serve warm.",
                "https://terabox.com/s/11t6DiqbHYmRQY7aqMppGQQ"
        ));

        recipes.add(new RecipeModel(
                "Chia Seed Pudding with Mango and Coconut",
                "30 mins",
                "Chia seeds, coconut milk, sweetener (optional), mango, shredded coconut",
                "1. Mix chia seeds and coconut milk in a bowl.\n" +
                        "2. Add a sweetener if desired.\n" +
                        "3. Refrigerate for at least 4 hours.\n" +
                        "4. Stir occasionally.\n" +
                        "5. Top with diced mango and shredded coconut before serving.",
                "https://terabox.com/s/1h8tageHNRInYUJ0EcwjDLw"
        ));

        return recipes;
    }

    private ArrayList<RecipeModel> getLunchRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Quinoa Salad with Chickpeas, Avocado and Lemon Tahini Dressing",
                "15 mins",
                "Quinoa, tahini, lemon juice, garlic, salt, pepper, water (if needed), chickpeas, avocado, chopped vegetables",
                "1. Cook quinoa according to package instructions.\n" +
                        "2. In a bowl, whisk together tahini, lemon juice, garlic, salt, and pepper.\n" +
                        "3. Add water to thin the dressing if needed.\n" +
                        "4. In a large bowl, combine cooked quinoa, chickpeas, diced avocado, and chopped vegetables.\n" +
                        "5. Drizzle the dressing over the salad and toss to combine.\n" +
                        "6. Serve chilled or at room temperature.",
                "https://terabox.com/s/1Os4dJoBEwCsYXq6ZnCgVJg"
        ));

        recipes.add(new RecipeModel(
                "Grilled Chicken and Veggie Wrap",
                "30 mins",
                "Chicken breasts, olive oil, lemon juice, garlic, salt, pepper, tortillas, grilled vegetables, lettuce, sauce",
                "1. Marinate chicken breasts in olive oil, lemon juice, garlic, salt, and pepper for 15 minutes.\n" +
                        "2. Grill chicken over medium-high heat until cooked through.\n" +
                        "3. Slice grilled chicken into strips.\n" +
                        "4. Warm tortillas on the grill or in a pan.\n" +
                        "5. Assemble wraps with chicken, grilled vegetables, lettuce, and your favorite sauce.\n" +
                        "6. Roll up the tortillas and serve immediately.",
                "https://terabox.com/s/1VCH4ICDK8Je6S8pfgXST6A"
        ));

        recipes.add(new RecipeModel(
                "Salmon and Avocado Bowl",
                "25 mins",
                "Quinoa, salmon fillets, avocado, mixed greens, olive oil, lemon juice, salt, pepper",
                "1. Cook quinoa according to package instructions.\n" +
                        "2. Pan-sear salmon fillets until cooked to desired doneness.\n" +
                        "3. In a bowl, add cooked quinoa, diced avocado, and mixed greens.\n" +
                        "4. Top with seared salmon.\n" +
                        "5. Drizzle with olive oil, lemon juice, and a pinch of salt and pepper.\n" +
                        "6. Serve warm or chilled.",
                "https://terabox.com/s/14Mfy7Xt4VjpXRTduaaWLFA"
        ));

        recipes.add(new RecipeModel(
                "Sweet Potato and Black Bean Bowl",
                "20 mins",
                "Sweet potatoes, olive oil, salt, pepper, black beans, brown rice, tomatoes, corn, avocado, lime juice, cilantro",
                "1. Roast diced sweet potatoes in olive oil, salt, and pepper until tender.\n" +
                        "2. In a bowl, combine roasted sweet potatoes, black beans, and cooked brown rice.\n" +
                        "3. Add diced tomatoes, corn, and diced avocado.\n" +
                        "4. Drizzle with lime juice and sprinkle with cilantro.\n" +
                        "5. Toss gently to combine and serve.",
                "https://terabox.com/s/1YTZyI34fQsiWpwnIXzT6XQ"
        ));

        recipes.add(new RecipeModel(
                "Chickpea and Spinach Curry",
                "30 mins",
                "Olive oil, onions, garlic, ginger, curry powder, canned chickpeas, tomatoes, coconut milk, spinach, salt, pepper, rice or naan",
                "1. Heat olive oil in a large pot over medium heat.\n" +
                        "2. Add diced onions and cook until translucent.\n" +
                        "3. Stir in minced garlic, grated ginger, and curry powder; cook for 1 minute.\n" +
                        "4. Add canned chickpeas (drained and rinsed), diced tomatoes, and coconut milk.\n" +
                        "5. Bring to a simmer and cook for 20 minutes, stirring occasionally.\n" +
                        "6. Add fresh spinach and cook until wilted.\n" +
                        "7. Season with salt and pepper to taste.\n" +
                        "8. Serve hot over rice or with naan bread.",
                "https://terabox.com/s/18_e70-AfQs_bvYVrJX8RNw"
        ));


        return recipes;
    }

    private ArrayList<RecipeModel> getDinnerRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Baked Salmon with Roasted Vegetables",
                "30 mins",
                "Salmon fillets, salt, pepper, olive oil, vegetables (bell peppers, zucchini, carrots)",
                "1. Preheat oven to 400°F (200°C).\n" +
                        "2. Season salmon fillets with salt, pepper, and olive oil.\n" +
                        "3. Place salmon on a baking sheet.\n" +
                        "4. Add chopped vegetables (like bell peppers, zucchini, and carrots) around salmon.\n" +
                        "5. Drizzle vegetables with olive oil and season with salt and pepper.\n" +
                        "6. Bake for 20-25 minutes until salmon is cooked through.\n" +
                        "7. Serve immediately.",
                "https://terabox.com/s/1rDL3Gi7FfKHNj2tP5ZQuug"
        ));

        recipes.add(new RecipeModel(
                "Zucchini Noodles with Pesto and Grilled Chicken",
                "40 mins",
                "Zucchini, chicken breasts, salt, pepper, olive oil, pesto sauce",
                "1. Spiralize zucchinis to make noodles.\n" +
                        "2. Season chicken breasts with salt, pepper, and olive oil.\n" +
                        "3. Grill chicken over medium-high heat until cooked through.\n" +
                        "4. Slice grilled chicken into strips.\n" +
                        "5. In a pan, toss zucchini noodles with pesto sauce.\n" +
                        "6. Cook for 2-3 minutes until noodles are tender.\n" +
                        "7. Serve zucchini noodles topped with grilled chicken.",
                "https://terabox.com/s/1PObCpotFi5cQvdeQ0ZpLXA"
        ));

        recipes.add(new RecipeModel(
                "Cauliflower Rice Stir Fry with Shrimp",
                "45 mins",
                "Cauliflower, olive oil, shrimp, vegetables (bell peppers, carrots, peas)",
                "1. Grate cauliflower to make cauliflower rice.\n" +
                        "2. Heat olive oil in a pan.\n" +
                        "3. Add shrimp and cook until pink.\n" +
                        "4. Remove shrimp from the pan.\n" +
                        "5. Add diced vegetables (like bell peppers, carrots, and peas) to the pan.\n" +
                        "6. Stir fry vegetables until tender.\n" +
                        "7. Add cauliflower rice and cook for 5 minutes.\n" +
                        "8. Return shrimp to the pan and toss to combine.\n" +
                        "9. Serve immediately.",
                "https://terabox.com/s/1eMmJPZMAu5sWrWnbG7U3EQ"
        ));

        recipes.add(new RecipeModel(
                "Vegetable and Lentil Curry",
                "25 mins",
                "Oil, onions, garlic, ginger, vegetables (potatoes, carrots, bell peppers), lentils, curry powder, tomato sauce, water or vegetable broth, rice or naan",
                "1. Heat oil in a pot.\n" +
                        "2. Add diced onions and cook until translucent.\n" +
                        "3. Add minced garlic and ginger, cook for 1 minute.\n" +
                        "4. Add diced vegetables (like potatoes, carrots, and bell peppers) and cook for 5 minutes.\n" +
                        "5. Stir in lentils, curry powder, and tomato sauce.\n" +
                        "6. Add water or vegetable broth and bring to a boil.\n" +
                        "7. Reduce heat and simmer until lentils and vegetables are tender.\n" +
                        "8. Serve hot with rice or naan.",
                "https://terabox.com/s/1eMmJPZMAu5sWrWnbG7U3EQ"
        ));

        recipes.add(new RecipeModel(
                "Spaghetti Squash with Marinara and Turkey Meatballs",
                "20 mins",
                "Spaghetti squash, ground turkey, breadcrumbs, egg, garlic, salt, pepper, marinara sauce",
                "1. Preheat oven to 400°F (200°C).\n" +
                        "2. Cut spaghetti squash in half and remove seeds.\n" +
                        "3. Place squash halves face down on a baking sheet.\n" +
                        "4. Bake for 30-40 minutes until tender.\n" +
                        "5. In a bowl, mix ground turkey with breadcrumbs, egg, garlic, salt, and pepper to make meatballs.\n" +
                        "6. Form mixture into small meatballs and bake on a separate baking sheet for 15-20 minutes.\n" +
                        "7. Heat marinara sauce in a pot.\n" +
                        "8. Use a fork to scrape out spaghetti squash strands.\n" +
                        "9. Serve squash topped with marinara sauce and turkey meatballs.",
                "https://terabox.com/s/1V4vU9f-2BkXs9Lyv7VKSqw"
        ));

        return recipes;
    }

    private ArrayList<RecipeModel> getSnackRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Chia Pudding",
                "10 mins",
                "Chia seeds, almond milk, sweetener (optional), fresh fruits",
                "1. Mix chia seeds and almond milk in a bowl.\n" +
                        "2. Add a sweetener if desired.\n" +
                        "3. Refrigerate for at least 4 hours.\n" +
                        "4. Stir occasionally.\n" +
                        "5. Top with fresh fruits before serving.",
                "https://terabox.com/s/1AB04xqyF6XZ5oHMngwfUuQ"
        ));

        recipes.add(new RecipeModel(
                "Cottage Cheese with Cucumber and Tomato",
                "20 mins",
                "Cucumber, tomato, cottage cheese, salt, pepper, olive oil",
                "1. Dice cucumber and tomato into small pieces.\n" +
                        "2. In a bowl, mix cottage cheese with diced cucumber and tomato.\n" +
                        "3. Season with salt, pepper, and a drizzle of olive oil.\n" +
                        "4. Serve immediately as a refreshing snack.",
                "https://terabox.com/s/12JbYtCshFRm5b0DnIQ1j1Q"
        ));

        recipes.add(new RecipeModel(
                "Rice Cakes with Almond Butter and Banana",
                "30 mins",
                "Almond butter, rice cakes, banana, cinnamon or chia seeds (optional)",
                "1. Spread almond butter on rice cakes.\n" +
                        "2. Slice banana and place on top of the almond butter.\n" +
                        "3. Sprinkle with cinnamon or chia seeds if desired.\n" +
                        "4. Serve immediately as a quick and nutritious snack.",
                "https://terabox.com/s/1VOjDh8dp2OYYNTAeEnAFdw"
        ));

        recipes.add(new RecipeModel(
                "Hummus and Veggies",
                "15 mins",
                "Chickpeas, tahini, lemon juice, garlic, olive oil, vegetables (carrots, bell peppers, cucumbers)",
                "1. Prepare hummus by blending chickpeas, tahini, lemon juice, garlic, and olive oil.\n" +
                        "2. Slice vegetables like carrots, bell peppers, and cucumbers into sticks.\n" +
                        "3. Serve hummus in a bowl with the veggie sticks on the side.\n" +
                        "4. Enjoy as a healthy and tasty snack.",
                "https://terabox.com/s/1scewjt9LNVjF8V-TyWBLtQ"
        ));

        recipes.add(new RecipeModel(
                "Hard Boiled Eggs with Avocado",
                "10 mins",
                "Eggs, avocado, lime juice, salt, pepper",
                "1. Hard boil eggs and let them cool.\n" +
                        "2. Peel the eggs and slice them in half.\n" +
                        "3. Dice avocado and mix with a bit of lime juice, salt, and pepper.\n" +
                        "4. Place a spoonful of avocado mixture on each egg half.\n" +
                        "5. Serve immediately.",
                "https://terabox.com/s/1JsMiJa_6UVkwa2vvvVzpIQ"
        ));

        return recipes;
    }

    private ArrayList<RecipeModel> getDessertRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Avocado Chocolate Mousse",
                "60 mins",
                "Avocados, cocoa powder, honey, almond milk, fresh berries or mint leaves",
                "1. Blend ripe avocados, cocoa powder, and honey in a blender.\n" +
                        "2. Add a splash of almond milk for a smoother texture.\n" +
                        "3. Blend until creamy and smooth.\n" +
                        "4. Pour the mixture into serving cups.\n" +
                        "5. Refrigerate for at least 1 hour before serving.\n" +
                        "6. Garnish with fresh berries or mint leaves before serving.",
                "https://terabox.com/s/1PWav4DvlDizVW2aA6t6c6Q"
        ));

        recipes.add(new RecipeModel(
                "Baked Apple with Cinnamon",
                "30 mins",
                "Apples, cinnamon, brown sugar, chopped nuts, butter, vanilla ice cream",
                "1. Preheat oven to 350°F (175°C).\n" +
                        "2. Core the apples and place them on a baking sheet.\n" +
                        "3. Fill each apple with a mixture of cinnamon, brown sugar, and chopped nuts.\n" +
                        "4. Drizzle with melted butter.\n" +
                        "5. Bake for 20-25 minutes until apples are tender.\n" +
                        "6. Serve warm with a scoop of vanilla ice cream.",
                "https://terabox.com/s/1XvvI51gNrzypqMqx95PRzQ"
        ));

        recipes.add(new RecipeModel(
                "Banana Ice Cream",
                "25 mins",
                "Bananas, vanilla extract, chocolate chips or nuts (optional)",
                "1. Slice bananas and freeze them for at least 2 hours.\n" +
                        "2. Blend frozen banana slices until creamy and smooth.\n" +
                        "3. Add a splash of vanilla extract and blend again.\n" +
                        "4. Serve immediately or freeze for a firmer texture.\n" +
                        "5. Optionally, top with chocolate chips or nuts before serving.",
                "https://terabox.com/s/1i0oZyBWLE3UCgzV0FQOHhg"
        ));

        recipes.add(new RecipeModel(
                "Coconut Macaroons",
                "45 mins",
                "Shredded coconut, sweetened condensed milk, vanilla extract, melted chocolate (optional)",
                "1. Preheat oven to 325°F (165°C).\n" +
                        "2. In a bowl, mix shredded coconut, sweetened condensed milk, and vanilla extract.\n" +
                        "3. Drop spoonfuls of the mixture onto a baking sheet lined with parchment paper.\n" +
                        "4. Bake for 20-25 minutes until golden brown.\n" +
                        "5. Let cool completely before serving.\n" +
                        "6. Optionally, dip the bottoms in melted chocolate for an extra treat.",
                "https://terabox.com/s/1yAkHxKTrfFdYhtYD2ySAsA"
        ));

        recipes.add(new RecipeModel(
                "Baked Pears with Walnuts and Honey",
                "50 mins",
                "Pears, walnuts, honey, Greek yogurt (optional)",
                "1. Preheat oven to 375°F (190°C).\n" +
                        "2. Halve the pears and remove the cores.\n" +
                        "3. Place pear halves in a baking dish.\n" +
                        "4. Fill the centers with chopped walnuts and a drizzle of honey.\n" +
                        "5. Bake for 30-35 minutes until pears are tender.\n" +
                        "6. Serve warm, optionally with a dollop of Greek yogurt.",
                "https://terabox.com/s/1e4zk3IF786moVEEtma4wMQ"
        ));

        return recipes;
    }

    private ArrayList<RecipeModel> getSoupRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Butternut Squash Soup",
                "25 mins",
                "Butternut squash, onions, garlic, vegetable broth, salt, pepper, cream, fresh herbs",
                "1. Peel and cube butternut squash.\n" +
                        "2. Sauté diced onions and garlic in a pot until translucent.\n" +
                        "3. Add butternut squash cubes and vegetable broth.\n" +
                        "4. Bring to a boil and then simmer until squash is tender.\n" +
                        "5. Puree the soup using an immersion blender.\n" +
                        "6. Add salt, pepper, and a splash of cream.\n" +
                        "7. Serve hot, garnished with fresh herbs.",
                "https://terabox.com/s/1nvPJR3DRFifY0Sjcf84S9Q"
        ));

        recipes.add(new RecipeModel(
                "Lentil Soup",
                "30 mins",
                "Lentils, onions, carrots, celery, tomatoes, vegetable broth, salt, pepper, spices, parsley",
                "1. Rinse lentils under cold water.\n" +
                        "2. Sauté diced onions, carrots, and celery in a pot.\n" +
                        "3. Add lentils, diced tomatoes, and vegetable broth.\n" +
                        "4. Season with salt, pepper, and your favorite spices.\n" +
                        "5. Bring to a boil, then simmer until lentils are tender.\n" +
                        "6. Puree part of the soup for a thicker consistency.\n" +
                        "7. Serve warm, garnished with fresh parsley.",
                "https://terabox.com/s/1XWrlai9iYr0Vw0BnwUztUA"
        ));

        recipes.add(new RecipeModel(
                "Tomato Basil Soup",
                "35 mins",
                "Onions, garlic, canned tomatoes, vegetable broth, basil, salt, pepper, sugar, cream",
                "1. Sauté diced onions and garlic in a pot until fragrant.\n" +
                        "2. Add canned tomatoes and vegetable broth.\n" +
                        "3. Bring to a boil and then simmer for 20 minutes.\n" +
                        "4. Add fresh basil leaves and blend the soup until smooth.\n" +
                        "5. Season with salt, pepper, and a pinch of sugar.\n" +
                        "6. Serve hot, garnished with a dollop of cream.",
                "https://terabox.com/s/1XWrlai9iYr0Vw0BnwUztUA"
        ));

        recipes.add(new RecipeModel(
                "Sweet Potato and Carrot Soup",
                "40 mins",
                "Sweet potatoes, carrots, onions, garlic, vegetable broth, salt, pepper, nutmeg, yogurt",
                "1. Peel and dice sweet potatoes and carrots.\n" +
                        "2. Sauté diced onions and garlic in a pot until translucent.\n" +
                        "3. Add sweet potatoes, carrots, and vegetable broth.\n" +
                        "4. Bring to a boil and then simmer until vegetables are tender.\n" +
                        "5. Puree the soup using an immersion blender.\n" +
                        "6. Add salt, pepper, and a dash of nutmeg.\n" +
                        "7. Serve hot, garnished with a swirl of yogurt.",
                "https://terabox.com/s/1iW8XiDh25DCDVQTMhxOZYA"
        ));

        recipes.add(new RecipeModel(
                "Minestrone Soup",
                "45 mins",
                "Olive oil, onions, carrots, celery, garlic, tomatoes, vegetable broth, tomato paste, zucchini, green beans, kidney beans, salt, pepper, oregano, basil, pasta, spinach, Parmesan",
                "1. Heat olive oil in a large pot over medium heat.\n" +
                        "2. Sauté diced onions, carrots, and celery until softened.\n" +
                        "3. Add minced garlic and cook for another minute.\n" +
                        "4. Stir in diced tomatoes, vegetable broth, and tomato paste.\n" +
                        "5. Add diced zucchini, green beans, and kidney beans.\n" +
                        "6. Season with salt, pepper, dried oregano, and basil.\n" +
                        "7. Bring to a boil, then reduce heat and simmer for 20 minutes.\n" +
                        "8. Add uncooked pasta and cook until tender.\n" +
                        "9. Stir in fresh spinach leaves and cook until wilted.\n" +
                        "10. Serve warm, garnished with grated Parmesan cheese and fresh basil.",
                "https://terabox.com/s/1v_jV6IuSr25QzHXVWf7PqA"
        ));


        return recipes;
    }

    private ArrayList<RecipeModel> getBeverageRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Green Detox Smoothie",
                "5 mins",
                "Spinach, banana, green apple, almond milk, lemon juice, lime (optional)",
                "1. Add spinach, banana, and green apple to a blender.\n" +
                        "2. Pour in almond milk and a squeeze of lemon juice.\n" +
                        "3. Blend until smooth.\n" +
                        "4. Serve chilled, optionally garnished with a slice of lime.",
                "https://terabox.com/s/18sDkZ-8OjsjCGSmnGVgkfw"
        ));

        recipes.add(new RecipeModel(
                "Berry Protein Smoothie",
                "10 mins",
                "Mixed berries, Greek yogurt, protein powder, almond milk, fresh berries (optional)",
                "1. Add mixed berries, Greek yogurt, and a scoop of protein powder to a blender.\n" +
                        "2. Pour in almond milk.\n" +
                        "3. Blend until smooth.\n" +
                        "4. Serve immediately, optionally topped with a few fresh berries.",
                "https://terabox.com/s/1NI2BsvHfrvzb6hcXJucbIw"
        ));

        recipes.add(new RecipeModel(
                "Turmeric Ginger Latte",
                "10 mins",
                "Milk (dairy or non-dairy), turmeric, ginger, black pepper, honey or maple syrup, cinnamon (optional)",
                "1. Heat milk (dairy or non-dairy) in a pot.\n" +
                        "2. Add ground turmeric, grated ginger, and a pinch of black pepper.\n" +
                        "3. Stir in a teaspoon of honey or maple syrup.\n" +
                        "4. Simmer for 5 minutes, then strain.\n" +
                        "5. Serve hot, optionally sprinkled with cinnamon.",
                "https://terabox.com/s/1VKHFijH6MaUslAi8K4e-xw"
        ));

        recipes.add(new RecipeModel(
                "Cucumber Mint Infused Water",
                "15 mins",
                "Cucumber, mint, cold water, lemon (optional)",
                "1. Slice cucumber and fresh mint leaves.\n" +
                        "2. Add them to a pitcher of cold water.\n" +
                        "3. Let it infuse in the refrigerator for at least an hour.\n" +
                        "4. Serve chilled, optionally garnished with a lemon slice.",
                "https://terabox.com/s/1CapcK966GKnT8JndruvVwA"
        ));

        recipes.add(new RecipeModel(
                "Homemade Iced Matcha Latte",
                "10 mins",
                "Matcha powder, hot water, ice, milk (dairy or non-dairy), honey or syrup (optional)",
                "1. Whisk matcha powder with a small amount of hot water until smooth.\n" +
                        "2. Fill a glass with ice.\n" +
                        "3. Pour in cold milk (dairy or non-dairy).\n" +
                        "4. Add the whisked matcha and stir well.\n" +
                        "5. Sweeten with honey or syrup if desired, and serve chilled.",
                "https://terabox.com/s/1UknH9K15XWkXGw0oR2kDiA"
        ));

        return recipes;
    }
    private ArrayList<RecipeModel> getVeganRecipes() {
        ArrayList<RecipeModel> recipes = new ArrayList<>();
        recipes.add(new RecipeModel(
                "Vegan Buddha Bowl",
                "5 mins",
                "Quinoa or brown rice, vegetables (spinach, carrots, cherry tomatoes), hummus or tahini dressing, avocado, seeds",
                "1. Cook quinoa or brown rice and let it cool.\n" +
                        "2. Prepare a variety of vegetables such as spinach, shredded carrots, and cherry tomatoes.\n" +
                        "3. Arrange the cooked grains and vegetables in a bowl.\n" +
                        "4. Add a dollop of hummus or tahini dressing.\n" +
                        "5. Top with avocado slices and a sprinkle of seeds.\n" +
                        "6. Serve immediately.",
                "https://terabox.com/s/1EnlK29fAMLuwX6obrS6sxg"
        ));

        recipes.add(new RecipeModel(
                "Vegan Stuffed Sweet Potato",
                "10 mins",
                "Sweet potatoes, black beans, corn, tomatoes, cumin, salt, pepper, avocado, cilantro",
                "1. Bake sweet potatoes until tender.\n" +
                        "2. While sweet potatoes are baking, prepare the stuffing by mixing black beans, corn, and diced tomatoes.\n" +
                        "3. Season with cumin, salt, and pepper.\n" +
                        "4. Once sweet potatoes are done, cut them in half and scoop out a bit of the flesh.\n" +
                        "5. Fill the sweet potato halves with the bean mixture.\n" +
                        "6. Top with avocado and cilantro.\n" +
                        "7. Serve warm.",
                "https://terabox.com/s/1oj4PCNyOIhHXeTvQ6FcEdA"
        ));

        recipes.add(new RecipeModel(
                "Vegan Chickpea Curry",
                "10 mins",
                "Onions, garlic, ginger, chickpeas, tomatoes, coconut milk, curry powder, cumin, turmeric, rice or naan, cilantro",
                "1. Sauté diced onions, garlic, and ginger in a pot until fragrant.\n" +
                        "2. Add chickpeas, diced tomatoes, and coconut milk.\n" +
                        "3. Stir in curry powder, cumin, and turmeric.\n" +
                        "4. Simmer for 10-15 minutes until flavors meld.\n" +
                        "5. Serve hot over rice or with naan bread.\n" +
                        "6. Garnish with fresh cilantro.",
                "https://terabox.com/s/1CZI99TV0Tke7yvX2qAGgUQ"
        ));

        recipes.add(new RecipeModel(
                "Vegan Lentil Tacos",
                "15 mins",
                "Lentils, onions, bell peppers, garlic, taco seasoning, water, taco shells, lettuce, salsa, avocado",
                "1. Cook lentils according to package instructions.\n" +
                        "2. Sauté diced onions, bell peppers, and garlic in a pan.\n" +
                        "3. Add cooked lentils, taco seasoning, and a splash of water.\n" +
                        "4. Simmer until flavors meld.\n" +
                        "5. Fill taco shells with the lentil mixture.\n" +
                        "6. Top with your favorite taco toppings like lettuce, salsa, and avocado.\n" +
                        "7. Serve immediately.",
                "https://terabox.com/s/1aAR5m7KG7oZ5IjQW0nKEGQ"
        ));

        recipes.add(new RecipeModel(
                "Vegan Zucchini Noodles with Pesto",
                "10 mins",
                "Zucchini, basil, garlic, pine nuts, nutritional yeast, olive oil, cherry tomatoes and extra basil (optional)",
                "1. Spiralize zucchinis to create noodles.\n" +
                        "2. Prepare a vegan pesto sauce by blending basil, garlic, pine nuts, nutritional yeast, and olive oil.\n" +
                        "3. Toss zucchini noodles with the pesto sauce.\n" +
                        "4. Serve immediately, optionally garnished with cherry tomatoes and extra basil.",
                "https://terabox.com/s/1iMjJXuJwVpNusinGGGnQ_g"
        ));

        return recipes;

    }
}