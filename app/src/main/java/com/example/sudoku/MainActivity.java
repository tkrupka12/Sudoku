package com.example.sudoku;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.example.sudoku.databinding.ActivityMainBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SudokuBoardView.OnTouchListener {

    private ActivityMainBinding binding;
    private SudokuViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, binding.drawerLayout, binding.toolbar,
                R.string.drawer_open, R.string.drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        binding.navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_settings) {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_about) {
                showAboutDialog();
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        viewModel = new ViewModelProvider(this).get(SudokuViewModel.class);

        binding.sudokuBoardView.registerListener(this);

        viewModel.getSudokuGame().selectedCellLiveData.observe(this, cell -> {
            if (cell != null) {
                binding.sudokuBoardView.updateSelectedCellUI(cell.first, cell.second);
            }
        });

        viewModel.getSudokuGame().cellsLiveData.observe(this, cells -> {
            if (cells != null) {
                binding.sudokuBoardView.updateCells(cells);
                // Sync solution grid for error highlighting
                binding.sudokuBoardView.setSolutionGrid(viewModel.getSudokuGame().getSolutionGrid());
            }
        });

        viewModel.getSudokuGame().hintsLeftLiveData.observe(this, hintsLeft -> 
            binding.hintButton.setText(String.format(Locale.getDefault(), "Hint (%d)", hintsLeft))
        );

        viewModel.getSudokuGame().wrongNumberLiveData.observe(this, isWrong -> {
            if (Boolean.TRUE.equals(isWrong)) {
                Snackbar.make(binding.getRoot(), "Wrong Number!", Snackbar.LENGTH_SHORT).show();
            }
        });

        viewModel.getSudokuGame().puzzleSolvedLiveData.observe(this, isSolved -> {
            if (Boolean.TRUE.equals(isSolved)) {
                showPuzzleSolvedDialog();
                viewModel.getSudokuGame().acknowledgePuzzleSolved();
            }
        });

        List<Button> buttons = Arrays.asList(
                binding.oneButton, binding.twoButton, binding.threeButton,
                binding.fourButton, binding.fiveButton, binding.sixButton,
                binding.sevenButton, binding.eightButton, binding.nineButton
        );

        viewModel.getSudokuGame().activeNumberLiveData.observe(this, activeNumber -> {
            updateNumberButtonsHighlight(buttons, activeNumber, viewModel.getSudokuGame().isNumberLockEnabled());
        });

        viewModel.getSudokuGame().numberLockLiveData.observe(this, isLocked -> {
            updateNumberButtonsHighlight(buttons, viewModel.getSudokuGame().getActiveNumber(), isLocked);
        });

        for (int i = 0; i < buttons.size(); i++) {
            int finalI = i;
            buttons.get(i).setOnClickListener(v -> {
                int number = finalI + 1;
                if (viewModel.getSudokuGame().isNumberLockEnabled()) {
                    viewModel.getSudokuGame().setActiveNumber(number);
                    return;
                }
                viewModel.getSudokuGame().handleInput(number);
            });
        }

        binding.deleteButton.setOnClickListener(v -> viewModel.getSudokuGame().delete());

        binding.saveButton.setOnClickListener(v -> {
            viewModel.getSudokuGame().save(this);
            Snackbar.make(binding.getRoot(), "Game Saved", Snackbar.LENGTH_SHORT).show();
        });

        binding.hintButton.setOnClickListener(v -> viewModel.getSudokuGame().useHint());

        binding.notesToggleButton.setOnClickListener(v -> {
            boolean isChecked = ((MaterialButton) v).isChecked();
            viewModel.getSudokuGame().setNoteModeEnabled(isChecked);
            binding.notesToggleButton.setText(isChecked ? "Notes: ON" : "Notes: OFF");
        });

        binding.lockCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> 
            viewModel.getSudokuGame().setNumberLockEnabled(isChecked)
        );

        binding.mainMenuButton.setOnClickListener(v -> finish());

        binding.fabNewGame.setOnClickListener(v -> {
            viewModel.getSudokuGame().reset(40);
            Snackbar.make(binding.getRoot(), "New Game Started", Snackbar.LENGTH_SHORT).show();
        });

        // Handle Intent actions (New Game vs Continue)
        String action = getIntent().getStringExtra("ACTION");
        if ("NEW".equals(action)) {
            viewModel.getSudokuGame().reset(40);
        } else {
            // Load saved game if exists, otherwise starts a new one internally
            viewModel.getSudokuGame().load(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSettings();
    }

    private void updateSettings() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        boolean highlightNumbers = prefs.getBoolean("highlight_numbers", true);
        boolean errorChecking = prefs.getBoolean("error_checking", true);
        
        binding.sudokuBoardView.setHighlightNumbers(highlightNumbers);
        binding.sudokuBoardView.setInstantErrorChecking(errorChecking);
    }

    @Override
    public void onCellTouched(int row, int col) {
        viewModel.getSudokuGame().handleCellTouched(row, col);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.how_to_play_title)
                .setMessage(R.string.how_to_play_message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPuzzleSolvedDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.puzzle_solved_title)
                .setMessage(R.string.puzzle_solved_message)
                .setCancelable(false)
                .setPositiveButton(R.string.new_game, (dialog, which) -> {
                    viewModel.getSudokuGame().reset(40);
                    Snackbar.make(binding.getRoot(), R.string.new_game_started, Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.main_menu, (dialog, which) -> finish())
                .show();
    }

    private void updateNumberButtonsHighlight(List<Button> buttons, int activeNumber, boolean isLocked) {
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            int number = i + 1;
            if (isLocked && number == activeNumber) {
                button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.md_theme_primary)));
                button.setTextColor(ContextCompat.getColor(this, R.color.md_theme_onPrimary));
            } else {
                button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.md_theme_secondaryContainer)));
                button.setTextColor(ContextCompat.getColor(this, R.color.md_theme_onSecondaryContainer));
            }
        }
    }
}
