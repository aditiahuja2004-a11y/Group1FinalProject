package com.example.nutrilicious;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class NotesActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "MyNotes";
    private static final String NOTES_KEY = "notes_json";

    private EditText noteInput;
    private RecyclerView notesList;
    private TextView noNotesMessage;
    private NotesAdapter adapter;

    private final ArrayList<String> noteTexts = new ArrayList<>();
    private final ArrayList<String> noteDates = new ArrayList<>();
    private JSONArray notesArray = new JSONArray();
    private int editingIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AccountStore.requireSession(this)) return;
        setContentView(R.layout.activity_notes);

        noteInput = findViewById(R.id.note_input);
        notesList = findViewById(R.id.notes_list);
        noNotesMessage = findViewById(R.id.no_notes_message);
        Button saveButton = findViewById(R.id.save_note);
        Button newButton = findViewById(R.id.new_note);

        notesList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(noteTexts, noteDates, new NotesAdapter.OnNoteActionListener() {
            @Override
            public void onNoteClick(int position) {
                loadNoteIntoEditor(position);
            }

            @Override
            public void onNoteEdit(int position) {
                loadNoteIntoEditor(position);
            }

            @Override
            public void onNoteDelete(int position) {
                notesArray.remove(position);
                if (editingIndex == position) {
                    editingIndex = -1;
                    noteInput.setText("");
                }
                if (!saveNotes()) return;
                refreshList();
                Toast.makeText(NotesActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
            }
        });
        notesList.setAdapter(adapter);

        try { loadNotes(); }
        catch (RuntimeException e) { Toast.makeText(this, "Could not open secure notes", Toast.LENGTH_LONG).show(); finish(); return; }
        refreshList();

        saveButton.setOnClickListener(v -> {
            String text = noteInput.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(NotesActivity.this, "Write something first", Toast.LENGTH_SHORT).show();
                return;
            }
            String date = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    .format(new Date());
            try {
                JSONObject note = new JSONObject();
                note.put("text", text);
                note.put("date", date);
                if (editingIndex >= 0 && editingIndex < notesArray.length()) {
                    notesArray.put(editingIndex, note);
                } else {
                    // Newest note goes first
                    JSONArray updated = new JSONArray();
                    updated.put(note);
                    for (int i = 0; i < notesArray.length(); i++) {
                        updated.put(notesArray.get(i));
                    }
                    notesArray = updated;
                }
            } catch (JSONException e) {
                Toast.makeText(NotesActivity.this, "Could not save the note", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!saveNotes()) return;
            refreshList();
            editingIndex = -1;
            noteInput.setText("");
            Toast.makeText(NotesActivity.this, "Note saved", Toast.LENGTH_SHORT).show();
        });

        newButton.setOnClickListener(v -> {
            editingIndex = -1;
            noteInput.setText("");
            noteInput.requestFocus();
        });
    }

    private void loadNoteIntoEditor(int position) {
        // Load the chosen note into the editor so it can be read or changed;
        // pressing Save note then updates that note instead of adding a new one
        editingIndex = position;
        noteInput.setText(noteTexts.get(position));
        noteInput.setSelection(noteInput.getText().length());
        noteInput.requestFocus();
    }

    private void loadNotes() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String encrypted = prefs.getString("notes_encrypted", null);
        String json = encrypted == null ? prefs.getString(NOTES_KEY, "[]") : SecureData.decrypt(encrypted, "notes");
        try { notesArray = new JSONArray(json); }
        catch (JSONException e) { throw new IllegalStateException("Invalid saved notes", e); }
        if (encrypted == null && prefs.contains(NOTES_KEY)) {
            if (!saveNotes()) throw new IllegalStateException("Notes migration failed");
        }
    }

    private boolean saveNotes() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        try {
            if (!prefs.edit().putString("notes_encrypted", SecureData.encrypt(notesArray.toString(), "notes"))
                    .remove(NOTES_KEY).commit()) throw new IllegalStateException("Notes commit failed");
            return true;
        } catch (RuntimeException e) {
            Toast.makeText(this, "Could not save secure notes; reopen to retry", Toast.LENGTH_LONG).show();
            finish(); return false;
        }
    }

    private void refreshList() {
        noteTexts.clear();
        noteDates.clear();
        for (int i = 0; i < notesArray.length(); i++) {
            JSONObject note = notesArray.optJSONObject(i);
            if (note != null) {
                noteTexts.add(note.optString("text"));
                noteDates.add(note.optString("date"));
            }
        }
        adapter.notifyDataSetChanged();
        if (noteTexts.isEmpty()) {
            notesList.setVisibility(View.GONE);
            noNotesMessage.setVisibility(View.VISIBLE);
        } else {
            notesList.setVisibility(View.VISIBLE);
            noNotesMessage.setVisibility(View.GONE);
        }
    }
}
