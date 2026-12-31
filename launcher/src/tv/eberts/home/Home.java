package tv.eberts.home;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;
import java.util.ArrayList;
import java.util.List;

public final class Home extends Activity {
    private static final float BOB = 180;
    private final List<Tile> tiles = new ArrayList<>();
    private Page page;
    private Bob bob;
    private Apps apps;
    private Refresh refresh;
    private float u;
    private boolean placed, active;
    private final BroadcastReceiver screenOn = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { if (active) welcome(); }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        u = getResources().getDisplayMetrics().widthPixels / 1920f;
        FrameLayout root = new FrameLayout(this);
        page = new Page(this);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        refresh = new Refresh(page);
        apps = new Apps(this);
        for (Apps.Entry entry : Apps.ROW) {
            Tile tile = new Tile(this, entry.name, entry.note, false);
            int index = tiles.size();
            tile.setOnClickListener(v -> apps.launch(entry));
            tile.setOnFocusChangeListener((v, focused) -> {
                if (focused) walkTo(index);
            });
            tiles.add(tile);
            root.addView(tile);
        }

        float gap = 23, unit = (1670 - (tiles.size() - 1) * gap) / (tiles.size() + .4f), x = 173;
        for (int i = 0; i < tiles.size(); i++) {
            float w = i == 0 ? unit * 1.4f : unit;
            place(tiles.get(i), x, 360, w, 270);
            x += w + gap;
        }
        Tile cal = addSmall(root, "Calendar", 1290, v -> agenda(!page.agenda));
        cal.setId(View.generateViewId());
        cal.setNextFocusLeftId(cal.getId());
        for (Tile t : tiles) t.setNextFocusDownId(cal.getId());
        addSmall(root, "Inputs", 1480, v -> apps.open(new Intent("com.android.tv.action.VIEW_INPUTS")));
        addSmall(root, "Settings", 1670, v -> apps.open(new Intent(Settings.ACTION_SETTINGS)));

        bob = new Bob(this);
        root.addView(bob);
        place(bob, 0, 178, BOB, 186);
        setContentView(root);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
        tiles.get(0).requestFocus();
        registerReceiver(screenOn, new IntentFilter(Intent.ACTION_SCREEN_ON));
        if (checkSelfPermission(Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[] {Manifest.permission.READ_CALENDAR}, 1);
        welcome();
    }

    private void place(View v, float x, float y, float w, float h) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(Math.round(w * u), Math.round(h * u));
        p.leftMargin = Math.round(x * u);
        p.topMargin = Math.round(y * u);
        v.setLayoutParams(p);
    }

    private Tile addSmall(FrameLayout root, String name, float x, View.OnClickListener go) {
        Tile t = new Tile(this, name, null, true);
        t.setOnClickListener(go);
        root.addView(t);
        place(t, x, 1010, 173, 56);
        return t;
    }

    private float bobPosition(int index) {
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) tiles.get(index).getLayoutParams();
        return p.leftMargin + (p.width - BOB * u) / 2;
    }

    private void walkTo(int index) {
        float x = bobPosition(index);
        bob.wear(Math.max(0, index - 1)); // both DirecTV tiles share the headphones
        if (placed) {
            bob.animate().translationX(x).setDuration(280).start();
        } else {
            bob.setTranslationX(x);
            placed = true;
        }
    }

    /** The title writes itself while Bob walks in. */
    private void welcome() {
        View f = getCurrentFocus();
        int index = Math.max(0, tiles.indexOf(f));
        bob.animate().cancel();
        bob.setTranslationX(-260 * u);
        bob.animate().translationX(bobPosition(index)).setDuration(1100).start();
        placed = true;
        ValueAnimator a = ValueAnimator.ofFloat(0, 1).setDuration(1100);
        a.addUpdateListener(v -> {
            page.intro = (float) v.getAnimatedValue();
            page.invalidate();
        });
        a.start();
    }

    private void agenda(boolean on) {
        page.agenda = on;
        page.flip = 0;
        for (Tile t : tiles) t.setVisibility(on ? View.INVISIBLE : View.VISIBLE);
        bob.setVisibility(on ? View.INVISIBLE : View.VISIBLE);
        page.invalidate();
    }

    @Override protected void onResume() {
        super.onResume();
        active = true;
        for (int i = 0; i < tiles.size(); i++) {
            apps.update(tiles.get(i), Apps.ROW[i]);
        }
        refresh.start();
    }

    /** The Home button always returns to the tiles. */
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (page.agenda) agenda(false);
        tiles.get(0).requestFocus();
    }

    @Override protected void onPause() {
        active = false;
        refresh.stop();
        super.onPause();
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        super.onRequestPermissionsResult(code, names, results);
        refresh.readCalendar();
    }

    private void handleBack() {
        if (page.agenda) agenda(false);
        else tiles.get(0).requestFocus();
    }

    // Android 11 and 12 have no OnBackInvokedDispatcher.
    @Deprecated @Override public void onBackPressed() {
        handleBack();
    }

    @Override protected void onDestroy() {
        unregisterReceiver(screenOn);
        refresh.close();
        super.onDestroy();
    }
}
