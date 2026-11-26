package it.sirena.tapo;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

/** Flashing red screen; the big round button in the middle stops the siren. */
public class AlarmActivity extends Activity {
    private ObjectAnimator flash;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Back does nothing: only STOP silences the siren.
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> {});

        float dp = getResources().getDisplayMetrics().density;
        FrameLayout root = new FrameLayout(this);

        TextView title = new TextView(this);
        title.setText("ALLARME");
        title.setTextColor(Color.WHITE);
        title.setTextSize(44);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.1f);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        titleLp.topMargin = (int) (120 * dp);
        root.addView(title, titleLp);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.WHITE);
        Button stop = new Button(this);
        stop.setText("STOP");
        stop.setTextSize(36);
        stop.setTypeface(Typeface.DEFAULT_BOLD);
        stop.setTextColor(Color.rgb(200, 0, 0));
        stop.setBackground(circle);
        stop.setContentDescription("Ferma la sirena");
        stop.setOnClickListener(v -> {
            Siren.stop(this);
            finish();
        });
        int size = (int) (240 * dp);
        root.addView(stop, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));

        setContentView(root);

        flash = ObjectAnimator.ofObject(root, "backgroundColor", new ArgbEvaluator(),
                Color.rgb(220, 0, 0), Color.rgb(110, 0, 0));
        flash.setDuration(500);
        flash.setRepeatMode(ValueAnimator.REVERSE);
        flash.setRepeatCount(ValueAnimator.INFINITE);
        flash.start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Siren.isRinging()) {
            // Reopened after STOP, or the process died: clear any leftover notification and close.
            Siren.stop(this);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        flash.cancel();
        super.onDestroy();
    }
}
