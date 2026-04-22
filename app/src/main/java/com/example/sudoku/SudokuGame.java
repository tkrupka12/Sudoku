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

    private final String[] puzzles = {
            "530070000600195000098000060800060003400803001700020006060000280000419005000080079",
            "000000000000003085001020000000507000004000100090000000500009007000040000000002000",
            "003020600900305001001806400008102900700000008006708200002609500800203009005010300"
    };

    public SudokuGame() {
        reset();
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

    public void reset() {
        cells = new ArrayList<>();
        String puzzle = puzzles[new Random().nextInt(puzzles.length)];

        for (int i = 0; i < puzzle.length(); i++) {
            char c = puzzle.charAt(i);
            int val = Character.getNumericValue(c);
            cells.add(new Cell(i / 9, i % 9, val, val != 0));
        }

        cellsLiveData.postValue(cells);
        selectedRow = -1;
        selectedCol = -1;
        selectedCellLiveData.postValue(new Pair<>(-1, -1));
    }
}
