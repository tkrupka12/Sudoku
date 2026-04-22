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

        List<Button> buttons = Arrays.asList(
                binding.oneButton, binding.twoButton, binding.threeButton,
                binding.fourButton, binding.fiveButton, binding.sixButton,
                binding.sevenButton, binding.eightButton, binding.nineButton
        );

        for (int i = 0; i < buttons.size(); i++) {
            int finalI = i;
            buttons.get(i).setOnClickListener(v -> viewModel.getSudokuGame().handleInput(finalI + 1));
        }

        binding.deleteButton.setOnClickListener(v -> viewModel.getSudokuGame().delete());

        binding.saveButton.setOnClickListener(v -> viewModel.getSudokuGame().save(this));

        binding.resetButton.setOnClickListener(v -> viewModel.getSudokuGame().reset());

        // Load saved game if exists
        viewModel.getSudokuGame().load(this);
    }

    @Override
    public void onCellTouched(int row, int col) {
        viewModel.getSudokuGame().updateSelectedCell(row, col);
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
