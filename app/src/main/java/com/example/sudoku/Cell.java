package com.example.sudoku;

public class Cell {
    private int row;
    private int col;
    private int value;
    private boolean isStartingCell;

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
}
