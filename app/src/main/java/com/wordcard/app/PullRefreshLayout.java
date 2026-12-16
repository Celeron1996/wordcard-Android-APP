package com.wordcard.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;

/**
 * Pull-down-to-refresh container for a single ScrollView. Pulling down while
 * the scroll view is at the top reveals a circular spinner; releasing past the
 * threshold triggers the refresh listener and keeps the spinner rotating until
 * {@link #setRefreshing(boolean)} is called with false.
 */
public class PullRefreshLayout extends FrameLayout {

    public interface OnRefreshListener {
        void onRefresh();
    }

    private final ProgressBar indicator;
    private final int touchSlop;
    private final int thresholdPx;
    private final int headerHeightPx;
    private final int indicatorSizePx;
    private ScrollView scrollView;
    private OnRefreshListener listener;
    private boolean refreshing;
    private boolean pulling;
    private boolean startedAtTop;
    private float downX;
    private float downY;
    private float pullDistance;

    public PullRefreshLayout(Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        thresholdPx = dp(64);
        headerHeightPx = dp(62);
        indicatorSizePx = dp(32);
        setClipChildren(false);

        indicator = new ProgressBar(context, null,
                android.R.attr.progressBarStyleSmall);
        indicator.setIndeterminate(true);
        indicator.setIndeterminateTintList(ColorStateList.valueOf(0xFF2563EB));
        indicator.setVisibility(GONE);
        indicator.setAlpha(0f);
        LayoutParams lp = new LayoutParams(indicatorSizePx, indicatorSizePx);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        addView(indicator, lp);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    public void setScrollView(ScrollView view) {
        scrollView = view;
        scrollView.setOverScrollMode(OVER_SCROLL_NEVER);
    }

    public void setOnRefreshListener(OnRefreshListener refreshListener) {
        listener = refreshListener;
    }

    public boolean isRefreshing() {
        return refreshing;
    }

    public void setRefreshing(boolean value) {
        if (refreshing == value) {
            return;
        }
        refreshing = value;
        if (refreshing) {
            pulling = false;
            pullDistance = headerHeightPx;
            showIndicator(headerHeightPx, true);
            if (scrollView != null) {
                scrollView.animate().cancel();
                scrollView.animate().translationY(headerHeightPx)
                        .setDuration(140).start();
            }
        } else {
            if (scrollView != null) {
                scrollView.animate().cancel();
                scrollView.animate().translationY(0f)
                        .setDuration(180)
                        .withEndAction(() -> {
                            if (!refreshing) {
                                indicator.setVisibility(GONE);
                            }
                        }).start();
            } else {
                indicator.setVisibility(GONE);
            }
        }
    }

    private void showIndicator(float distance, boolean fullScale) {
        float progress = Math.max(0f, Math.min(1f, distance / thresholdPx));
        indicator.animate().cancel();
        indicator.setVisibility(VISIBLE);
        indicator.setTranslationY((distance / 2f) - (indicatorSizePx / 2f));
        if (fullScale) {
            indicator.setAlpha(1f);
            indicator.setScaleX(1f);
            indicator.setScaleY(1f);
        } else {
            indicator.setAlpha(progress);
            float scale = 0.55f + 0.45f * progress;
            indicator.setScaleX(scale);
            indicator.setScaleY(scale);
        }
    }

    private boolean canPullDown() {
        return scrollView == null || !scrollView.canScrollVertically(-1);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (refreshing) {
            return false;
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = ev.getX();
            downY = ev.getY();
            pulling = false;
            startedAtTop = canPullDown();
            pullDistance = 0f;
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            float x = ev.getX();
            float y = ev.getY();
            float dx = x - downX;
            float dy = y - downY;
            if (startedAtTop && (dy > touchSlop) && (dy > Math.abs(dx)) &&
                    canPullDown()) {
                pulling = true;
                downY = y - touchSlop;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = ev.getX();
            downY = ev.getY();
            startedAtTop = canPullDown();
            pulling = startedAtTop;
            pullDistance = 0f;
            return true;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (!pulling || refreshing) {
                return true;
            }
            float dy = ev.getY() - downY;
            if (dy < 0f) {
                dy = 0f;
            }
            pullDistance = Math.min(headerHeightPx * 1.45f, dy * 0.55f);
            if (scrollView != null) {
                scrollView.animate().cancel();
                scrollView.setTranslationY(pullDistance);
            }
            showIndicator(pullDistance, false);
            return true;
        }
        if ((action == MotionEvent.ACTION_UP) ||
                (action == MotionEvent.ACTION_CANCEL)) {
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(false);
            }
            if (!pulling) {
                return true;
            }
            pulling = false;
            if ((action == MotionEvent.ACTION_UP) &&
                    (pullDistance >= thresholdPx)) {
                setRefreshing(true);
                if (listener != null) {
                    listener.onRefresh();
                }
            } else {
                animateBack();
            }
            return true;
        }
        return true;
    }

    private void animateBack() {
        if (scrollView != null) {
            scrollView.animate().cancel();
            scrollView.animate().translationY(0f)
                    .setDuration(160).start();
        }
        indicator.animate().cancel();
        indicator.animate().alpha(0f)
                .setDuration(140)
                .withEndAction(() -> {
                    if (!refreshing) {
                        indicator.setVisibility(GONE);
                    }
                }).start();
    }
}
