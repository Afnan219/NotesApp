package com.example.notesapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AddNoteActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etContent;
    private NotesManager notesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        setTitle(getString(R.string.title_add));

        notesManager = new NotesManager(this);
        etName = findViewById(R.id.etName);
        etContent = findViewById(R.id.etContent);
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String content = etContent.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(AddNoteActivity.this, getString(R.string.err_empty_name), Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(content)) {
                Toast.makeText(AddNoteActivity.this, getString(R.string.err_empty_content), Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = notesManager.saveNote(name, content);
            if (ok) {
                Toast.makeText(AddNoteActivity.this, getString(R.string.toast_saved), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(AddNoteActivity.this, "Failed to save note", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
