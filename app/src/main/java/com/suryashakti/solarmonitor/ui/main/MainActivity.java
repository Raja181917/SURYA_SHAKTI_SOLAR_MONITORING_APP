package com.suryashakti.solarmonitor.ui.main;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.text.InputType;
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
import com.suryashakti.solarmonitor.data.AppSetting;
import com.suryashakti.solarmonitor.data.EnergyLog;
import com.suryashakti.solarmonitor.data.SolarDatabase;
import com.suryashakti.solarmonitor.ui.auth.AuthActivity;
import com.suryashakti.solarmonitor.ui.common.SolarUi;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String PREFS = "surya_auth";
    private static final String DEFAULT_LOCATION = "Ahmedabad, Gujarat";
    private static final String DEFAULT_PANEL_TYPE = "Monocrystalline";

    private FrameLayout content;
    private LinearLayout nav;
    private SharedPreferences prefs;
    private SolarDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int selected;
    private final String[] tabs = {"Home", "Log", "Report", "Sync", "Settings"};

    private List<EnergyLog> cachedLogs = new ArrayList<>();
    private double cachedRate = 8.0;
    private double cachedCapacity = 5.0;
    private String cachedLocation = DEFAULT_LOCATION;
    private String cachedPanelType = DEFAULT_PANEL_TYPE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        database = SolarDatabase.getInstance(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(SolarUi.verticalGradient(Color.parseColor("#F7F8F2"), Color.parseColor("#EEF3E7"), 0, this));

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(SolarUi.dp(this, 8), SolarUi.dp(this, 8), SolarUi.dp(this, 8), SolarUi.dp(this, 8));
        nav.setBackground(SolarUi.stroked(Color.argb(246, 255, 255, 255), SolarUi.LINE, 32, this));
        nav.setElevation(SolarUi.dp(this, 4));

        FrameLayout navWrap = new FrameLayout(this);
        navWrap.setPadding(SolarUi.dp(this, 14), SolarUi.dp(this, 4), SolarUi.dp(this, 14), SolarUi.dp(this, 12));
        navWrap.addView(nav, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 72)));
        root.addView(navWrap);

        setContentView(root);

        executor.execute(() -> {
            database.seedIfFirstRun();
            refreshCacheAndRun(() -> select(0));
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private void select(int index) {
        selected = index;
        runOnUiThread(() -> {
            nav.removeAllViews();
            for (int i = 0; i < tabs.length; i++) {
                final int item = i;
                LinearLayout tab = new LinearLayout(this);
                tab.setOrientation(LinearLayout.VERTICAL);
                tab.setGravity(Gravity.CENTER);
                tab.setPadding(0, SolarUi.dp(this, 7), 0, SolarUi.dp(this, 7));
                tab.setBackground(i == selected
                        ? SolarUi.verticalGradient(Color.parseColor("#DFF3C8"), Color.parseColor("#CFEAAE"), 22, this)
                        : SolarUi.rounded(Color.TRANSPARENT, 22, this));
                TextView icon = SolarUi.text(this, tabGlyph(i), 16,
                        i == selected ? SolarUi.INK : SolarUi.MUTED, android.graphics.Typeface.BOLD);
                icon.setGravity(Gravity.CENTER);
                TextView label = SolarUi.text(this, tabs[i], 11,
                        i == selected ? SolarUi.INK : SolarUi.MUTED, android.graphics.Typeface.BOLD);
                label.setGravity(Gravity.CENTER);
                tab.addView(icon);
                tab.addView(label);
                SolarUi.makeTappable(tab);
                tab.setOnClickListener(v -> loadTab(item));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
                lp.setMargins(SolarUi.dp(this, 3), 0, SolarUi.dp(this, 3), 0);
                nav.addView(tab, lp);
            }

            content.removeAllViews();
            content.addView(pageFor(index));
        });
    }

    private String tabGlyph(int index) {
        switch (index) {
            case 1: return "●";
            case 2: return "▲";
            case 3: return "◌";
            case 4: return "◍";
            default: return "◉";
        }
    }

    private void loadTab(int index) {
        executor.execute(() -> refreshCacheAndRun(() -> select(index)));
    }

    private void refreshCacheAndRun(Runnable then) {
        cachedLogs = database.logDao().getAll();
        cachedRate = parseDouble(database.settingDao().get("rate"), 8.0);
        cachedCapacity = parseDouble(database.settingDao().get("capacity"), 5.0);
        cachedLocation = defaultIfEmpty(database.settingDao().get("location"), DEFAULT_LOCATION);
        cachedPanelType = defaultIfEmpty(database.settingDao().get("panel_type"), DEFAULT_PANEL_TYPE);
        then.run();
    }

    private View pageFor(int index) {
        switch (index) {
            case 1: return logPage();
            case 2: return reportPage();
            case 3: return syncPage();
            case 4: return settingsPage();
            default: return dashboardPage();
        }
    }

    private View dashboardPage() {
        List<EnergyLog> logs = cachedLogs;
        EnergyLog today = logs.isEmpty() ? emptyLog() : logs.get(0);
        Totals totals = totals(logs);
        double consumed = Math.max(0, today.generated + today.imported - today.exported);
        double selfPowered = consumed == 0 ? 0 : Math.min(100, today.generated / consumed * 100);
        double batteryLevel = Math.max(12, Math.min(98, 42 + today.exported * 7));
        double intensity = Math.max(2.8, Math.min(9.8, today.generated / Math.max(1.0, cachedCapacity) * 2.1));
        double savedToday = today.exported * cachedRate;

        ScrollView scroll = basePage();
        LinearLayout body = body(scroll);
        addHeader(body, "Today's Energy", "Soft live monitoring for your solar plant.");

        LinearLayout hero = SolarUi.card(this);
        hero.setBackground(SolarUi.verticalGradient(Color.parseColor("#F7FBF1"), Color.parseColor("#EDF6E0"), 28, this));
        hero.addView(topProfileRow());
        SolarUi.addGap(hero, 18);

        LinearLayout heroContent = new LinearLayout(this);
        heroContent.setOrientation(LinearLayout.HORIZONTAL);
        hero.addView(heroContent);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        heroContent.addView(left, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        left.addView(SolarUi.text(this, "Today's Energy", 15, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        left.addView(SolarUi.text(this, one(today.generated) + " kWh", 38, SolarUi.INK, android.graphics.Typeface.BOLD));
        left.addView(SolarUi.text(this, cachedLocation, 14, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        SolarUi.addGap(left, 20);
        left.addView(artwork(R.drawable.img_solar_home, 206, Color.argb(118, 255, 255, 255)));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(
                SolarUi.dp(this, 118), LinearLayout.LayoutParams.WRAP_CONTENT);
        rightParams.leftMargin = SolarUi.dp(this, 12);
        heroContent.addView(right, rightParams);
        right.addView(infoTile("Intensity", one(intensity), "High", Color.parseColor("#F3F8EB")));
        SolarUi.addGap(right, 10);
        right.addView(infoTile("CO2 Saved", one(today.generated * 0.704), "kg", Color.WHITE));
        SolarUi.addGap(right, 10);
        right.addView(infoTile("Savings", "Rs " + whole(savedToday), "today", Color.WHITE));
        SolarUi.addGap(right, 10);
        right.addView(SolarUi.pill(this, cachedPanelType, SolarUi.INK, Color.argb(190, 255, 255, 255)));

        body.addView(hero);
        SolarUi.addGap(body, 16);

        LinearLayout rowOne = horizontalRow();
        rowOne.addView(metricCard("Stored", one(Math.max(0, today.generated - today.exported)) + " kWh",
                "Battery reserve", SolarUi.LIME, 1f));
        rowOne.addView(metricCard("Self-powered", one(selfPowered) + "%",
                "Usage covered", SolarUi.EMERALD, 1f));
        body.addView(rowOne);

        SolarUi.addGap(body, 16);
        LinearLayout chartCard = SolarUi.card(this);
        sectionHeader(chartCard, "Stored Energy", "Today");
        SolarUi.addGap(chartCard, 6);
        chartCard.addView(SolarUi.text(this, one(today.generated + today.exported) + " kWh", 28, SolarUi.INK, android.graphics.Typeface.BOLD));
        SolarUi.addGap(chartCard, 10);
        chartCard.addView(new SparklineView(this, today.generated, today.exported),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 180)));
        SolarUi.addGap(chartCard, 12);
        chartCard.addView(segmentedEnergyBar(Math.min(100, Math.max(10, batteryLevel)), "Energy Limit", "70% target"));
        body.addView(chartCard);

        SolarUi.addGap(body, 16);
        LinearLayout impactWrap = horizontalRow();
        impactWrap.addView(impactCard(selfPowered), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout rightColumn = new LinearLayout(this);
        rightColumn.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rightColumnParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        rightColumnParams.leftMargin = SolarUi.dp(this, 8);
        impactWrap.addView(rightColumn, rightColumnParams);
        rightColumn.addView(usageWindowCard(today, consumed));
        SolarUi.addGap(rightColumn, 12);
        rightColumn.addView(flowStatusCard(today, batteryLevel));
        body.addView(impactWrap);

        SolarUi.addGap(body, 16);
        LinearLayout tips = SolarUi.card(this);
        sectionHeader(tips, "System Overview", "Usage");
        tips.addView(settingRow("Solar Production", one(today.generated) + " kWh"));
        tips.addView(settingRow("Home Consumption", one(consumed) + " kWh"));
        tips.addView(settingRow("Battery Charge", whole(batteryLevel) + "%"));
        tips.addView(settingRow("Daily Savings", "Rs " + whole(savedToday)));
        tips.addView(settingRow("Lifetime CO2", one(totals.co2) + " kg"));
        body.addView(tips);

        return scroll;
    }

    private View logPage() {
        ScrollView scroll = basePage();
        LinearLayout body = body(scroll);
        addHeader(body, "Energy Log", "Save daily readings and keep the dashboard honest.");

        LinearLayout form = SolarUi.card(this);
        sectionHeader(form, "Add Reading", today());
        SolarUi.addGap(form, 10);
        EditText dateField = inputField("yyyy-MM-dd", false);
        dateField.setText(today());
        EditText generatedField = inputField("Generated kWh", true);
        EditText importedField = inputField("Imported kWh", true);
        EditText exportedField = inputField("Exported kWh", true);
        EditText notesField = inputField("Weather / notes", false);
        form.addView(dateField);
        SolarUi.addGap(form, 10);
        form.addView(generatedField);
        SolarUi.addGap(form, 10);
        form.addView(importedField);
        SolarUi.addGap(form, 10);
        form.addView(exportedField);
        SolarUi.addGap(form, 10);
        form.addView(notesField);
        SolarUi.addGap(form, 16);
        TextView save = primaryButton("Save Reading");
        save.setOnClickListener(v -> {
            String d = dateField.getText().toString().trim();
            if (d.isEmpty()) {
                toast("Date is required");
                return;
            }
            EnergyLog log = new EnergyLog(d,
                    num(generatedField), num(importedField), num(exportedField),
                    notesField.getText().toString().trim());
            executor.execute(() -> {
                database.logDao().insert(log);
                refreshCacheAndRun(() -> select(1));
            });
            toast("Reading saved");
        });
        form.addView(save);
        body.addView(form);

        SolarUi.addGap(body, 16);
        LinearLayout listCard = SolarUi.card(this);
        sectionHeader(listCard, "Recent Readings", cachedLogs.size() + " entries");
        for (EnergyLog log : cachedLogs) {
            SolarUi.addGap(listCard, 10);
            LinearLayout item = SolarUi.softPanel(this);
            item.setBackground(SolarUi.stroked(Color.parseColor("#FCFDF9"), SolarUi.LINE, 20, this));
            item.addView(SolarUi.text(this, log.date, 13, SolarUi.MUTED, android.graphics.Typeface.BOLD));
            item.addView(SolarUi.text(this, one(log.generated) + " kWh generated", 20, SolarUi.INK, android.graphics.Typeface.BOLD));
            item.addView(SolarUi.text(this,
                    "Import " + one(log.imported) + " kWh  •  Export " + one(log.exported) + " kWh",
                    13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
            if (!log.notes.trim().isEmpty()) {
                SolarUi.addGap(item, 6);
                item.addView(SolarUi.text(this, log.notes, 13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
            }
            SolarUi.addGap(item, 8);
            TextView del = secondaryButton("Delete");
            del.setOnClickListener(v -> executor.execute(() -> {
                database.logDao().deleteById(log.id);
                refreshCacheAndRun(() -> select(1));
            }));
            item.addView(del);
            listCard.addView(item);
        }
        body.addView(listCard);
        return scroll;
    }

    private View reportPage() {
        List<EnergyLog> logs = cachedLogs;
        Totals totals = totals(logs);
        Simulation sim = simulate30(logs);

        ScrollView scroll = basePage();
        LinearLayout body = body(scroll);
        addHeader(body, "Daily Impact", "A cleaner, more visual snapshot of performance.");

        LinearLayout hero = SolarUi.card(this);
        hero.setBackground(SolarUi.verticalGradient(Color.parseColor("#F9FCF5"), Color.parseColor("#EEF5E5"), 28, this));
        sectionHeader(hero, "Self-Powered", "Today");
        SolarUi.addGap(hero, 8);
        hero.addView(new GaugeView(this, percentToday(logs)),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 220)));
        body.addView(hero);

        SolarUi.addGap(body, 16);
        LinearLayout flow = SolarUi.card(this);
        sectionHeader(flow, "Solar Production", "12:00");
        SolarUi.addGap(flow, 8);
        flow.addView(new EnergyFlowView(this, logs.isEmpty() ? 3.5 : Math.max(1.2, logs.get(0).generated / 2.0),
                logs.isEmpty() ? 3.1 : Math.max(1.0, logs.get(0).exported + 2.1),
                Math.max(25, Math.min(95, 45 + sim.exported))),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 190)));
        body.addView(flow);

        SolarUi.addGap(body, 16);
        LinearLayout statsRow = horizontalRow();
        statsRow.addView(metricCard("Generated", one(totals.generated) + " kWh", "All saved readings", SolarUi.EMERALD, 1f));
        statsRow.addView(metricCard("Saved", "Rs " + whole(totals.saved), "Estimated value", SolarUi.GOLD, 1f));
        body.addView(statsRow);

        SolarUi.addGap(body, 16);
        LinearLayout simCard = SolarUi.card(this);
        simCard.setBackground(SolarUi.verticalGradient(Color.parseColor("#1D2A27"), Color.parseColor("#283630"), 28, this));
        simCard.addView(SolarUi.text(this, "30-Day Simulation", 22, Color.WHITE, android.graphics.Typeface.BOLD));
        simCard.addView(SolarUi.text(this, sim.source, 13, Color.parseColor("#CBD8D0"), android.graphics.Typeface.NORMAL));
        SolarUi.addGap(simCard, 12);
        simCard.addView(SolarUi.text(this, one(sim.generated) + " kWh", 36, SolarUi.LIME, android.graphics.Typeface.BOLD));
        SolarUi.addGap(simCard, 14);
        simCard.addView(new MiniBarChartView(this, sim.dailyAverage),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 112)));
        SolarUi.addGap(simCard, 14);
        simCard.addView(SolarUi.pill(this, "Estimated savings Rs " + whole(sim.saved), SolarUi.INK, SolarUi.LIME));
        body.addView(simCard);

        SolarUi.addGap(body, 16);
        LinearLayout overview = SolarUi.card(this);
        sectionHeader(overview, "System Overview", "Computed");
        overview.addView(settingRow("Total Imported", one(totals.imported) + " kWh"));
        overview.addView(settingRow("Total Exported", one(totals.exported) + " kWh"));
        overview.addView(settingRow("CO2 Avoided", one(totals.co2) + " kg"));
        overview.addView(settingRow("Best Day", totals.bestDay));
        body.addView(overview);

        SolarUi.addGap(body, 16);
        TextView share = primaryButton("Share Report");
        share.setOnClickListener(v -> shareText(
                "Surya Shakti Report\n" +
                        "Generated: " + one(totals.generated) + " kWh\n" +
                        "Savings: Rs " + whole(totals.saved) + "\n" +
                        "CO2 avoided: " + one(totals.co2) + " kg"));
        body.addView(share);
        return scroll;
    }

    private View syncPage() {
        ScrollView scroll = basePage();
        LinearLayout body = body(scroll);
        addHeader(body, "Cloud Sync", "Offline-first backup and verification.");

        LinearLayout hero = SolarUi.card(this);
        hero.setBackground(SolarUi.verticalGradient(Color.parseColor("#F8FBF4"), Color.parseColor("#EEF7E6"), 28, this));
        hero.addView(SolarUi.text(this, "SQLite Sync Ready", 24, SolarUi.EMERALD, android.graphics.Typeface.BOLD));
        hero.addView(SolarUi.text(this, cachedLogs.size() + " local readings protected in surya_shakti.db",
                14, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        SolarUi.addGap(hero, 14);
        hero.addView(SolarUi.pill(this, "No conflicts found", SolarUi.INK, Color.parseColor("#DFF0CA")));
        body.addView(hero);

        SolarUi.addGap(body, 16);
        LinearLayout diag = SolarUi.card(this);
        sectionHeader(diag, "Sync Health", "Live");
        diag.addView(settingRow("Pending uploads", "0"));
        diag.addView(settingRow("Backup mode", "Manual share export"));
        diag.addView(settingRow("Plant profile", cachedPanelType));
        diag.addView(settingRow("Current site", cachedLocation));
        body.addView(diag);

        SolarUi.addGap(body, 16);
        TextView sync = primaryButton("Simulate Sync Now");
        sync.setOnClickListener(v -> toast(cachedLogs.size() + " records verified and ready"));
        body.addView(sync);

        SolarUi.addGap(body, 12);
        TextView export = secondaryButton("Export Backup Text");
        export.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            sb.append("settings,capacity,").append(cachedCapacity).append("\n");
            sb.append("settings,rate,").append(cachedRate).append("\n");
            sb.append("settings,location,").append(cachedLocation.replace(",", " ")).append("\n");
            sb.append("settings,panel_type,").append(cachedPanelType.replace(",", " ")).append("\n");
            for (EnergyLog log : cachedLogs) {
                sb.append("log,").append(log.date).append(",")
                        .append(log.generated).append(",")
                        .append(log.imported).append(",")
                        .append(log.exported).append(",")
                        .append(log.notes.replace(",", " ")).append("\n");
            }
            shareText("Surya Shakti Backup\n" + sb);
        });
        body.addView(export);
        return scroll;
    }

    private View settingsPage() {
        ScrollView scroll = basePage();
        LinearLayout body = body(scroll);
        addHeader(body, "Settings", "Fine tune the plant profile and account details.");

        LinearLayout account = SolarUi.card(this);
        account.setBackground(SolarUi.verticalGradient(Color.parseColor("#F8FBF5"), Color.parseColor("#F2F7EB"), 28, this));
        account.addView(topProfileRow());
        SolarUi.addGap(account, 14);
        account.addView(settingRow("User", prefs.getString("name", "Admin")));
        account.addView(settingRow("Email", prefs.getString("email", "admin@suryashakti.com")));
        account.addView(settingRow("Solar location", cachedLocation));
        account.addView(settingRow("Panel type", cachedPanelType));
        account.addView(settingRow("Panel capacity", one(cachedCapacity) + " kW"));
        account.addView(settingRow("Per unit rate", "Rs " + one(cachedRate)));
        account.addView(settingRow("Notifications", "Peak sun alerts enabled"));
        body.addView(account);

        SolarUi.addGap(body, 16);
        TextView edit = primaryButton("Edit Plant Settings");
        edit.setOnClickListener(v -> showSettingsDialog());
        body.addView(edit);

        SolarUi.addGap(body, 12);
        TextView logout = secondaryButton("Logout");
        logout.setOnClickListener(v -> {
            prefs.edit().putBoolean("logged_in", false).apply();
            startActivity(new Intent(this, AuthActivity.class));
            finish();
        });
        body.addView(logout);
        return scroll;
    }

    private void showSettingsDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(SolarUi.dp(this, 18), SolarUi.dp(this, 10), SolarUi.dp(this, 18), 0);
        EditText locationField = dialogInput(layout, "Solar location / city", false);
        locationField.setText(cachedLocation);
        SolarUi.addGap(layout, 10);
        EditText panelTypeField = dialogInput(layout, "Panel type", false);
        panelTypeField.setText(cachedPanelType);
        SolarUi.addGap(layout, 10);
        EditText capField = dialogInput(layout, "Panel capacity kW", true);
        capField.setText(one(cachedCapacity));
        SolarUi.addGap(layout, 10);
        EditText rateField = dialogInput(layout, "Per unit rate (Rs)", true);
        rateField.setText(one(cachedRate));

        new AlertDialog.Builder(this)
                .setTitle("Plant Settings")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String location = locationField.getText().toString().trim();
                    String panelType = panelTypeField.getText().toString().trim();
                    String cap = capField.getText().toString().trim();
                    String rate = rateField.getText().toString().trim();
                    executor.execute(() -> {
                        database.settingDao().save(new AppSetting("location",
                                location.isEmpty() ? DEFAULT_LOCATION : location));
                        database.settingDao().save(new AppSetting("panel_type",
                                panelType.isEmpty() ? DEFAULT_PANEL_TYPE : panelType));
                        database.settingDao().save(new AppSetting("capacity", cap.isEmpty() ? "5.0" : cap));
                        database.settingDao().save(new AppSetting("rate", rate.isEmpty() ? "8.0" : rate));
                        refreshCacheAndRun(() -> select(4));
                    });
                    toast("Settings saved");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private ScrollView basePage() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(SolarUi.dp(this, 18), SolarUi.dp(this, 22), SolarUi.dp(this, 18), SolarUi.dp(this, 24));
        scroll.addView(body);
        return scroll;
    }

    private LinearLayout body(ScrollView scroll) {
        return (LinearLayout) scroll.getChildAt(0);
    }

    private void addHeader(LinearLayout parent, String title, String subtitle) {
        parent.addView(SolarUi.text(this, title, 30, SolarUi.INK, android.graphics.Typeface.BOLD));
        TextView note = SolarUi.text(this, subtitle, 14, SolarUi.MUTED, android.graphics.Typeface.NORMAL);
        note.setPadding(0, SolarUi.dp(this, 4), 0, 0);
        parent.addView(note);
        SolarUi.addGap(parent, 18);
    }

    private LinearLayout topProfileRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView avatar = SolarUi.text(this, initials(), 16, SolarUi.INK, android.graphics.Typeface.BOLD);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(SolarUi.rounded(Color.WHITE, 22, this));
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(SolarUi.dp(this, 44), SolarUi.dp(this, 44));
        row.addView(avatar, avatarParams);

        TextView spacer = SolarUi.text(this, "", 1, Color.TRANSPARENT, android.graphics.Typeface.NORMAL);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1));
        row.addView(spacer);

        row.addView(iconButton("≡"));
        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(SolarUi.dp(this, 8), 1));
        row.addView(gap);
        row.addView(iconButton("◔"));
        return row;
    }

    private String initials() {
        String name = prefs.getString("name", "Admin").trim();
        if (name.isEmpty()) {
            return "A";
        }
        String[] parts = name.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.US);
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.US);
    }

    private TextView iconButton(String glyph) {
        TextView button = SolarUi.text(this, glyph, 18, SolarUi.INK, android.graphics.Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(SolarUi.rounded(Color.argb(205, 255, 255, 255), 18, this));
        button.setPadding(0, 0, 0, 0);
        SolarUi.makeTappable(button);
        button.setLayoutParams(new LinearLayout.LayoutParams(SolarUi.dp(this, 42), SolarUi.dp(this, 42)));
        return button;
    }

    private LinearLayout infoTile(String label, String value, String suffix, int fill) {
        LinearLayout tile = SolarUi.softPanel(this);
        tile.setBackground(SolarUi.stroked(fill, Color.argb(80, 210, 220, 206), 22, this));
        tile.addView(SolarUi.text(this, label, 12, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        tile.addView(SolarUi.text(this, value, 22, SolarUi.INK, android.graphics.Typeface.BOLD));
        tile.addView(SolarUi.text(this, suffix, 13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        return tile;
    }

    private LinearLayout horizontalRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        return row;
    }

    private View metricCard(String label, String value, String subtitle, int accentColor, float weight) {
        LinearLayout card = SolarUi.card(this);
        card.addView(SolarUi.text(this, label, 13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        SolarUi.addGap(card, 6);
        card.addView(SolarUi.text(this, value, 24, SolarUi.INK, android.graphics.Typeface.BOLD));
        card.addView(SolarUi.text(this, subtitle, 13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        View accent = new View(this);
        accent.setBackground(SolarUi.rounded(accentColor, 4, this));
        LinearLayout.LayoutParams accentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 6));
        accentParams.topMargin = SolarUi.dp(this, 12);
        card.addView(accent, accentParams);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        lp.rightMargin = SolarUi.dp(this, 8);
        card.setLayoutParams(lp);
        return card;
    }

    private LinearLayout impactCard(double selfPowered) {
        LinearLayout card = SolarUi.card(this);
        sectionHeader(card, "Daily Impact", "Today");
        card.addView(new GaugeView(this, selfPowered),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 220)));
        return card;
    }

    private LinearLayout usageWindowCard(EnergyLog today, double consumed) {
        LinearLayout card = SolarUi.card(this);
        sectionHeader(card, "On-Peak", "Window");
        card.addView(SolarUi.text(this, "Best use window", 14, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        card.addView(SolarUi.text(this, "10:00 - 14:00", 24, SolarUi.INK, android.graphics.Typeface.BOLD));
        card.addView(SolarUi.text(this,
                "Solar covers " + one(consumed == 0 ? 0 : Math.min(100, today.generated / consumed * 100)) + "% of active demand.",
                13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        return card;
    }

    private LinearLayout flowStatusCard(EnergyLog today, double batteryLevel) {
        LinearLayout card = SolarUi.card(this);
        sectionHeader(card, "Battery", whole(batteryLevel) + "%");
        card.addView(SolarUi.text(this, "Home load " + one(Math.max(1.1, today.generated - today.exported / 2.0)) + " kW",
                14, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        SolarUi.addGap(card, 12);
        card.addView(segmentedEnergyBar(batteryLevel, "Reserve", "Adaptive limit"));
        return card;
    }

    private LinearLayout segmentedEnergyBar(double percent, String label, String trailing) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        TextView left = SolarUi.text(this, label, 13, SolarUi.INK, android.graphics.Typeface.BOLD);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        head.addView(left);
        head.addView(SolarUi.text(this, trailing, 13, SolarUi.MUTED, android.graphics.Typeface.NORMAL));
        wrap.addView(head);
        SolarUi.addGap(wrap, 10);

        LinearLayout bars = new LinearLayout(this);
        bars.setOrientation(LinearLayout.HORIZONTAL);
        int active = (int) Math.round(percent / 10.0);
        for (int i = 0; i < 10; i++) {
            View bar = new View(this);
            int color = i < active ? SolarUi.LIME : Color.parseColor("#DFE4DB");
            bar.setBackground(SolarUi.rounded(color, 5, this));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, SolarUi.dp(this, 18), 1);
            if (i > 0) {
                lp.leftMargin = SolarUi.dp(this, 5);
            }
            bars.addView(bar, lp);
        }
        wrap.addView(bars);
        return wrap;
    }

    private void sectionHeader(LinearLayout parent, String title, String trailing) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView left = SolarUi.text(this, title, 18, SolarUi.INK, android.graphics.Typeface.BOLD);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row.addView(left);
        row.addView(SolarUi.pill(this, trailing, SolarUi.MUTED, Color.parseColor("#F4F6EF")));
        parent.addView(row);
    }

    private View settingRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, SolarUi.dp(this, 14), 0, SolarUi.dp(this, 14));
        TextView left = SolarUi.text(this, label, 14, SolarUi.MUTED, android.graphics.Typeface.NORMAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row.addView(left);
        row.addView(SolarUi.text(this, value, 15, SolarUi.INK, android.graphics.Typeface.BOLD));
        return row;
    }

    private ImageView artwork(int resId, int heightDp, int bgColor) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(resId);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setAdjustViewBounds(true);
        iv.setPadding(SolarUi.dp(this, 8), SolarUi.dp(this, 8), SolarUi.dp(this, 8), SolarUi.dp(this, 8));
        iv.setBackground(SolarUi.rounded(bgColor, 28, this));
        iv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, heightDp)));
        return iv;
    }

    private EditText inputField(String hint, boolean decimal) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(SolarUi.INK);
        e.setHintTextColor(Color.parseColor("#8B968D"));
        e.setPadding(SolarUi.dp(this, 16), 0, SolarUi.dp(this, 16), 0);
        e.setBackground(SolarUi.stroked(Color.parseColor("#FCFDF9"), SolarUi.LINE, 20, this));
        if (decimal) {
            e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        }
        e.setMinHeight(SolarUi.dp(this, 54));
        return e;
    }

    private EditText dialogInput(LinearLayout parent, String hint, boolean decimal) {
        EditText e = inputField(hint, decimal);
        parent.addView(e, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, SolarUi.dp(this, 54)));
        return e;
    }

    private TextView primaryButton(String label) {
        TextView button = SolarUi.text(this, label, 16, SolarUi.INK, android.graphics.Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, SolarUi.dp(this, 16), 0, SolarUi.dp(this, 16));
        button.setBackground(SolarUi.horizontalGradient(Color.parseColor("#D3F09A"), Color.parseColor("#B7E36C"), 30, this));
        SolarUi.makeTappable(button);
        return button;
    }

    private TextView secondaryButton(String label) {
        TextView button = SolarUi.text(this, label, 16, SolarUi.EMERALD, android.graphics.Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, SolarUi.dp(this, 15), 0, SolarUi.dp(this, 15));
        button.setBackground(SolarUi.stroked(Color.WHITE, Color.parseColor("#DDE5D7"), 30, this));
        SolarUi.makeTappable(button);
        return button;
    }

    private void shareText(String text) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(i, "Share"));
    }

    private void toast(String msg) {
        runOnUiThread(() -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
    }

    private Totals totals(List<EnergyLog> logs) {
        Totals t = new Totals();
        double best = -1;
        for (EnergyLog log : logs) {
            t.generated += log.generated;
            t.imported += log.imported;
            t.exported += log.exported;
            if (log.generated > best) {
                best = log.generated;
                t.bestDay = log.date + " (" + one(log.generated) + " kWh)";
            }
        }
        t.saved = t.generated * cachedRate;
        t.co2 = t.generated * 0.704;
        if (t.bestDay == null) {
            t.bestDay = "No data";
        }
        return t;
    }

    private Simulation simulate30(List<EnergyLog> logs) {
        Simulation s = new Simulation();
        int days = Math.min(30, logs.size());
        double capacity = Math.max(1, cachedCapacity);
        if (days == 0) {
            s.dailyAverage = capacity * 4.2;
            s.generated = s.dailyAverage * 30;
            s.imported = capacity * 0.45 * 30;
            s.exported = s.generated * 0.36;
            s.source = "Using panel capacity until more readings are saved.";
        } else {
            for (int i = 0; i < days; i++) {
                EnergyLog log = logs.get(i);
                s.generated += log.generated;
                s.imported += log.imported;
                s.exported += log.exported;
            }
            s.dailyAverage = s.generated / days;
            double scale = 30.0 / days;
            s.generated *= scale;
            s.imported *= scale;
            s.exported *= scale;
            s.source = "Projected from your latest " + days + " reading" + (days == 1 ? "." : "s.");
        }
        s.saved = s.generated * cachedRate;
        s.co2 = s.generated * 0.704;
        return s;
    }

    private double percentToday(List<EnergyLog> logs) {
        if (logs.isEmpty()) {
            return 50;
        }
        EnergyLog today = logs.get(0);
        double consumed = Math.max(0.1, today.generated + today.imported - today.exported);
        return Math.min(100, today.generated / consumed * 100);
    }

    private EnergyLog emptyLog() {
        return new EnergyLog(today(), 0, 0, 0, "No entry yet");
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private String one(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    private String whole(double value) {
        return String.format(Locale.US, "%.0f", value);
    }

    private double num(EditText edit) {
        return parseDouble(edit.getText().toString(), 0);
    }

    private double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value == null ? "" : value.trim());
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private String defaultIfEmpty(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private static class Totals {
        double generated;
        double imported;
        double exported;
        double saved;
        double co2;
        String bestDay;
    }

    private static class Simulation {
        double dailyAverage;
        double generated;
        double imported;
        double exported;
        double saved;
        double co2;
        String source;
    }

    private static class SparklineView extends View {
        private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] values;

        SparklineView(Activity context, double generated, double exported) {
            super(context);
            values = new float[]{
                    4.2f, 4.0f, 4.8f, 7.1f,
                    (float) Math.max(6.0, generated), 5.9f, 7.8f,
                    (float) Math.max(6.3, generated + exported / 2.0), 6.5f
            };
            gridPaint.setColor(Color.parseColor("#E6ECE2"));
            gridPaint.setStrokeWidth(SolarUi.dp(context, 1));
            linePaint.setColor(Color.parseColor("#9BDE58"));
            linePaint.setStrokeWidth(SolarUi.dp(context, 2));
            linePaint.setStyle(Paint.Style.STROKE);
            fillPaint.setColor(Color.parseColor("#339BDE58"));
            pointPaint.setColor(Color.parseColor("#8BD63C"));
            labelPaint.setColor(Color.parseColor("#8A958B"));
            labelPaint.setTextSize(SolarUi.dp(context, 10));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            float left = SolarUi.dp(getContext(), 12);
            float top = SolarUi.dp(getContext(), 16);
            float right = width - SolarUi.dp(getContext(), 12);
            float bottom = height - SolarUi.dp(getContext(), 28);
            float chartHeight = bottom - top;
            float chartWidth = right - left;

            for (int i = 0; i < 5; i++) {
                float y = top + (chartHeight / 4f) * i;
                canvas.drawLine(left, y, right, y, gridPaint);
            }

            float max = 0;
            for (float value : values) {
                if (value > max) {
                    max = value;
                }
            }

            Path line = new Path();
            Path fill = new Path();
            for (int i = 0; i < values.length; i++) {
                float x = left + (chartWidth / (values.length - 1)) * i;
                float y = bottom - (values[i] / max) * chartHeight;
                if (i == 0) {
                    line.moveTo(x, y);
                    fill.moveTo(x, bottom);
                    fill.lineTo(x, y);
                } else {
                    line.lineTo(x, y);
                    fill.lineTo(x, y);
                }
            }
            fill.lineTo(right, bottom);
            fill.close();
            canvas.drawPath(fill, fillPaint);
            canvas.drawPath(line, linePaint);

            int focus = Math.min(values.length - 1, 4);
            float fx = left + (chartWidth / (values.length - 1)) * focus;
            float fy = bottom - (values[focus] / max) * chartHeight;
            canvas.drawCircle(fx, fy, SolarUi.dp(getContext(), 5), pointPaint);
            canvas.drawText("8 AM", fx - SolarUi.dp(getContext(), 18), bottom + SolarUi.dp(getContext(), 18), labelPaint);
            canvas.drawText("10 AM", right - SolarUi.dp(getContext(), 28), bottom + SolarUi.dp(getContext(), 18), labelPaint);
        }
    }

    private static class GaugeView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint smallPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final double percent;

        GaugeView(Activity context, double percent) {
            super(context);
            this.percent = percent;
            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeCap(Paint.Cap.ROUND);
            trackPaint.setStrokeWidth(SolarUi.dp(context, 8));
            trackPaint.setColor(Color.parseColor("#DDE2DA"));
            valuePaint.setStyle(Paint.Style.STROKE);
            valuePaint.setStrokeCap(Paint.Cap.ROUND);
            valuePaint.setStrokeWidth(SolarUi.dp(context, 8));
            valuePaint.setColor(Color.parseColor("#9BDE58"));
            textPaint.setColor(SolarUi.INK);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(SolarUi.dp(context, 24));
            smallPaint.setColor(Color.parseColor("#8A958B"));
            smallPaint.setTextAlign(Paint.Align.CENTER);
            smallPaint.setTextSize(SolarUi.dp(context, 12));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float pad = SolarUi.dp(getContext(), 18);
            RectF rect = new RectF(pad, pad, getWidth() - pad, getHeight() - pad / 2f);
            canvas.drawArc(rect, 180, 180, false, trackPaint);
            canvas.drawArc(rect, 180, (float) (180 * (percent / 100f)), false, valuePaint);
            float cx = getWidth() / 2f;
            float cy = getHeight() * 0.72f;
            canvas.drawText("Self-Sustained", cx, cy - SolarUi.dp(getContext(), 24), smallPaint);
            canvas.drawText(String.format(Locale.US, "%.0f%%", percent), cx, cy, textPaint);
            canvas.drawText("Self-Powered " + String.format(Locale.US, "%.0f%%", Math.min(99, percent + 18)),
                    getWidth() * 0.25f, getHeight() - SolarUi.dp(getContext(), 18), smallPaint);
            canvas.drawText("Grid Dependence " + String.format(Locale.US, "%.0f%%", Math.max(1, 100 - percent)),
                    getWidth() * 0.75f, getHeight() - SolarUi.dp(getContext(), 18), smallPaint);
        }
    }

    private static class MiniBarChartView extends View {
        private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint idlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final double average;

        MiniBarChartView(Activity context, double average) {
            super(context);
            this.average = average;
            activePaint.setColor(Color.parseColor("#9BDE58"));
            idlePaint.setColor(Color.parseColor("#5AE6ECE2"));
            activePaint.setStrokeWidth(SolarUi.dp(context, 5));
            idlePaint.setStrokeWidth(SolarUi.dp(context, 5));
            activePaint.setStrokeCap(Paint.Cap.ROUND);
            idlePaint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            int bars = 18;
            for (int i = 0; i < bars; i++) {
                float x = SolarUi.dp(getContext(), 10) + i * ((width - SolarUi.dp(getContext(), 20)) / (bars - 1f));
                float baseHeight = (float) (20 + ((i * 17) % 55) + average * 1.2);
                float y = Math.max(SolarUi.dp(getContext(), 18), height - baseHeight);
                canvas.drawLine(x, height - SolarUi.dp(getContext(), 10), x, y, i % 3 == 0 ? activePaint : idlePaint);
            }
        }
    }

    private static class EnergyFlowView extends View {
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final double home;
        private final double battery;
        private final double batteryLevel;

        EnergyFlowView(Activity context, double home, double battery, double batteryLevel) {
            super(context);
            this.home = home;
            this.battery = battery;
            this.batteryLevel = batteryLevel;
            linePaint.setColor(Color.parseColor("#9BDE58"));
            linePaint.setStrokeWidth(SolarUi.dp(context, 2));
            linePaint.setStyle(Paint.Style.STROKE);
            circlePaint.setColor(Color.WHITE);
            circlePaint.setStyle(Paint.Style.FILL);
            accentPaint.setColor(Color.parseColor("#9BDE58"));
            accentPaint.setStyle(Paint.Style.STROKE);
            accentPaint.setStrokeWidth(SolarUi.dp(context, 2));
            textPaint.setColor(SolarUi.INK);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(SolarUi.dp(context, 11));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float sunX = w / 2f;
            float sunY = SolarUi.dp(getContext(), 26);
            float homeX = w * 0.28f;
            float midX = w * 0.52f;
            float batteryX = w * 0.78f;
            float nodeY = h * 0.68f;
            float r = SolarUi.dp(getContext(), 26);

            canvas.drawCircle(sunX, sunY, SolarUi.dp(getContext(), 10), accentPaint);
            canvas.drawPath(path(sunX, sunY + 10, homeX, nodeY - r), linePaint);
            canvas.drawPath(path(sunX, sunY + 10, midX, nodeY - r), linePaint);
            canvas.drawPath(path(sunX, sunY + 10, batteryX, nodeY - r), linePaint);
            canvas.drawPath(path(homeX, nodeY + r, midX, h - SolarUi.dp(getContext(), 20)), linePaint);
            canvas.drawPath(path(midX, h - SolarUi.dp(getContext(), 20), batteryX, nodeY + r), linePaint);

            drawNode(canvas, homeX, nodeY, r, "Home", one(home) + " kW");
            drawNode(canvas, midX, nodeY, r, "Battery", one(battery) + " kW");
            drawNode(canvas, batteryX, nodeY, r, "Battery", String.format(Locale.US, "%.0f%%", batteryLevel));
        }

        private Path path(float sx, float sy, float ex, float ey) {
            Path path = new Path();
            path.moveTo(sx, sy);
            path.cubicTo(sx, (sy + ey) / 2f, ex, (sy + ey) / 2f, ex, ey);
            return path;
        }

        private void drawNode(Canvas canvas, float x, float y, float radius, String label, String value) {
            canvas.drawCircle(x, y, radius, circlePaint);
            canvas.drawCircle(x, y, radius, accentPaint);
            canvas.drawText(label, x, y - SolarUi.dp(getContext(), 2), textPaint);
            canvas.drawText(value, x, y + SolarUi.dp(getContext(), 14), textPaint);
        }

        private String one(double value) {
            return String.format(Locale.US, "%.1f", value);
        }
    }
}
