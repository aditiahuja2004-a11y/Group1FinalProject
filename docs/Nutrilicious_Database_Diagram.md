# Nutrilicious — Initial Database Structure

Initial database design for the Nutrilicious Android app, derived from the current code
(models `RecipeModel`, `VideoModel`, `genremodel`, plus `Profile`, `FragmentSignUp`,
`Fragment_Login`, and `HealthTracker`).

The diagram is written in **Mermaid** (`erDiagram` syntax), so GitHub renders it
automatically right in this file. The same diagram is also saved as
`Nutrilicious_Database_Diagram.mmd` (source) and `Nutrilicious_Database_Diagram.png` (image).

```mermaid
erDiagram
    USERS ||--o{ HEALTH_RECORDS : "logs"
    CATEGORIES ||--o{ RECIPES : "contains"

    USERS {
        int user_id PK
        string username UK
        string password_hash
        string name
        string email UK
        decimal height
        int age
        string gender
        string goal
        string workout_day
    }

    CATEGORIES {
        int category_id PK
        string name
        string image
    }

    RECIPES {
        int recipe_id PK
        int category_id FK
        string name
        string duration
        string steps
        string video_link
    }

    EXERCISE_VIDEOS {
        int video_id PK
        string title
        string url
    }

    HEALTH_RECORDS {
        int record_id PK
        int user_id FK
        date record_date
        decimal calories_intake
        decimal calories_burnt
        decimal water_intake_litres
    }
```

## Tables and where they come from in the code

| Table | Source in code | Notes |
|---|---|---|
| `USERS` | `FragmentSignUp` (username, password) + `Profile` (name, email, height, age, gender, goal, workoutDay) | Today this data lives in Android `SharedPreferences` ("MyPrefs"), which only supports a single user. The password should be stored hashed (`password_hash`), never in plain text. |
| `CATEGORIES` | `genremodel` (genrename, image) | The 8 genres hardcoded in `HomePage`: Breakfast, Lunch, Dinner, Snack, Dessert, Soups, Beverages, All Vegan. `image` is a drawable resource in the code; in the database it can hold the drawable name. |
| `RECIPES` | `RecipeModel` (name, duration, steps, videoLink) | Each recipe belongs to one category, so `category_id` is a foreign key to `CATEGORIES`. |
| `EXERCISE_VIDEOS` | `VideoModel` (title, url) | The exercise video list shown in `ExerciseActivity`. Standalone for now, since the app shows the same list to everyone. |
| `HEALTH_RECORDS` | `HealthTracker` inputs (date, calories intake, calories burnt, water intake) | One row per user per day. Net calories and the feedback text are calculated in code, so they are not stored. Today the app only shares this data out through an Intent (e.g. to Google Keep) instead of saving it. |

## Relationships

- One **user** can log many **health records** (one per day).
- One **category** contains many **recipes**.
- **Exercise videos** have no relationship yet — they are a shared list.

## Design notes

- `height` and `age` are typed as numbers here (`decimal` / `int`); the current code
  reads them as text from `EditText` fields and stores them as strings.
- `duration` is kept as text (e.g. `"20 mins"`) to match `RecipeModel`; it could later
  become an integer number of minutes.
- This is an *initial* structure meant to mirror the current code. Possible future
  additions: user-favourite recipes, per-user exercise plans, and a separate table for
  recipe ingredients.

## Security update (implementation)

The original diagram above is conceptual. The current physical storage uses Argon2id password verification, encrypted profile/notes preferences and SQLite v2 encrypted health measurement payloads. See [Security and product owner handover](SECURITY_AND_PRODUCT_OWNER.md) for the actual layout, migration and verification checklist.
