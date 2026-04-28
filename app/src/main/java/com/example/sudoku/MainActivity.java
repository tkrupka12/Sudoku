package com.example.sudoku;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sudoku.databinding.ActivityMainBinding;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity implements SudokuBoardView.OnTouchListener {

    private ActivityMainBinding binding;
    private SudokuViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        viewModel = new ViewModelProvider(this).get(SudokuViewModel.class);
        binding.sudokuBoardView.registerListener(this);

        // --- EXISTING OBSERVERS ---
        viewModel.getSudokuGame().selectedCellLiveData.observe(this, cell -> {
            if (cell != null) {
                binding.sudokuBoardView.updateSelectedCellUI(cell.first, cell.second);
            }
        });

        viewModel.getSudokuGame().cellsLiveData.observe(this, cells -> {
            if (cells != null) {
                binding.sudokuBoardView.updateCells(cells);
            }
        });

        // --- NEW: NUMBER LOCK CHECKBOX LOGIC ---
        // Make sure you have a CheckBox in your activity_main.xml with id 'lockCheckBox'
        binding.lockCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            viewModel.getSudokuGame().setNumberLockEnabled(isChecked);
        });

        // --- UPDATED: BUTTON LISTENERS ---
        List<Button> buttons = Arrays.asList(
                binding.oneButton, binding.twoButton, binding.threeButton,
                binding.fourButton, binding.fiveButton, binding.sixButton,
                binding.sevenButton, binding.eightButton, binding.nineButton
        );

        for (int i = 0; i < buttons.size(); i++) {
            int finalI = i;
            buttons.get(i).setOnClickListener(v -> {
                int number = finalI + 1;
                // 1. Update the active number in the game
                viewModel.getSudokuGame().setActiveNumber(number);

                // 2. Only auto-fill if the user is NOT in lock mode
                // (If they are in lock mode, the cell-touch handles it)
                if (!viewModel.getSudokuGame().isNumberLockEnabled()) {
                    viewModel.getSudokuGame().handleInput(number);
                }
            });
        }

        // --- OTHER BUTTONS ---
        binding.deleteButton.setOnClickListener(v -> viewModel.getSudokuGame().delete());
        binding.saveButton.setOnClickListener(v -> viewModel.getSudokuGame().save(this));
        binding.resetButton.setOnClickListener(v -> viewModel.getSudokuGame().reset());

        viewModel.getSudokuGame().load(this);
    }

    @Override
    public void onCellTouched(int row, int col) {
        // 1. Always update the selection
        viewModel.getSudokuGame().updateSelectedCell(row, col);

        // 2. If locked, apply the number immediately
        SudokuGame game = viewModel.getSudokuGame();
        if (game.isNumberLockEnabled() && game.getActiveNumber() != 0) {
            game.handleInput(game.getActiveNumber());
        }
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
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
