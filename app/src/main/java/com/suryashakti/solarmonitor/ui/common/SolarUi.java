package com.suryashakti.solarmonitor.ui.common;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class SolarUi {
    public static final int LIME = Color.rgb(164, 232, 91);
    public static final int MINT = Color.rgb(224, 245, 211);
    public static final int GREEN = Color.rgb(88, 176, 72);
    public static final int EMERALD = Color.rgb(42, 148, 97);
    public static final int GOLD = Color.rgb(233, 186, 88);
    public static final int ORANGE = Color.rgb(232, 132, 83);
    public static final int INK = Color.rgb(25, 37, 34);
    public static final int MUTED = Color.rgb(123, 132, 124);
    public static final int CLOUD = Color.rgb(245, 248, 241);
    public static final int SURFACE = Color.rgb(253, 253, 250);
    public static final int LINE = Color.rgb(231, 236, 225);
    public static final int SHADOW = Color.argb(26, 117, 137, 116);

    private SolarUi() {
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static TextView text(Context context, String value, int sp, int color, int style) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(Typeface.SANS_SERIF, style);
        view.setIncludeFontPadding(false);
        return view;
    }

    public static void makeTappable(View view) {
        view.setClickable(true);
        view.setFocusable(true);
        view.setMinimumHeight(dp(view.getContext(), 48));
        TypedValue outValue = new TypedValue();
        view.getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        view.setForeground(view.getContext().getDrawable(outValue.resourceId));
    }

    public static GradientDrawable rounded(int color, int radiusDp, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    public static GradientDrawable verticalGradient(int topColor, int bottomColor, int radiusDp, Context context) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{topColor, bottomColor});
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    public static GradientDrawable horizontalGradient(int leftColor, int rightColor, int radiusDp, Context context) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{leftColor, rightColor});
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    public static GradientDrawable stroked(int color, int strokeColor, int radiusDp, Context context) {
        GradientDrawable drawable = rounded(color, radiusDp, context);
        drawable.setStroke(dp(context, 1), strokeColor);
        return drawable;
    }

    public static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 20), dp(context, 20), dp(context, 20), dp(context, 20));
        card.setBackground(stroked(SURFACE, LINE, 28, context));
        card.setElevation(dp(context, 4));
        return card;
    }

    public static LinearLayout softPanel(Context context) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(context, 14), dp(context, 14), dp(context, 14), dp(context, 14));
        panel.setBackground(stroked(Color.argb(214, 255, 255, 255), Color.argb(88, 255, 255, 255), 24, context));
        panel.setElevation(dp(context, 1));
        return panel;
    }

    public static TextView pill(Context context, String label, int textColor, int fillColor) {
        TextView pill = text(context, label, 13, textColor, Typeface.BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
        pill.setBackground(rounded(fillColor, 24, context));
        return pill;
    }

    public static TextView outlinePill(Context context, String label, int color) {
        TextView pill = text(context, label, 13, color, Typeface.BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
        pill.setBackground(stroked(Color.WHITE, color, 24, context));
        return pill;
    }

    public static void addGap(LinearLayout parent, int dp) {
        View gap = new View(parent.getContext());
        parent.addView(gap, new LinearLayout.LayoutParams(1, dp(parent.getContext(), dp)));
    }
}
