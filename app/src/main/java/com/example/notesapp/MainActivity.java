package com.example.notesapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private NotesManager notesManager;
    private ListView listView;
    private ArrayAdapter<String> adapter;
    private TextView tvEmpty;
    private TextView tvStorageMode;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchStorage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setTitle(getString(R.string.title_main));

        notesManager = new NotesManager(this);

        listView = findViewById(R.id.listViewNotes);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvStorageMode = findViewById(R.id.tvStorageMode);
        switchStorage = findViewById(R.id.switchStorage);

        switchStorage.setChecked(notesManager.getMode() == NotesManager.MODE_INTERNAL_FILES);
        updateStorageLabel();

        switchStorage.setOnCheckedChangeListener((buttonView, isChecked) -> {
            notesManager.setMode(isChecked ? NotesManager.MODE_INTERNAL_FILES : NotesManager.MODE_SHARED_PREFS);
            updateStorageLabel();
            loadNotes();
            Toast.makeText(MainActivity.this, getString(R.string.storage_switched), Toast.LENGTH_SHORT).show();
        });

        listView.setOnItemClickListener((parent, v, position, id) -> {
            String name = adapter.getItem(position);
            String content = notesManager.readNote(name);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(name)
                    .setMessage(content.isEmpty() ? "(empty)" : content)
                    .setPositiveButton("OK", null)
                    .show();
        });

        loadNotes();
    }

    private void updateStorageLabel() {
        if (notesManager.getMode() == NotesManager.MODE_SHARED_PREFS) {
            tvStorageMode.setText(getString(R.string.storage_sharedprefs));
        } else {
            tvStorageMode.setText(getString(R.string.storage_files));
        }
    }

    private void loadNotes() {
        List<String> notes = notesManager.listNoteNames();
        notes.sort(String::compareToIgnoreCase);
        if (notes.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
            adapter = null;
            listView.setAdapter(null);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, notes);
            listView.setAdapter(adapter);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, getString(R.string.menu_add_note)).setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 1, getString(R.string.menu_delete_note)).setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 1) {
            startActivity(new Intent(this, AddNoteActivity.class));
            return true;
        } else if (item.getItemId() == 2) {
            startActivity(new Intent(this, DeleteNoteActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        notesManager = new NotesManager(this);
        switchStorage.setChecked(notesManager.getMode() == NotesManager.MODE_INTERNAL_FILES);
        updateStorageLabel();
        loadNotes();
    }
}
