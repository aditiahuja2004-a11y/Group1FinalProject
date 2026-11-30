package com.example.nutrilicious;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    public interface OnNoteActionListener {
        void onNoteClick(int position);

        void onNoteEdit(int position);

        void onNoteDelete(int position);
    }

    private final ArrayList<String> noteTexts;
    private final ArrayList<String> noteDates;
    private final OnNoteActionListener listener;

    public NotesAdapter(ArrayList<String> noteTexts, ArrayList<String> noteDates,
                        OnNoteActionListener listener) {
        this.noteTexts = noteTexts;
        this.noteDates = noteDates;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.noteText.setText(noteTexts.get(position));
        holder.noteDate.setText(noteDates.get(position));
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onNoteClick(pos);
            }
        });
        holder.editButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onNoteEdit(pos);
            }
        });
        holder.deleteButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onNoteDelete(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return noteTexts.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView noteText;
        TextView noteDate;
        Button editButton;
        Button deleteButton;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            noteText = itemView.findViewById(R.id.note_text);
            noteDate = itemView.findViewById(R.id.note_date);
            editButton = itemView.findViewById(R.id.edit_note);
            deleteButton = itemView.findViewById(R.id.delete_note);
        }
    }
}
