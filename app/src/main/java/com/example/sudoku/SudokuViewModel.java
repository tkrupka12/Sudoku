package com.example.sudoku;

import androidx.lifecycle.ViewModel;

public class SudokuViewModel extends ViewModel {
    private SudokuGame sudokuGame = new SudokuGame();

    public SudokuGame getSudokuGame() {
        return sudokuGame;
    }
}
