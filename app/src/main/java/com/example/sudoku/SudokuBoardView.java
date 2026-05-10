package com.example.sudoku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import java.util.List;

public class SudokuBoardView extends View {

    private int sqrtSize = 3;
    private int size = 9;

    private float cellSizePixels = 0F;

    private int selectedRow = -1;
    private int selectedCol = -1;

    private OnTouchListener listener = null;

    private List<Cell> cells = null;
    private int[][] solutionGrid = null;
    private boolean highlightNumbers = true;
    private boolean instantErrorChecking = true;

    private final Paint thickLinePaint = new Paint();
    private final Paint thinLinePaint = new Paint();
    private final Paint selectedCellPaint = new Paint();
    private final Paint conflictingCellPaint = new Paint();
    private final Paint highlightedNumberPaint = new Paint();
    private final Paint textPaint = new Paint();
    private final Paint startingCellTextPaint = new Paint();
    private final Paint errorTextPaint = new Paint();
    private final Paint startingCellBackgroundPaint = new Paint();
    private final Paint errorCellPaint = new Paint();

    private final Paint noteTextPaint = new Paint();

    public SudokuBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        thickLinePaint.setStyle(Paint.Style.STROKE);
        thickLinePaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        thickLinePaint.setStrokeWidth(6F);

        thinLinePaint.setStyle(Paint.Style.STROKE);
        thinLinePaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        thinLinePaint.setStrokeWidth(2F);

        selectedCellPaint.setStyle(Paint.Style.FILL);
        selectedCellPaint.setColor(ColorUtils.setAlphaComponent(
            ContextCompat.getColor(context, R.color.md_theme_primary), 120));

        conflictingCellPaint.setStyle(Paint.Style.FILL);
        conflictingCellPaint.setColor(ContextCompat.getColor(context, R.color.cell_conflicting));

        highlightedNumberPaint.setStyle(Paint.Style.FILL);
        highlightedNumberPaint.setColor(ColorUtils.setAlphaComponent(
            ContextCompat.getColor(context, R.color.md_theme_tertiary), 110));

        textPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        textPaint.setColor(ContextCompat.getColor(context, R.color.md_theme_onPrimary));
        textPaint.setTextSize(64F);
        textPaint.setAntiAlias(true);

        startingCellTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        startingCellTextPaint.setColor(ContextCompat.getColor(context, R.color.md_theme_onSecondaryContainer));
        startingCellTextPaint.setTextSize(64F);
        startingCellTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        startingCellTextPaint.setAntiAlias(true);

        errorTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        errorTextPaint.setTextSize(64F);
        errorTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        errorTextPaint.setAntiAlias(true);

        noteTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        noteTextPaint.setColor(ContextCompat.getColor(context, R.color.md_theme_onPrimary));
        noteTextPaint.setTextSize(20F);
        noteTextPaint.setAntiAlias(true);

        startingCellBackgroundPaint.setStyle(Paint.Style.FILL);
        startingCellBackgroundPaint.setColor(ContextCompat.getColor(context, R.color.cell_starting_bg));

        errorCellPaint.setStyle(Paint.Style.FILL);
        errorCellPaint.setColor(ColorUtils.setAlphaComponent(
            ContextCompat.getColor(context, R.color.md_theme_error), 110));
          }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int sizePixels = Math.min(width, height);
        setMeasuredDimension(sizePixels, sizePixels);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        cellSizePixels = (float) getWidth() / size;
        canvas.drawColor(ContextCompat.getColor(getContext(), R.color.white));
        fillCells(canvas);
        drawLines(canvas);
        drawText(canvas);
    }

    private void fillCells(Canvas canvas) {
        if (cells == null) return;

        int selectedValue = -1;
        if (selectedRow != -1 && selectedCol != -1) {
            selectedValue = cells.get(selectedRow * size + selectedCol).getValue();
        }

        for (Cell cell : cells) {
            int r = cell.getRow();
            int c = cell.getCol();
            int value = cell.getValue();

            // 1. Base backgrounds
            if (cell.isStartingCell()) {
                fillCell(canvas, r, c, startingCellBackgroundPaint);
            }

            // 2. Selection, Highlights, and Conflicts
            if (r == selectedRow && c == selectedCol) {
                fillCell(canvas, r, c, selectedCellPaint);
            } else if (highlightNumbers && selectedValue != -1 && value == selectedValue && selectedValue != 0) {
                fillCell(canvas, r, c, highlightedNumberPaint);
            } else if (selectedRow != -1 && (r == selectedRow || c == selectedCol || (r / sqrtSize == selectedRow / sqrtSize && c / sqrtSize == selectedCol / sqrtSize))) {
                fillCell(canvas, r, c, conflictingCellPaint);
            }

            // 3. Error highlight (Translucent red overlay)
            if (instantErrorChecking && solutionGrid != null && value != 0 && value != solutionGrid[r][c]) {
                fillCell(canvas, r, c, errorCellPaint);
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

                Paint paintToUse;
                if (cell.isStartingCell()) {
                    paintToUse = startingCellTextPaint;
                } else if (instantErrorChecking && solutionGrid != null && value != solutionGrid[r][c]) {
                    paintToUse = errorTextPaint;
                } else {
                    paintToUse = textPaint;
                }

                Rect textBounds = new Rect();
                paintToUse.getTextBounds(valString, 0, valString.length(), textBounds);
                float textWidth = paintToUse.measureText(valString);
                float textHeight = textBounds.height();

                canvas.drawText(valString, (c * cellSizePixels) + cellSizePixels / 2 - textWidth / 2,
                        (r * cellSizePixels) + cellSizePixels / 2 + textHeight / 2, paintToUse);
            } else if (!cell.getNotes().isEmpty()) {
                // Draw notes
                float noteSize = cellSizePixels / 3f;
                for (int note : cell.getNotes()) {
                    int noteRow = (note - 1) / 3;
                    int noteCol = (note - 1) % 3;
                    String noteString = String.valueOf(note);
                    
                    Rect textBounds = new Rect();
                    noteTextPaint.getTextBounds(noteString, 0, noteString.length(), textBounds);
                    float textWidth = noteTextPaint.measureText(noteString);
                    float textHeight = textBounds.height();
                    
                    float x = c * cellSizePixels + noteCol * noteSize + noteSize / 2 - textWidth / 2;
                    float y = r * cellSizePixels + noteRow * noteSize + noteSize / 2 + textHeight / 2;
                    
                    canvas.drawText(noteString, x, y, noteTextPaint);
                }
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

    public void setSolutionGrid(int[][] solution) {
        this.solutionGrid = solution;
        invalidate();
    }

    public void setHighlightNumbers(boolean highlight) {
        this.highlightNumbers = highlight;
        invalidate();
    }

    public void setInstantErrorChecking(boolean errorChecking) {
        this.instantErrorChecking = errorChecking;
        invalidate();
    }

    public void registerListener(OnTouchListener listener) {
        this.listener = listener;
    }

    public interface OnTouchListener {
        void onCellTouched(int row, int col);
    }
}
