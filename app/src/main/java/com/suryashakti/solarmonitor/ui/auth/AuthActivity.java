package com.suryashakti.solarmonitor.ui.auth;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.suryashakti.solarmonitor.R;
import com.suryashakti.solarmonitor.ui.common.SolarUi;
import com.suryashakti.solarmonitor.ui.main.MainActivity;

public class AuthActivity extends Activity {
    private static final String PREFS = "surya_auth";

    private boolean registerMode = false;
    private EditText nameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private EditText capacityInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.getBoolean("logged_in", false)) {
            goMain();
            return;
        }
        render();
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(SolarUi.verticalGradient(Color.parseColor("#07131F"), Color.parseColor("#0E2230"), 0, this));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(SolarUi.dp(this, 18), SolarUi.dp(this, 22), SolarUi.dp(this, 18), SolarUi.dp(this, 24));
        scroll.addView(root);

        FrameLayout hero = new FrameLayout(this);
        hero.setBackground(SolarUi.verticalGradient(Color.parseColor("#0B1F31"), Color.parseColor("#13314A"), 36, this));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 328));
        root.addView(hero, heroParams);

        ImageView art = new ImageView(this);
        art.setImageResource(R.drawable.login_bg_solar);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setAlpha(0.78f);
        hero.addView(art, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        View shade = new View(this);
        shade.setBackground(heroShade());
        hero.addView(shade, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout heroContent = new LinearLayout(this);
        heroContent.setOrientation(LinearLayout.VERTICAL);
        heroContent.setPadding(SolarUi.dp(this, 22), SolarUi.dp(this, 22), SolarUi.dp(this, 22), SolarUi.dp(this, 22));
        hero.addView(heroContent, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = SolarUi.pill(this, "SOLAR MONITOR", Color.WHITE, Color.argb(58, 255, 255, 255));
        topRow.addView(badge);
        TextView rightBadge = SolarUi.pill(this, "LIVE", Color.parseColor("#E7FFBB"), Color.argb(42, 183, 227, 108));
        LinearLayout.LayoutParams rightBadgeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rightBadgeParams.leftMargin = SolarUi.dp(this, 8);
        topRow.addView(rightBadge, rightBadgeParams);
        heroContent.addView(topRow);

        SolarUi.addGap(heroContent, 22);
        heroContent.addView(SolarUi.text(this, "Beautiful solar insights,\nwith a darker edge.", 31, Color.WHITE, android.graphics.Typeface.BOLD));
        SolarUi.addGap(heroContent, 8);
        heroContent.addView(SolarUi.text(this, "Track generation, storage, and impact with a more cinematic solar dashboard.", 15, Color.parseColor("#C7D4DE"), android.graphics.Typeface.NORMAL));
        SolarUi.addGap(heroContent, 22);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statCard("20.1 kWh", "Stored"));
        stats.addView(statCard("72%", "Powered"));
        stats.addView(statCard("Rp 237K", "Savings"));
        heroContent.addView(stats);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(SolarUi.dp(this, 20), SolarUi.dp(this, 20), SolarUi.dp(this, 20), SolarUi.dp(this, 20));
        form.setBackground(formCardBackground());
        form.setElevation(SolarUi.dp(this, 6));
        LinearLayout.LayoutParams formParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        formParams.topMargin = -SolarUi.dp(this, 52);
        root.addView(form, formParams);

        form.addView(SolarUi.text(this, registerMode ? "Create account" : "Welcome back", 27, Color.WHITE, android.graphics.Typeface.BOLD));
        form.addView(SolarUi.text(this,
                registerMode ? "Set up your plant profile and start monitoring." : "Sign in with the account you created for your plant.",
                14, Color.parseColor("#9EB2C1"), android.graphics.Typeface.NORMAL));
        SolarUi.addGap(form, 18);

        if (registerMode) {
            nameInput = field(form, "Full name", InputType.TYPE_CLASS_TEXT);
            SolarUi.addGap(form, 12);
        }

        emailInput = field(form, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        SolarUi.addGap(form, 12);

        passwordInput = field(form, "Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        if (registerMode) {
            SolarUi.addGap(form, 12);
            capacityInput = field(form, "Solar panel capacity (kW)",
                    InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        }

        SolarUi.addGap(form, 18);
        TextView action = primaryButton(registerMode ? "Create account" : "Login");
        action.setOnClickListener(v -> {
            if (registerMode) {
                doRegister();
            } else {
                doLogin();
            }
        });
        form.addView(action);

        if (!registerMode) {
            SolarUi.addGap(form, 10);
            TextView forgot = SolarUi.text(this, "Forgot Password?", 14, Color.parseColor("#A8E86D"), android.graphics.Typeface.BOLD);
            forgot.setGravity(Gravity.CENTER_HORIZONTAL);
            SolarUi.makeTappable(forgot);
            forgot.setOnClickListener(v -> toast("Reset link sent to your email"));
            form.addView(forgot);
        }

        SolarUi.addGap(form, 18);
        TextView switchMode = SolarUi.text(this,
                registerMode ? "Already have an account? Login" : "Don't have an account? Sign Up",
                15, Color.parseColor("#B8C7D3"), android.graphics.Typeface.BOLD);
        switchMode.setGravity(Gravity.CENTER_HORIZONTAL);
        SolarUi.makeTappable(switchMode);
        switchMode.setOnClickListener(v -> {
            registerMode = !registerMode;
            render();
        });
        form.addView(switchMode);

        setContentView(scroll);
    }

    private LinearLayout statCard(String value, String label) {
        LinearLayout card = SolarUi.softPanel(this);
        card.setGravity(Gravity.CENTER);
        card.setBackground(SolarUi.stroked(Color.argb(38, 255, 255, 255), Color.argb(68, 203, 225, 238), 24, this));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        params.rightMargin = SolarUi.dp(this, 8);
        card.setLayoutParams(params);
        card.addView(SolarUi.text(this, value, 19, Color.WHITE, android.graphics.Typeface.BOLD));
        card.addView(SolarUi.text(this, label, 12, Color.parseColor("#C8D4DE"), android.graphics.Typeface.NORMAL));
        return card;
    }

    private EditText field(LinearLayout parent, String hint, int inputType) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setSingleLine(true);
        edit.setTextSize(15);
        edit.setTextColor(Color.WHITE);
        edit.setHintTextColor(Color.parseColor("#7F95A6"));
        edit.setInputType(inputType);
        edit.setPadding(SolarUi.dp(this, 18), 0, SolarUi.dp(this, 18), 0);
        edit.setBackground(SolarUi.stroked(Color.parseColor("#142737"), Color.parseColor("#274354"), 22, this));
        parent.addView(edit, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 58)));
        return edit;
    }

    private TextView primaryButton(String label) {
        TextView button = SolarUi.text(this, label, 16, SolarUi.INK, android.graphics.Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, SolarUi.dp(this, 16), 0, SolarUi.dp(this, 16));
        button.setBackground(SolarUi.horizontalGradient(Color.parseColor("#D3F09A"), Color.parseColor("#B7E36C"), 30, this));
        SolarUi.makeTappable(button);
        return button;
    }

    private GradientDrawable heroShade() {
        return new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        Color.parseColor("#22071018"),
                        Color.parseColor("#66101F2E"),
                        Color.parseColor("#D60B1620")
                });
    }

    private GradientDrawable formCardBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#D6132230"));
        drawable.setCornerRadius(SolarUi.dp(this, 30));
        drawable.setStroke(SolarUi.dp(this, 1), Color.parseColor("#264255"));
        return drawable;
    }

    private void doLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            toast("Please fill in all fields");
            return;
        }

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String storedEmail = prefs.getString("email", "");
        String storedPass = prefs.getString("password", "");
        if (TextUtils.isEmpty(storedEmail) || TextUtils.isEmpty(storedPass)) {
            toast("Create an account first to sign in");
            registerMode = true;
            render();
            return;
        }
        boolean matchStored = storedEmail.equalsIgnoreCase(email) && storedPass.equals(password);
        if (!matchStored) {
            toast("Incorrect email or password");
            return;
        }

        prefs.edit().putBoolean("logged_in", true).putString("email", email).apply();
        toast("Signed in successfully");
        goMain();
    }

    private void doRegister() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String capacity = capacityInput != null ? capacityInput.getText().toString().trim() : "5.0";

        if (TextUtils.isEmpty(name)) {
            toast("Please enter your name");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Enter a valid email address");
            return;
        }
        if (password.length() < 6) {
            toast("Password must be at least 6 characters");
            return;
        }

        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password", password)
                .putString("capacity", TextUtils.isEmpty(capacity) ? "5.0" : capacity)
                .apply();

        toast("Account created. Please log in.");
        registerMode = false;
        render();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
