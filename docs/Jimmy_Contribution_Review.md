# Contribution review — SOFT-123, 148, 153, 57, 160

Baseline: GitHub archive commit `88867dfde5873b2618af9ab1b42604968cb57fe5`.

## Changes proposed
- SOFT-123: ingredient lists for all 40 existing recipes, derived from existing preparation instructions; no invented quantities.
- SOFT-148: manually entered nonnegative integer daily step count, stored per username/date. Database v1 to v2 adds a nullable column rather than deleting existing rows. Legacy steps are unknown, not zero.
- SOFT-153: explicit saved-date list, empty-state message, and existing calendar retained. Two saved records can also be compared (SOFT-154 regression).
- SOFT-57: home controls share available width, have accessible descriptions, health fields show record status and clear stale feedback, ingredients are separated from preparation. Profile saving no longer removes the stored username or replaces the edited password with a missing intent extra.

## SOFT-160 static review (not a passing security test)
- Manifest: HomePage, Profile, NotesActivity, HealthTracker, ContentActivity and ExerciseActivity are not exported. Launcher is exported as expected.
- HealthDatabaseHelper uses parameterized username/date queries and a unique username/date pair. New code rejects missing username rather than storing under a generic fallback. This is not proof of an authenticated session.
- Fragment_Login authenticates against the stored display name and plaintext password; Profile stores the password in MyPrefs. Single shared preference profile, no independent account store or role model, and no explicit logout/session check. Signup can overwrite the profile. NotesActivity stores notes in a single shared MyNotes key. Backup is enabled and exclusions are not configured. Guest/admin/content-manager authorization is not implemented in the reviewed snapshot. These need coordination with the authentication/security/notes owners, not a claim of completion.
- Profile edit fix preserves existing username; legacy users whose username was previously removed may still need a coordinated migration. Do not infer identity from display name for existing records.
- SOFT-152 belongs to a teammate; coordinate database edits, especially blood pressure and recommendation persistence, before merging. Recommendations in this snapshot are calculated, not stored separately.

## Manual acceptance and regression tests (all pending on Android device/emulator)
| ID | Action | Expected | Actual |
|---|---|---|---|
| T01 | Open each of 8 meal categories; inspect all 40 recipes | Ingredients, instructions and existing video links remain available | Pending |
| T02 | Enter valid calories/water and 5000 steps, Check then Save, reopen selected date | 5000 persists | Pending |
| T03 | Save same date again with 6500 steps | One record with 6500 | Pending |
| T04 | Try empty, negative, decimal, oversized or nonnumeric steps; try 0 | Invalid values rejected; zero accepted | Pending |
| T05 | Save a second date; open saved dates and select both | Only current username's dates; corresponding values loaded | Pending |
| T06 | Compare two saved dates; select unsaved date | Correct differences; unsaved date cannot be compared | Pending |
| T07 | Install updated app over v1 with an existing record (do not clear app data) | Old calories and water preserved; steps blank | Pending |
| T08 | Check small screen, large font, home navigation and labels | No clipped navigation; all controls usable | Pending |
| T09 | Edit profile and save; log in again using expected credential | Stored identity preserved; login behavior documented | Pending |
| T10 | Test fresh install, unauthenticated access, second account and guest/admin access if implemented | No access to private records or notes by unauthorized users | Pending / known limitations |
| T11 | Test existing calorie/water tracking and recipe navigation | Existing functions still work | Pending |

Record actual results and screenshots before closing Jira issues. Do not use real health data or passwords in screenshots.
