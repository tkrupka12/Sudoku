package com.example.sudoku;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.preference.PreferenceManager;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Ensure the activity is laid out edge-to-edge so we can handle insets
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.settings_activity);

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        Toolbar toolbar = findViewById(R.id.settings_toolbar);
        setSupportActionBar(toolbar);

        // Enable the back button in the Toolbar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        // Explicitly handle the back button click to ensure it WORKS
        toolbar.setNavigationOnClickListener(v -> finish());

        // Adjust padding of the AppBarLayout to avoid being covered by the status bar/notch
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings_appbar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        setupSwitches();
    }

    private void setupSwitches() {
        SwitchMaterial switchHighlight = findViewById(R.id.switch_highlight);
        SwitchMaterial switchErrorChecking = findViewById(R.id.switch_error_checking);

        // Load current values
        switchHighlight.setChecked(sharedPreferences.getBoolean("highlight_numbers", true));
        switchErrorChecking.setChecked(sharedPreferences.getBoolean("error_checking", true));

        // Save values on change
        switchHighlight.setOnCheckedChangeListener((buttonView, isChecked) -> 
            sharedPreferences.edit().putBoolean("highlight_numbers", isChecked).apply()
        );

        switchErrorChecking.setOnCheckedChangeListener((buttonView, isChecked) -> 
            sharedPreferences.edit().putBoolean("error_checking", isChecked).apply()
        );
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
