package com.example.sudoku;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Pair;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SudokuGame {
    public MutableLiveData<Pair<Integer, Integer>> selectedCellLiveData = new MutableLiveData<>();
    public MutableLiveData<List<Cell>> cellsLiveData = new MutableLiveData<>();

    private int selectedRow = -1;
    private int selectedCol = -1;

    private List<Cell> cells;

    private static final String PREFS_NAME = "SudokuPrefs";
    private static final String KEY_GRID = "SudokuGrid";
    private int activeNumber = 0; // The number the user wants to lock
    private boolean isNumberLockEnabled = false;

    public SudokuGame() {
        reset();
    }

    public void setNumberLockEnabled(boolean enabled) {
        this.isNumberLockEnabled = enabled;
    }
    public Cell getCell(int row, int col) {
        if (row >= 0 && row < 9 && col >= 0 && col < 9) {
            return cells.get(row * 9 + col);
        }
        return null;
    }

    public void setActiveNumber(int number) {
        this.activeNumber = number;
    }

    public boolean isNumberLockEnabled() {
        return isNumberLockEnabled;
    }

    public int getActiveNumber() {
        return activeNumber;
    }
    public void handleInput(int number) {
        if (selectedRow == -1 || selectedCol == -1) return;
        Cell cell = cells.get(selectedRow * 9 + selectedCol);
        if (cell.isStartingCell()) return;

        cell.setValue(number);
        cellsLiveData.postValue(cells);
    }

    public void delete() {
        if (selectedRow == -1 || selectedCol == -1) return;
        Cell cell = cells.get(selectedRow * 9 + selectedCol);
        if (cell.isStartingCell()) return;

        cell.setValue(0);
        cellsLiveData.postValue(cells);
    }

    public void updateSelectedCell(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        selectedCellLiveData.postValue(new Pair<>(row, col));
    }

    public void save(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        StringBuilder sb = new StringBuilder();
        for (Cell cell : cells) {
            sb.append(cell.getValue());
            sb.append(cell.isStartingCell() ? "S" : "U");
            sb.append(",");
        }
        prefs.edit().putString(KEY_GRID, sb.toString()).apply();
    }

    public void load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedGrid = prefs.getString(KEY_GRID, null);
        if (savedGrid == null) return;

        String[] cellData = savedGrid.split(",");
        if (cellData.length != 81) return;

        cells.clear();
        for (int i = 0; i < 81; i++) {
            String data = cellData[i];
            int value = Character.getNumericValue(data.charAt(0));
            boolean isStarting = data.charAt(1) == 'S';
            cells.add(new Cell(i / 9, i % 9, value, isStarting));
        }
        cellsLiveData.postValue(cells);
    }

// Inside SudokuGame.java

    public void reset() {
        cells = new ArrayList<>();
        // Initialize an empty 9x9 grid of zeros
        int[][] grid = new int[9][9];

        // 1. Generate a full, valid solved board
        fillBoard(grid);

        // 2. Remove numbers to create the puzzle (difficulty: ~40 cells remaining)
        removeDigits(grid, 40);

        // 3. Convert the grid to your Cell objects
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int val = grid[r][c];
                cells.add(new Cell(r, c, val, val != 0));
            }
        }

        cellsLiveData.postValue(cells);
        selectedRow = -1;
        selectedCol = -1;
        selectedCellLiveData.postValue(new Pair<>(-1, -1));
    }

    private boolean fillBoard(int[][] grid) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c] == 0) {
                    List<Integer> nums = new java.util.ArrayList<>(java.util.Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));
                    java.util.Collections.shuffle(nums); // RANDOMIZATION
                    for (int num : nums) {
                        if (isValid(grid, r, c, num)) {
                            grid[r][c] = num;
                            if (fillBoard(grid)) return true;
                            grid[r][c] = 0; // Backtrack
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private void removeDigits(int[][] grid, int count) {
        int removed = 0;
        Random rand = new Random();
        while (removed < (81 - count)) {
            int r = rand.nextInt(9);
            int c = rand.nextInt(9);
            if (grid[r][c] != 0) {
                grid[r][c] = 0;
                removed++;
            }
        }
    }

    private boolean isValid(int[][] grid, int r, int c, int num) {
        for (int i = 0; i < 9; i++) {
            if (grid[r][i] == num || grid[i][c] == num) return false;
            if (grid[3 * (r / 3) + i / 3][3 * (c / 3) + i % 3] == num) return false;
        }
        return true;
    }
}
