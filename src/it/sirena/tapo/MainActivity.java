package it.sirena.tapo;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Setup screen: the three permissions the siren needs, plus a test button. */
public class MainActivity extends Activity {
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        list.setPadding(pad, pad * 3, pad, pad);
        setContentView(list);
        // Dark status bar icons on the light background.
        getWindow().getInsetsController().setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        list.removeAllViews();
        NotificationManager nm = getSystemService(NotificationManager.class);

        TextView title = new TextView(this);
        title.setText("Sirena Tapo");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.BLACK);
        list.addView(title);

        boolean listener = nm.isNotificationListenerAccessGranted(new ComponentName(this, TapoListener.class));
        boolean notify = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        boolean fullScreen = nm.canUseFullScreenIntent();

        TextView status = new TextView(this);
        status.setTextSize(18);
        status.setTextColor(Color.DKGRAY);
        int gap = (int) (12 * getResources().getDisplayMetrics().density);
        status.setPadding(0, gap, 0, gap);
        status.setText(listener && notify && fullScreen
                ? "✅ Attiva: alla notifica d'intrusione di Tapo suona la sirena."
                : "⚠️ Concedi i permessi qui sotto.");
        list.addView(status);

        if (!listener) addButton("Concedi accesso alle notifiche", () -> startActivity(
                new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                        .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                                new ComponentName(this, TapoListener.class).flattenToString())));
        if (!notify) addButton("Consenti le notifiche",
                () -> requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1));
        if (!fullScreen) addButton("Consenti schermo intero", () -> startActivity(
                new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                        Uri.parse("package:" + getPackageName()))));

        addButton("Prova la sirena", () -> {
            Siren.start(this); // also opens the red screen
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        render();
    }

    private void addButton(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (8 * getResources().getDisplayMetrics().density);
        b.setGravity(Gravity.CENTER);
        list.addView(b, lp);
    }
}
