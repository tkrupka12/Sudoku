package com.example.sudoku;

import java.util.HashSet;
import java.util.Set;

public class Cell {
    private int row;
    private int col;
    private int value;
    private boolean isStartingCell;
    private Set<Integer> notes = new HashSet<>();

    public Cell(int row, int col, int value, boolean isStartingCell) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.isStartingCell = isStartingCell;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
    public boolean isStartingCell() { return isStartingCell; }
    public void setStartingCell(boolean startingCell) { isStartingCell = startingCell; }

    public Set<Integer> getNotes() { return notes; }
    public void toggleNote(int number) {
        if (notes.contains(number)) {
            notes.remove(number);
        } else {
            notes.add(number);
        }
    }
    public void clearNotes() { notes.clear(); }
}
