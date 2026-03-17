package org.schabi.newpipe.player.helper;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.util.concurrent.TimeUnit;

public class SleepTimerManager {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable;
    private final OnTimerFinishedListener listener;
    private long finishTime;
    private boolean isActive;

    public interface OnTimerFinishedListener {
        void onTimerFinished();
    }

    public SleepTimerManager(@NonNull final OnTimerFinishedListener listener) {
        this.listener = listener;
        this.timerRunnable = () -> {
            isActive = false;
            finishTime = 0;
            listener.onTimerFinished();
        };
    }

    public void start(final long minutes) {
        cancel();
        if (minutes <= 0) {
            return;
        }
        isActive = true;
        finishTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes);
        handler.postDelayed(timerRunnable, TimeUnit.MINUTES.toMillis(minutes));
    }

    public void cancel() {
        handler.removeCallbacks(timerRunnable);
        isActive = false;
        finishTime = 0;
    }

    public boolean isActive() {
        return isActive;
    }

    public long getRemainingMillis() {
        if (!isActive) {
            return 0;
        }
        return Math.max(0, finishTime - System.currentTimeMillis());
    }
}
