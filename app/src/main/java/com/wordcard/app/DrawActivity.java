package com.wordcard.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class DrawActivity extends Activity {

    private static final int CANVAS_SIZE = 152;
    private static final int MAX_UNDO = 20;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private final Paint brushPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Bitmap> undoStack = new ArrayList<>();

    private DrawingView drawingView;
    private EditText textInput;
    private SeekBar sizeSeek;
    private LoadingButton modeButton;
    private boolean textMode;

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        bitmap = Bitmap.createBitmap(CANVAS_SIZE, CANVAS_SIZE, Bitmap.Config.ARGB_8888);
        bitmapCanvas = new Canvas(bitmap);
        bitmapCanvas.drawColor(Color.WHITE);

        brushPaint.setColor(Color.BLACK);
        brushPaint.setStyle(Paint.Style.STROKE);
        brushPaint.setStrokeCap(Paint.Cap.ROUND);
        brushPaint.setStrokeJoin(Paint.Join.ROUND);
        brushPaint.setStrokeWidth(2f);

        textPaint.setColor(Color.BLACK);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        textPaint.setTextSize(14f);

        buildUi();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("涂鸦画板");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("画笔模式：在画布上拖动涂鸦；文字模式：先输入文字，再点击画布放置。"
                + "完成后点“完成”返回并生成屏保图片。");
        hint.setTextSize(12);
        hint.setTextColor(Color.rgb(100, 100, 100));
        hint.setPadding(0, dp(6), 0, dp(6));
        root.addView(hint);

        LinearLayout toolRow = new LinearLayout(this);
        toolRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(toolRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        modeButton = addToolButton(toolRow, "当前：画笔（点击切换文字）",
                v -> toggleMode());
        addToolButton(toolRow, "撤销", v -> undo());
        addToolButton(toolRow, "清空", v -> clearCanvas());

        textInput = new EditText(this);
        textInput.setHint("输入要添加的文字");
        textInput.setVisibility(View.GONE);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = dp(4);
        root.addView(textInput, textParams);

        TextView sizeLabel = new TextView(this);
        sizeLabel.setText("画笔粗细 / 文字字号");
        sizeLabel.setTextSize(12);
        root.addView(sizeLabel);

        sizeSeek = new SeekBar(this);
        sizeSeek.setMax(4);
        sizeSeek.setProgress(1);
        sizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int size = progress + 1;
                brushPaint.setStrokeWidth(size);
                textPaint.setTextSize(12f + size * 2f);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        root.addView(sizeSeek);

        drawingView = new DrawingView();
        LinearLayout.LayoutParams canvasParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        canvasParams.topMargin = dp(6);
        canvasParams.bottomMargin = dp(6);
        root.addView(drawingView, canvasParams);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(actionRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        addActionButton(actionRow, "取消", LoadingButton.STYLE_SECONDARY,
                v -> finish());
        addActionButton(actionRow, "完成", LoadingButton.STYLE_PRIMARY,
                v -> finishWithImage());
    }

    private LoadingButton addToolButton(LinearLayout parent, String text,
                                        View.OnClickListener listener) {
        LoadingButton button = new LoadingButton(this, text,
                LoadingButton.STYLE_SECONDARY);
        button.setTextSize(11);
        button.setMaxLines(2);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(2);
        params.rightMargin = dp(2);
        parent.addView(button, params);
        return button;
    }

    private void addActionButton(LinearLayout parent, String text, int style,
                                 View.OnClickListener listener) {
        LoadingButton button = new LoadingButton(this, text, style);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(4);
        params.rightMargin = dp(4);
        params.topMargin = dp(8);
        parent.addView(button, params);
    }

    private void toggleMode() {
        textMode = !textMode;
        textInput.setVisibility(textMode ? View.VISIBLE : View.GONE);
        modeButton.setText(textMode ? "当前：文字（点击切换画笔）"
                : "当前：画笔（点击切换文字）");
        if (textMode) {
            textInput.requestFocus();
        } else {
            textInput.clearFocus();
        }
    }

    private void pushUndo() {
        Bitmap copy = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        if (copy != null) {
            undoStack.add(copy);
            while (undoStack.size() > MAX_UNDO) {
                Bitmap removed = undoStack.remove(0);
                removed.recycle();
            }
        }
    }

    private void undo() {
        if (undoStack.isEmpty()) {
            return;
        }
        Bitmap previous = undoStack.remove(undoStack.size() - 1);
        bitmap.recycle();
        bitmap = previous;
        bitmapCanvas = new Canvas(bitmap);
        drawingView.invalidate();
    }

    private void clearCanvas() {
        pushUndo();
        bitmapCanvas.drawColor(Color.WHITE);
        drawingView.invalidate();
    }

    private void finishWithImage() {
        Intent result = new Intent();
        result.putExtra("image", bitmap);
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    protected void onDestroy() {
        for (Bitmap item : undoStack) {
            item.recycle();
        }
        undoStack.clear();
        super.onDestroy();
    }

    private class DrawingView extends View {
        private final Rect srcRect = new Rect(0, 0, CANVAS_SIZE, CANVAS_SIZE);
        private final RectF dstRect = new RectF();
        private final Paint drawPaint = new Paint();
        private float lastX;
        private float lastY;
        private boolean drawing;

        DrawingView() {
            super(DrawActivity.this);
            drawPaint.setFilterBitmap(false);
            setBackgroundColor(Color.rgb(225, 225, 225));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            setMeasuredDimension(width, width);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float scale = Math.min(getWidth(), getHeight()) / (float) CANVAS_SIZE;
            float drawSize = CANVAS_SIZE * scale;
            float left = (getWidth() - drawSize) / 2f;
            float top = (getHeight() - drawSize) / 2f;
            dstRect.set(left, top, left + drawSize, top + drawSize);
            canvas.drawRect(dstRect, new Paint(Color.WHITE));
            canvas.drawBitmap(bitmap, srcRect, dstRect, drawPaint);
            Paint border = new Paint();
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(2f);
            border.setColor(Color.rgb(120, 120, 120));
            canvas.drawRect(dstRect, border);
        }

        private float toCanvasX(float viewX) {
            float scale = Math.min(getWidth(), getHeight()) / (float) CANVAS_SIZE;
            float drawSize = CANVAS_SIZE * scale;
            float left = (getWidth() - drawSize) / 2f;
            float value = (viewX - left) / scale;
            return Math.max(0f, Math.min(CANVAS_SIZE - 1f, value));
        }

        private float toCanvasY(float viewY) {
            float scale = Math.min(getWidth(), getHeight()) / (float) CANVAS_SIZE;
            float drawSize = CANVAS_SIZE * scale;
            float top = (getHeight() - drawSize) / 2f;
            float value = (viewY - top) / scale;
            return Math.max(0f, Math.min(CANVAS_SIZE - 1f, value));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = toCanvasX(event.getX());
            float y = toCanvasY(event.getY());

            if (textMode) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    String text = textInput.getText().toString();
                    if (text.trim().isEmpty()) {
                        Toast.makeText(DrawActivity.this, "请先输入文字",
                                Toast.LENGTH_SHORT).show();
                        return true;
                    }
                    pushUndo();
                    Paint.FontMetrics fm = textPaint.getFontMetrics();
                    float textWidth = textPaint.measureText(text);
                    float textHeight = fm.descent - fm.ascent;
                    float drawX = Math.max(0f, Math.min(CANVAS_SIZE - textWidth, x));
                    float topY = Math.max(0f, Math.min(CANVAS_SIZE - textHeight, y));
                    float baseline = topY - fm.ascent;
                    bitmapCanvas.drawText(text, drawX, baseline, textPaint);
                    invalidate();
                }
                return true;
            }

            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pushUndo();
                    drawing = true;
                    lastX = x;
                    lastY = y;
                    bitmapCanvas.drawLine(lastX, lastY, lastX + 0.1f, lastY, brushPaint);
                    invalidate();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (drawing) {
                        bitmapCanvas.drawLine(lastX, lastY, x, y, brushPaint);
                        lastX = x;
                        lastY = y;
                        invalidate();
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (drawing) {
                        bitmapCanvas.drawLine(lastX, lastY, x, y, brushPaint);
                        drawing = false;
                        invalidate();
                    }
                    break;
                default:
                    break;
            }
            return true;
        }
    }
}
