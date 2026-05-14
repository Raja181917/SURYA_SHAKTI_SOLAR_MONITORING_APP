package com.suryashakti.solarmonitor.ui.splash;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.suryashakti.solarmonitor.R;
import com.suryashakti.solarmonitor.ui.auth.AuthActivity;
import com.suryashakti.solarmonitor.ui.common.SolarUi;
import com.suryashakti.solarmonitor.ui.main.MainActivity;

public class SplashActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(SolarUi.dp(this, 26), SolarUi.dp(this, 26), SolarUi.dp(this, 26), SolarUi.dp(this, 26));
        root.setBackground(SolarUi.verticalGradient(Color.parseColor("#F7F9F2"), Color.parseColor("#EBF3E2"), 0, this));

        LinearLayout badge = SolarUi.card(this);
        badge.setGravity(Gravity.CENTER_HORIZONTAL);
        badge.setBackground(SolarUi.verticalGradient(Color.parseColor("#F9FCF4"), Color.parseColor("#EEF5E5"), 34, this));
        badge.setPadding(SolarUi.dp(this, 28), SolarUi.dp(this, 28), SolarUi.dp(this, 28), SolarUi.dp(this, 28));

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_sun_round);
        badge.addView(icon, new LinearLayout.LayoutParams(SolarUi.dp(this, 116), SolarUi.dp(this, 116)));

        SolarUi.addGap(badge, 18);
        badge.addView(SolarUi.pill(this, "SOLAR MONITOR", SolarUi.INK, Color.parseColor("#DFF0C7")));
        SolarUi.addGap(badge, 14);

        TextView title = SolarUi.text(this, getString(R.string.app_name), 34, SolarUi.INK, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        badge.addView(title);

        TextView sub = SolarUi.text(this, "Clean insights for rooftop energy", 16, SolarUi.MUTED, android.graphics.Typeface.NORMAL);
        sub.setGravity(Gravity.CENTER);
        badge.addView(sub);

        SolarUi.addGap(badge, 12);
        TextView credit = SolarUi.text(this, "Developed by Raja Patel", 14, SolarUi.MUTED, android.graphics.Typeface.NORMAL);
        credit.setGravity(Gravity.CENTER);
        badge.addView(credit);

        root.addView(badge, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean loggedIn = getSharedPreferences("surya_auth", MODE_PRIVATE).getBoolean("logged_in", false);
            startActivity(new Intent(this, loggedIn ? MainActivity.class : AuthActivity.class));
            finish();
        }, 1100);
    }
}
