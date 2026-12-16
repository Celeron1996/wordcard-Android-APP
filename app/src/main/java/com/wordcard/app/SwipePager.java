package com.wordcard.app;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.Scroller;

/** Minimal horizontal page switcher used by the connected-device screens. */
public class SwipePager extends ViewGroup {

    public interface OnPageChangeListener {
        void onPageSelected(int page);
    }

    private final Scroller scroller;
    private final int touchSlop;
    private OnPageChangeListener listener;
    private int currentPage;
    private float downX;
    private float downY;
    private float lastX;
    private boolean dragging;

    public SwipePager(Context context) {
        this(context, null);
    }

    public SwipePager(Context context, AttributeSet attrs) {
        super(context, attrs);
        scroller = new Scroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setClipChildren(true);
    }

    public void setOnPageChangeListener(OnPageChangeListener listener) {
        this.listener = listener;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int page) {
        setCurrentPage(page, true);
    }

    public void setCurrentPage(int page, boolean smooth) {
        int count = getChildCount();
        if (count == 0) {
            return;
        }
        page = Math.max(0, Math.min(page, count - 1));
        int width = getWidth();
        if (width <= 0) {
            currentPage = page;
            return;
        }
        if (!scroller.isFinished()) {
            scroller.abortAnimation();
        }
        int target = page * width;
        boolean changed = (page != currentPage);
        currentPage = page;
        if (smooth) {
            scroller.startScroll(getScrollX(), 0, target - getScrollX(), 0, 220);
            postInvalidateOnAnimation();
        } else {
            scrollTo(target, 0);
        }
        if (changed && listener != null) {
            listener.onPageSelected(page);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            child.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(resolveSize(width, widthMeasureSpec),
                resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int width = right - left;
        int height = bottom - top;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            child.layout(i * width, 0, (i + 1) * width, height);
        }
        if ((width > 0) && (scroller.isFinished())) {
            scrollTo(currentPage * width, 0);
        }
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollTo(scroller.getCurrX(), 0);
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = ev.getX();
            downY = ev.getY();
            lastX = downX;
            dragging = false;
            if (!scroller.isFinished()) {
                scroller.abortAnimation();
            }
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            float x = ev.getX();
            float y = ev.getY();
            float dx = x - downX;
            float dy = y - downY;
            if (!dragging && (Math.abs(dx) > touchSlop)
                    && (Math.abs(dx) > Math.abs(dy))) {
                dragging = true;
                lastX = x;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                return true;
            }
        } else if ((action == MotionEvent.ACTION_UP)
                || (action == MotionEvent.ACTION_CANCEL)) {
            dragging = false;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downX = ev.getX();
                downY = ev.getY();
                lastX = downX;
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE: {
                float x = ev.getX();
                float y = ev.getY();
                if (!dragging) {
                    float dx = x - downX;
                    float dy = y - downY;
                    if ((Math.abs(dx) > touchSlop) && (Math.abs(dx) > Math.abs(dy))) {
                        dragging = true;
                        lastX = x;
                    } else {
                        return true;
                    }
                }
                float delta = lastX - x;
                lastX = x;
                int max = (getChildCount() > 1)
                        ? ((getChildCount() - 1) * getWidth()) : 0;
                int next = getScrollX() + (int) delta;
                if (next < 0) {
                    next = 0;
                } else if (next > max) {
                    next = max;
                }
                scrollTo(next, 0);
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (dragging && (getWidth() > 0)) {
                    dragging = false;
                    int width = getWidth();
                    int nearest = (getScrollX() + (width / 2)) / width;
                    nearest = Math.max(0, Math.min(nearest, getChildCount() - 1));
                    snapToPage(nearest);
                }
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            }
            default:
                return super.onTouchEvent(ev);
        }
    }

    private void snapToPage(int page) {
        int width = getWidth();
        if (width <= 0) {
            return;
        }
        if (!scroller.isFinished()) {
            scroller.abortAnimation();
        }
        int target = page * width;
        scroller.startScroll(getScrollX(), 0, target - getScrollX(), 0, 220);
        if (page != currentPage) {
            currentPage = page;
            if (listener != null) {
                listener.onPageSelected(page);
            }
        }
        postInvalidateOnAnimation();
    }
}
