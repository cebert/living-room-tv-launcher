package tv.eberts.home;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.media.tv.TvContract;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

/** Edit ROW to change the apps and their order. The first tile is wider. */
final class Apps {
    private static final String HDMI_1 = "com.vt.source.external/.hdmi.HdmiTvInputService/HW2";
    static final Entry[] ROW = {
        new Entry("DirecTV", "com.att.tv", "HDMI 1", HDMI_1),
        new Entry("DirecTV", "com.att.tv", "App", null),
        app("Netflix", "com.netflix.ninja"),
        app("Prime Video", "com.amazon.amazonvideo.livingroom"),
        app("YouTube", "com.google.android.youtube.tv"),
        app("Disney+", "com.disney.disneyplus"),
        app("HappyKids", "com.future.HappyKids")
    };

    private static Entry app(String name, String pkg) {
        return new Entry(name, pkg, null, null);
    }

    static final class Entry {
        final String name, pkg, note, input;

        Entry(String name, String pkg, String note, String input) {
            this.name = name;
            this.pkg = pkg;
            this.note = note;
            this.input = input;
        }
    }

    private final Activity activity;
    private final PackageManager packages;

    Apps(Activity activity) {
        this.activity = activity;
        packages = activity.getPackageManager();
    }

    private Intent launchIntent(String pkg) {
        Intent tv = packages.getLeanbackLaunchIntentForPackage(pkg);
        return tv != null ? tv : packages.getLaunchIntentForPackage(pkg);
    }

    void launch(Entry entry) {
        if (entry.input != null) {
            open(new Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(entry.input)));
            return;
        }
        Intent intent = launchIntent(entry.pkg);
        if (intent == null) {
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=" + Uri.encode(entry.name)));
        }
        open(intent);
    }

    void open(Intent intent) {
        try {
            activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Log.w("Eberts", "could not open " + intent, e);
            Toast.makeText(activity, "That didn't open", Toast.LENGTH_SHORT).show();
        }
    }

    void update(Tile tile, Entry entry) {
        Intent intent = launchIntent(entry.pkg);
        boolean missing = intent == null && entry.input == null;
        tile.setContent(missing ? "Get the app" : entry.note, missing ? null : art(entry.pkg, intent));
    }

    private Drawable art(String pkg, Intent intent) {
        try {
            Drawable banner = intent == null ? null : packages.getActivityBanner(intent);
            if (banner == null) banner = packages.getApplicationBanner(pkg);
            return banner != null ? banner : packages.getApplicationIcon(pkg);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }
}
