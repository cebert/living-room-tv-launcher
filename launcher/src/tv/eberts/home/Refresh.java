package tv.eberts.home;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Keep calendar reads independent of slow network requests. Only the UI thread changes the page. */
final class Refresh {
    private static final long MINUTE = 60_000;
    private static final long REFRESH = 30 * MINUTE;
    private static final long RETRY = 3 * MINUTE;
    private static final long STALE = 180 * MINUTE;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService network = Executors.newSingleThreadExecutor();
    private final ExecutorService calendar = Executors.newSingleThreadExecutor();
    private final Page page;
    private final Feed<Data.Weather> weather;
    private final Feed<List<String>> news;
    private List<String> headlines = Collections.emptyList();
    private int headline;
    private boolean closed;

    Refresh(Page page) {
        this.page = page;
        weather = new Feed<>(Data::weather, value -> page.weather = value);
        news = new Feed<>(Data::headlines, titles -> {
            headlines = titles == null ? Collections.emptyList() : titles;
            headline = 0;
            nextHeadline();
        });
    }

    private void nextHeadline() {
        page.headline = headlines.isEmpty() ? "" : headlines.get(headline++ % headlines.size());
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long now = SystemClock.elapsedRealtime();
            weather.refresh(now);
            news.refresh(now);
            nextHeadline();
            readCalendar();
            page.invalidate();
            ui.postDelayed(this, 30_000 - System.currentTimeMillis() % 30_000);
        }
    };

    private final Runnable turn = new Runnable() {
        @Override public void run() {
            if (page.hasMorePages()) {
                page.flip++;
                page.invalidate();
            }
            ui.postDelayed(this, 8000);
        }
    };

    void start() {
        tick.run();
        ui.postDelayed(turn, 8000);
    }

    void stop() {
        ui.removeCallbacks(tick);
        ui.removeCallbacks(turn);
    }

    void close() {
        closed = true;
        ui.removeCallbacksAndMessages(null);
        network.shutdownNow();
        calendar.shutdownNow();
    }

    void readCalendar() {
        calendar.execute(() -> {
            List<List<Data.Event>> events = Data.calendar(page.getContext());
            ui.post(() -> {
                if (closed) return;
                page.events = events;
                page.invalidate();
            });
        });
    }

    private final class Feed<T> {
        private final Callable<T> fetch;
        private final Consumer<T> display;
        private long next, expires;
        private boolean pending;

        Feed(Callable<T> fetch, Consumer<T> display) {
            this.fetch = fetch;
            this.display = display;
        }

        void refresh(long now) {
            if (expires != 0 && now >= expires) {
                display.accept(null);
                expires = 0;
            }
            if (pending || now < next) return;
            pending = true;
            network.execute(() -> {
                try {
                    T value = fetch.call();
                    ui.post(() -> {
                        if (closed) return;
                        pending = false;
                        long received = SystemClock.elapsedRealtime();
                        next = received + REFRESH;
                        expires = received + STALE;
                        display.accept(value);
                        page.invalidate();
                    });
                } catch (Exception e) {
                    Log.w("Eberts", "Refresh failed", e);
                    ui.post(() -> {
                        pending = false;
                        next = SystemClock.elapsedRealtime() + RETRY;
                    });
                }
            });
        }
    }
}
