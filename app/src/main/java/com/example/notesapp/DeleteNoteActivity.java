package com.example.notesapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class DeleteNoteActivity extends AppCompatActivity {

    private NotesManager notesManager;
    private ArrayAdapter<String> adapter;
    private String selectedName = null;
    private List<String> notes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_note);

        setTitle(getString(R.string.title_delete));

        notesManager = new NotesManager(this);
        ListView listView = findViewById(R.id.listViewDelete);
        Button btnDelete = findViewById(R.id.btnDelete);

        notes = new ArrayList<>(notesManager.listNoteNames());
        notes.sort(String::compareToIgnoreCase);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, notes);
        listView.setAdapter(adapter);
        listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        listView.setOnItemClickListener((parent, view, position, id) -> selectedName = adapter.getItem(position));

        btnDelete.setOnClickListener(v -> {

            if (selectedName == null) {
                Toast.makeText(DeleteNoteActivity.this, getString(R.string.toast_no_selection), Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = notesManager.deleteNote(selectedName);
            if (ok) {
                Toast.makeText(DeleteNoteActivity.this, getString(R.string.toast_deleted), Toast.LENGTH_SHORT).show();
                notes.remove(selectedName);
                selectedName = null;
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(DeleteNoteActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
