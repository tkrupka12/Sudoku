package com.example.sudoku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

public class SudokuBoardView extends View {

    private int sqrtSize = 3;
    private int size = 9;

    private float cellSizePixels = 0F;

    private int selectedRow = -1;
    private int selectedCol = -1;

    private OnTouchListener listener = null;

    private List<Cell> cells = null;

    private final Paint thickLinePaint = new Paint();
    private final Paint thinLinePaint = new Paint();
    private final Paint selectedCellPaint = new Paint();
    private final Paint conflictingCellPaint = new Paint();
    private final Paint textPaint = new Paint();
    private final Paint startingCellTextPaint = new Paint();
    private final Paint startingCellBackgroundPaint = new Paint();

    public SudokuBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        thickLinePaint.setStyle(Paint.Style.STROKE);
        thickLinePaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        thickLinePaint.setStrokeWidth(6F);

        thinLinePaint.setStyle(Paint.Style.STROKE);
        thinLinePaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        thinLinePaint.setStrokeWidth(2F);

        selectedCellPaint.setStyle(Paint.Style.FILL);
        selectedCellPaint.setColor(ContextCompat.getColor(context, R.color.cell_selected));

        conflictingCellPaint.setStyle(Paint.Style.FILL);
        conflictingCellPaint.setColor(ContextCompat.getColor(context, R.color.cell_conflicting));

        textPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        textPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        textPaint.setTextSize(64F);
        textPaint.setAntiAlias(true);

        startingCellTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        startingCellTextPaint.setColor(ContextCompat.getColor(context, R.color.text_starting));
        startingCellTextPaint.setTextSize(64F);
        startingCellTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        startingCellTextPaint.setAntiAlias(true);

        startingCellBackgroundPaint.setStyle(Paint.Style.FILL);
        startingCellBackgroundPaint.setColor(ContextCompat.getColor(context, R.color.cell_starting_bg));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int sizePixels = Math.min(widthMeasureSpec, heightMeasureSpec);
        setMeasuredDimension(sizePixels, sizePixels);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        cellSizePixels = (float) getWidth() / size;
        canvas.drawColor(ContextCompat.getColor(getContext(), R.color.board_background));
        fillCells(canvas);
        drawLines(canvas);
        drawText(canvas);
    }

    private void fillCells(Canvas canvas) {
        if (cells == null) return;

        for (Cell cell : cells) {
            int r = cell.getRow();
            int c = cell.getCol();
            if (cell.isStartingCell()) {
                fillCell(canvas, r, c, startingCellBackgroundPaint);
            } else if (r == selectedRow && c == selectedCol) {
                fillCell(canvas, r, c, selectedCellPaint);
            } else if (r == selectedRow || c == selectedCol) {
                fillCell(canvas, r, c, conflictingCellPaint);
            } else if (selectedRow != -1 && r / sqrtSize == selectedRow / sqrtSize && c / sqrtSize == selectedCol / sqrtSize) {
                fillCell(canvas, r, c, conflictingCellPaint);
            }
        }
    }

    private void fillCell(Canvas canvas, int r, int c, Paint paint) {
        canvas.drawRect(c * cellSizePixels, r * cellSizePixels, (c + 1) * cellSizePixels, (r + 1) * cellSizePixels, paint);
    }

    private void drawLines(Canvas canvas) {
        for (int i = 1; i < size; i++) {
            Paint paintToUse = (i % sqrtSize == 0) ? thickLinePaint : thinLinePaint;
            canvas.drawLine(
                    i * cellSizePixels,
                    0F,
                    i * cellSizePixels,
                    (float) getHeight(),
                    paintToUse
            );

            canvas.drawLine(
                    0F,
                    i * cellSizePixels,
                    (float) getWidth(),
                    i * cellSizePixels,
                    paintToUse
            );
        }
        // Border
        canvas.drawRect(0F, 0F, (float) getWidth(), (float) getHeight(), thickLinePaint);
    }

    private void drawText(Canvas canvas) {
        if (cells == null) return;

        for (Cell cell : cells) {
            int r = cell.getRow();
            int c = cell.getCol();
            int value = cell.getValue();
            if (value != 0) {
                String valString = String.valueOf(value);

                Paint paintToUse = cell.isStartingCell() ? startingCellTextPaint : textPaint;
                Rect textBounds = new Rect();
                paintToUse.getTextBounds(valString, 0, valString.length(), textBounds);
                float textWidth = paintToUse.measureText(valString);
                float textHeight = textBounds.height();

                canvas.drawText(valString, (c * cellSizePixels) + cellSizePixels / 2 - textWidth / 2,
                        (r * cellSizePixels) + cellSizePixels / 2 + textHeight / 2, paintToUse);
            }
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            handleTouchEvent(event.getX(), event.getY());
            performClick();
            return true;
        }
        return false;
    }

    private void handleTouchEvent(float x, float y) {
        int possibleSelectedRow = (int) (y / cellSizePixels);
        int possibleSelectedCol = (int) (x / cellSizePixels);
        if (possibleSelectedRow >= 0 && possibleSelectedRow < size && possibleSelectedCol >= 0 && possibleSelectedCol < size) {
            if (listener != null) {
                listener.onCellTouched(possibleSelectedRow, possibleSelectedCol);
            }
        }
    }

    public void updateSelectedCellUI(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        invalidate();
    }

    public void updateCells(List<Cell> cells) {
        this.cells = cells;
        invalidate();
    }

    public void registerListener(OnTouchListener listener) {
        this.listener = listener;
    }

    public interface OnTouchListener {
        void onCellTouched(int row, int col);
    }
}
