package com.example.notesapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class NotesManager {

    public static final int MODE_SHARED_PREFS = 0;
    public static final int MODE_INTERNAL_FILES = 1;

    private static final String PREFS_NAME = "notes_prefs";
    private static final String PREFS_KEY_NOTES_JSON = "notes_json";
    private static final String PREFS_KEY_SELECTED_MODE = "selected_mode";

    private final Context context;
    private int mode;

    public NotesManager(Context ctx) {
        this.context = ctx.getApplicationContext();
        this.mode = loadSelectedMode();
    }

    public void setMode(int mode) {
        this.mode = mode;
        saveSelectedMode(mode);
    }

    public int getMode() {
        return mode;
    }

    private SharedPreferences prefs() {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private int loadSelectedMode() {
        return prefs().getInt(PREFS_KEY_SELECTED_MODE, MODE_SHARED_PREFS);
    }

    private void saveSelectedMode(int m) {
        prefs().edit().putInt(PREFS_KEY_SELECTED_MODE, m).apply();
    }

    public List<String> listNoteNames() {
        if (mode == MODE_SHARED_PREFS) {
            return listFromSharedPrefs();
        } else {
            return listFromFiles();
        }
    }

    private List<String> listFromSharedPrefs() {
        String json = prefs().getString(PREFS_KEY_NOTES_JSON, "{}");
        List<String> result = new ArrayList<>();
        try {
            JSONObject obj = new JSONObject(json);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                result.add(keys.next());
            }
        } catch (JSONException e) {
            // ignore and return empty
        }
        return result;
    }

    private List<String> listFromFiles() {
        String[] files = context.fileList();
        return new ArrayList<>(Arrays.asList(files));
    }

    public String readNote(String name) {
        if (mode == MODE_SHARED_PREFS) {
            return readFromSharedPrefs(name);
        } else {
            return readFromFile(name);
        }
    }

    private String readFromSharedPrefs(String name) {
        String json = prefs().getString(PREFS_KEY_NOTES_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(json);
            if (obj.has(name)) {
                return obj.optString(name, "");
            }
        } catch (JSONException e) {
            // ignore
        }
        return "";
    }

    private String readFromFile(String filename) {
        try (FileInputStream fis = context.openFileInput(filename);
             InputStreamReader isr = new InputStreamReader(fis);
             BufferedReader br = new BufferedReader(isr)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            if (sb.length() > 0) sb.setLength(sb.length()-1);
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean saveNote(String name, String content) {
        if (TextUtils.isEmpty(name)) return false;
        if (mode == MODE_SHARED_PREFS) {
            return saveToSharedPrefs(name, content);
        } else {
            return saveToFile(name, content);
        }
    }

    private boolean saveToSharedPrefs(String name, String content) {
        try {
            String json = prefs().getString(PREFS_KEY_NOTES_JSON, "{}");
            JSONObject obj = new JSONObject(json);
            obj.put(name, content);
            prefs().edit().putString(PREFS_KEY_NOTES_JSON, obj.toString()).apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    private boolean saveToFile(String name, String content) {
        String safe = sanitizeFilename(name);
        try (FileOutputStream fos = context.openFileOutput(safe, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteNote(String name) {
        if (mode == MODE_SHARED_PREFS) {
            return deleteFromSharedPrefs(name);
        } else {
            return deleteFile(name);
        }
    }

    private boolean deleteFromSharedPrefs(String name) {
        try {
            String json = prefs().getString(PREFS_KEY_NOTES_JSON, "{}");
            JSONObject obj = new JSONObject(json);
            if (obj.has(name)) {
                obj.remove(name);
                prefs().edit().putString(PREFS_KEY_NOTES_JSON, obj.toString()).apply();
                return true;
            }
        } catch (JSONException e) {
            // ignore
        }
        return false;
    }

    private boolean deleteFile(String name) {
        String safe = sanitizeFilename(name);
        return context.deleteFile(safe);
    }

    public static String sanitizeFilename(String name) {
        if (name == null) return "note";
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
