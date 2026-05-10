package com.example.sudoku;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Pair;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SudokuGame {
    public MutableLiveData<Pair<Integer, Integer>> selectedCellLiveData = new MutableLiveData<>();
    public MutableLiveData<List<Cell>> cellsLiveData = new MutableLiveData<>();
    public MutableLiveData<Integer> hintsLeftLiveData = new MutableLiveData<>();
    public MutableLiveData<Boolean> wrongNumberLiveData = new MutableLiveData<>();
    public MutableLiveData<Integer> activeNumberLiveData = new MutableLiveData<>(0);
    public MutableLiveData<Boolean> numberLockLiveData = new MutableLiveData<>(false);
    public MutableLiveData<Boolean> noteModeLiveData = new MutableLiveData<>(false);
    public MutableLiveData<Boolean> puzzleSolvedLiveData = new MutableLiveData<>(false);

    private int selectedRow = -1;
    private int selectedCol = -1;
    private int hintsLeft = 3;

    private List<Cell> cells;
    private int[][] solutionGrid = new int[9][9];

    private static final String PREFS_NAME = "SudokuPrefs";
    private static final String KEY_GRID = "SudokuGrid";
    private static final String KEY_SOLUTION = "SudokuSolution";
    private static final String KEY_HINTS = "SudokuHints";
    private static final String KEY_SELECTED_ROW = "SelectedRow";
    private static final String KEY_SELECTED_COL = "SelectedCol";
    private static final String KEY_ACTIVE_NUMBER = "ActiveNumber";
    private static final String KEY_NUMBER_LOCK = "NumberLock";
    private static final String KEY_NOTE_MODE = "NoteMode";
    private static final String KEY_GAME_IN_PROGRESS = "GameInProgress";

    private int activeNumber = 0; // The number the user wants to lock
    private boolean isNumberLockEnabled = false;
    private boolean isNoteModeEnabled = false;
    private boolean isErrorCheckingEnabled = true;
    private boolean isPuzzleSolved = false;
    private boolean isInitialized = false;

    public SudokuGame() {
        cells = new ArrayList<>();
    }

    public boolean isGameStarted() {
        return isInitialized && cells != null && !cells.isEmpty();
    }

    public void setNumberLockEnabled(boolean enabled) {
        this.isNumberLockEnabled = enabled;
        this.numberLockLiveData.postValue(enabled);
        if (!enabled) {
            setActiveNumber(0);
        }
    }

    public void setNoteModeEnabled(boolean enabled) {
        this.isNoteModeEnabled = enabled;
        this.noteModeLiveData.postValue(enabled);
    }

    public void setErrorCheckingEnabled(boolean enabled) {
        this.isErrorCheckingEnabled = enabled;
    }

    public boolean isNoteModeEnabled() {
        return isNoteModeEnabled;
    }

    public Cell getCell(int row, int col) {
        if (row >= 0 && row < 9 && col >= 0 && col < 9) {
            return cells.get(row * 9 + col);
        }
        return null;
    }

    public void setActiveNumber(int number) {
        this.activeNumber = number;
        this.activeNumberLiveData.postValue(number);
    }

    public boolean isNumberLockEnabled() {
        return isNumberLockEnabled;
    }

    public int getActiveNumber() {
        return activeNumber;
    }

    public int[][] getSolutionGrid() {
        return solutionGrid;
    }

    public void handleInput(int number) {
        if (selectedRow == -1 || selectedCol == -1) return;
        Cell cell = cells.get(selectedRow * 9 + selectedCol);
        if (cell.isStartingCell()) return;

        if (isNoteModeEnabled) {
            if (number == 0) {
                cell.clearNotes();
            } else {
                cell.toggleNote(number);
            }
        } else {
            cell.setValue(number);
            if (isErrorCheckingEnabled && number != 0 && number != solutionGrid[selectedRow][selectedCol]) {
                wrongNumberLiveData.postValue(true);
            }
        }
        cellsLiveData.postValue(cells);
        updatePuzzleSolvedState();
    }

    public void delete() {
        if (selectedRow == -1 || selectedCol == -1) return;
        Cell cell = cells.get(selectedRow * 9 + selectedCol);
        if (cell.isStartingCell()) return;

        if (isNoteModeEnabled) {
            cell.clearNotes();
        } else {
            cell.setValue(0);
        }
        cellsLiveData.postValue(cells);
        updatePuzzleSolvedState();
    }

    public void handleCellTouched(int row, int col) {
        updateSelectedCell(row, col);
        if (shouldApplyActiveNumber(row, col)) {
            handleInput(activeNumber);
        }
    }

    private boolean shouldApplyActiveNumber(int row, int col) {
        if (!isNumberLockEnabled || activeNumber == 0) {
            return false;
        }

        Cell cell = cells.get(row * 9 + col);
        return !cell.isStartingCell() && cell.getValue() == 0;
    }

    public void updateSelectedCell(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        selectedCellLiveData.postValue(new Pair<>(row, col));
    }

    public void useHint() {
        if (hintsLeft <= 0 || selectedRow == -1 || selectedCol == -1) return;
        Cell cell = cells.get(selectedRow * 9 + selectedCol);
        if (cell.isStartingCell() || cell.getValue() != 0) return;

        cell.setValue(solutionGrid[selectedRow][selectedCol]);
        hintsLeft--;
        hintsLeftLiveData.postValue(hintsLeft);
        cellsLiveData.postValue(cells);
        updatePuzzleSolvedState();
    }

    public void acknowledgeWrongNumber() {
        wrongNumberLiveData.postValue(false);
    }

    public void acknowledgePuzzleSolved() {
        puzzleSolvedLiveData.postValue(false);
    }

    public boolean isBoardFull() {
        for (Cell cell : cells) {
            if (cell.getValue() == 0) return false;
        }
        return true;
    }

    public boolean checkBoard() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (cells.get(r * 9 + c).getValue() != solutionGrid[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }

    public void save(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        StringBuilder sbGrid = new StringBuilder();
        StringBuilder sbSolution = new StringBuilder();
        for (Cell cell : cells) {
            sbGrid.append(cell.getValue());
            sbGrid.append(cell.isStartingCell() ? "S" : "U");
            // Append notes: N followed by digits, e.g., N125
            sbGrid.append("N");
            for (int note : cell.getNotes()) {
                sbGrid.append(note);
            }
            sbGrid.append(",");
        }
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                sbSolution.append(solutionGrid[r][c]).append(",");
            }
        }
        prefs.edit()
                .putString(KEY_GRID, sbGrid.toString())
                .putString(KEY_SOLUTION, sbSolution.toString())
                .putInt(KEY_HINTS, hintsLeft)
                .putInt(KEY_SELECTED_ROW, selectedRow)
                .putInt(KEY_SELECTED_COL, selectedCol)
                .putInt(KEY_ACTIVE_NUMBER, activeNumber)
                .putBoolean(KEY_NUMBER_LOCK, isNumberLockEnabled)
                .putBoolean(KEY_NOTE_MODE, isNoteModeEnabled)
                .putBoolean(KEY_GAME_IN_PROGRESS, !isPuzzleSolved)
                .apply();
    }

    public void load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedGrid = prefs.getString(KEY_GRID, null);
        String savedSolution = prefs.getString(KEY_SOLUTION, null);
        if (savedGrid == null || savedSolution == null || !prefs.getBoolean(KEY_GAME_IN_PROGRESS, false)) {
            reset(40);
            return;
        }
        isInitialized = true;

        String[] cellStrings = savedGrid.split(",");
        if (cellStrings.length != 81) {
            reset(40);
            return;
        }

        hintsLeft = prefs.getInt(KEY_HINTS, 3);
        hintsLeftLiveData.postValue(hintsLeft);
        
        selectedRow = prefs.getInt(KEY_SELECTED_ROW, -1);
        selectedCol = prefs.getInt(KEY_SELECTED_COL, -1);
        selectedCellLiveData.postValue(new Pair<>(selectedRow, selectedCol));
        
        activeNumber = prefs.getInt(KEY_ACTIVE_NUMBER, 0);
        activeNumberLiveData.postValue(activeNumber);
        
        isNumberLockEnabled = prefs.getBoolean(KEY_NUMBER_LOCK, false);
        numberLockLiveData.postValue(isNumberLockEnabled);
        
        isNoteModeEnabled = prefs.getBoolean(KEY_NOTE_MODE, false);
        noteModeLiveData.postValue(isNoteModeEnabled);
        
        isPuzzleSolved = false;
        puzzleSolvedLiveData.postValue(false);

        cells.clear();
        for (int i = 0; i < 81; i++) {
            String data = cellStrings[i];
            int value = Character.getNumericValue(data.charAt(0));
            boolean isStarting = data.charAt(1) == 'S';
            Cell cell = new Cell(i / 9, i % 9, value, isStarting);
            
            // Parse notes
            int nPos = data.indexOf('N');
            if (nPos != -1) {
                for (int j = nPos + 1; j < data.length(); j++) {
                    cell.getNotes().add(Character.getNumericValue(data.charAt(j)));
                }
            }
            cells.add(cell);
        }

        String[] solutionData = savedSolution.split(",");
        if (solutionData.length >= 81) {
            for (int i = 0; i < 81; i++) {
                solutionGrid[i / 9][i % 9] = Integer.parseInt(solutionData[i]);
            }
        }

        cellsLiveData.postValue(cells);
        updatePuzzleSolvedState();
    }

    public void reset(int cellsToKeep) {
        isInitialized = true;
        cells.clear();
        int[][] grid = new int[9][9];
        fillBoard(grid);
        
        // Copy filled board as solution
        for(int r=0; r<9; r++) {
            System.arraycopy(grid[r], 0, solutionGrid[r], 0, 9);
        }

        removeDigits(grid, cellsToKeep);

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int val = grid[r][c];
                cells.add(new Cell(r, c, val, val != 0));
            }
        }

        hintsLeft = 3;
        hintsLeftLiveData.postValue(hintsLeft);
        cellsLiveData.postValue(cells);
        isPuzzleSolved = false;
        puzzleSolvedLiveData.postValue(false);
        selectedRow = -1;
        selectedCol = -1;
        selectedCellLiveData.postValue(new Pair<>(-1, -1));
        
        activeNumber = 0;
        activeNumberLiveData.postValue(0);
        isNumberLockEnabled = false;
        numberLockLiveData.postValue(false);
        isNoteModeEnabled = false;
        noteModeLiveData.postValue(false);
    }

    private void updatePuzzleSolvedState() {
        boolean solved = isBoardFull() && checkBoard();
        if (solved && !isPuzzleSolved) {
            isPuzzleSolved = true;
            puzzleSolvedLiveData.postValue(true);
            return;
        }

        if (!solved) {
            isPuzzleSolved = false;
        }
    }

    private boolean fillBoard(int[][] grid) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c] == 0) {
                    List<Integer> nums = new ArrayList<>();
                    for (int i = 1; i <= 9; i++) nums.add(i);
                    java.util.Collections.shuffle(nums);
                    for (int num : nums) {
                        if (isValid(grid, r, c, num)) {
                            grid[r][c] = num;
                            if (fillBoard(grid)) return true;
                            grid[r][c] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private void removeDigits(int[][] grid, int count) {
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < 81; i++) {
            positions.add(i);
        }

        Collections.shuffle(positions, new Random());

        int removed = 0;
        int targetRemovals = 81 - count;
        for (int position : positions) {
            if (removed >= targetRemovals) {
                break;
            }

            int row = position / 9;
            int col = position % 9;
            int currentValue = grid[row][col];
            if (currentValue == 0) {
                continue;
            }

            grid[row][col] = 0;
            if (countSolutions(copyGrid(grid), 2) == 1) {
                removed++;
            } else {
                grid[row][col] = currentValue;
            }
        }
    }

    public boolean hasUniqueSolution() {
        int[][] grid = new int[9][9];
        for (Cell cell : cells) {
            grid[cell.getRow()][cell.getCol()] = cell.getValue();
        }
        return countSolutions(grid, 2) == 1;
    }

    private int[][] copyGrid(int[][] grid) {
        int[][] copy = new int[9][9];
        for (int row = 0; row < 9; row++) {
            System.arraycopy(grid[row], 0, copy[row], 0, 9);
        }
        return copy;
    }

    private int countSolutions(int[][] grid, int limit) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (grid[row][col] != 0) {
                    continue;
                }

                int solutions = 0;
                for (int number = 1; number <= 9; number++) {
                    if (!isValid(grid, row, col, number)) {
                        continue;
                    }

                    grid[row][col] = number;
                    solutions += countSolutions(grid, limit - solutions);
                    grid[row][col] = 0;

                    if (solutions >= limit) {
                        return limit;
                    }
                }
                return solutions;
            }
        }

        return 1;
    }

    private boolean isValid(int[][] grid, int r, int c, int num) {
        for (int i = 0; i < 9; i++) {
            if (grid[r][i] == num || grid[i][c] == num) return false;
            if (grid[3 * (r / 3) + i / 3][3 * (c / 3) + i % 3] == num) return false;
        }
        return true;
    }

    public static boolean isGameSaved(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_GAME_IN_PROGRESS, false) && prefs.contains(KEY_GRID);
    }
}
