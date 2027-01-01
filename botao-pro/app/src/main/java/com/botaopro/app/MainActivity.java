package com.botaopro.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import android.app.Activity;

public class MainActivity extends Activity {

    public static final String PREFS = "botao_pro_prefs";
    public static final String KEY_COLOR = "accent_color";
    public static final String KEY_ACTIVE = "button_active";

    private static final int[] THEME_COLORS = {
            0xFFE30613, 0xFFD64533, 0xFFD6336C, 0xFF9333B8, 0xFF6C3FB8, 0xFF2F4FB2,
            0xFF1B6FA8, 0xFF14919B, 0xFF12836F, 0xFF1E9E4A, 0xFF6FA81C, 0xFFA8A11C
    };

    private SharedPreferences prefs;
    private Switch switchActivate;
    private BigButtonView bigButton;
    private TextView statusText;
    private Button permissionButton;
    private GridLayout colorGrid;
    private int accentColor;
    private boolean updatingSwitch = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        accentColor = prefs.getInt(KEY_COLOR, THEME_COLORS[0]);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean canOverlay = Settings.canDrawOverlays(this);
        permissionButton.setVisibility(canOverlay ? View.GONE : View.VISIBLE);
        boolean active = prefs.getBoolean(KEY_ACTIVE, false) && canOverlay;
        if (prefs.getBoolean(KEY_ACTIVE, false) && !canOverlay) {
            prefs.edit().putBoolean(KEY_ACTIVE, false).apply();
        }
        refreshActivationUi(active);
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(24));
        scroll.addView(root);

        // ---------- Cabeçalho ----------
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View logo = new KunaiLogoView(this);
        GradientDrawable logoBg = rounded(0xFFE30613, 14);
        logo.setBackground(logoBg);
        header.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));

        TextView title = new TextView(this);
        title.setText("PR");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setPadding(dp(10), 0, 0, 0);
        header.addView(title);

        View spacer = new View(this);
        header.addView(spacer, new LinearLayout.LayoutParams(
                0, 1, 1f));

        TextView menuButton = new TextView(this);
        menuButton.setText("•••");
        menuButton.setTextColor(Color.BLACK);
        menuButton.setTextSize(18);
        menuButton.setGravity(Gravity.CENTER);
        GradientDrawable menuBg = new GradientDrawable();
        menuBg.setShape(GradientDrawable.OVAL);
        menuBg.setColor(Color.WHITE);
        menuButton.setBackground(menuBg);
        menuButton.setOnClickListener(v ->
                startActivity(new Intent(this, PremiumActivity.class)));
        header.addView(menuButton, new LinearLayout.LayoutParams(dp(46), dp(46)));

        // ---------- Banner ----------
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(14), dp(8), dp(10), dp(8));
        banner.setBackground(rounded(Color.WHITE, 6));
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        bannerLp.topMargin = dp(16);
        root.addView(banner, bannerLp);

        TextView bannerSmall = new TextView(this);
        bannerSmall.setText("Bônus de\nboas-vindas");
        bannerSmall.setTextColor(0xFF333333);
        bannerSmall.setTextSize(11);
        banner.addView(bannerSmall);

        TextView bannerValue = new TextView(this);
        bannerValue.setText(" R$ 28,00 ");
        bannerValue.setTextColor(0xFF0E9F4E);
        bannerValue.setTextSize(24);
        bannerValue.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        banner.addView(bannerValue);

        View bannerSpacer = new View(this);
        banner.addView(bannerSpacer, new LinearLayout.LayoutParams(0, 1, 1f));

        TextView bannerCta = new TextView(this);
        bannerCta.setText("Resgatar");
        bannerCta.setTextColor(Color.WHITE);
        bannerCta.setTextSize(13);
        bannerCta.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        bannerCta.setPadding(dp(16), dp(7), dp(16), dp(7));
        GradientDrawable ctaBg = rounded(0xFFF57C00, 20);
        bannerCta.setBackground(ctaBg);
        bannerCta.setOnClickListener(v -> toast("Banner demonstrativo — sem anúncios neste APK."));
        banner.addView(bannerCta);

        // ---------- Linha informativa ----------
        LinearLayout infoRow = new LinearLayout(this);
        infoRow.setOrientation(LinearLayout.HORIZONTAL);
        infoRow.setGravity(Gravity.CENTER_VERTICAL);
        infoRow.setPadding(0, dp(18), 0, 0);
        root.addView(infoRow);

        TextView badge = new TextView(this);
        badge.setText("!");
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(14);
        badge.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(0xFFE30613);
        badge.setBackground(badgeBg);
        infoRow.addView(badge, new LinearLayout.LayoutParams(dp(24), dp(24)));

        TextView infoText = new TextView(this);
        infoText.setText("  Este é um app FREE do Botão PRO — todas as ferramentas liberadas.");
        infoText.setTextColor(Color.WHITE);
        infoText.setTextSize(13);
        infoRow.addView(infoText, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---------- Ativar ----------
        LinearLayout activateRow = new LinearLayout(this);
        activateRow.setOrientation(LinearLayout.HORIZONTAL);
        activateRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams activateLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        activateLp.topMargin = dp(26);
        root.addView(activateRow, activateLp);

        TextView downloadIcon = new TextView(this);
        downloadIcon.setText("↓");
        downloadIcon.setTextColor(Color.WHITE);
        downloadIcon.setTextSize(18);
        downloadIcon.setGravity(Gravity.CENTER);
        downloadIcon.setBackground(rounded(0xFF2A2A2E, 10));
        activateRow.addView(downloadIcon, new LinearLayout.LayoutParams(dp(36), dp(36)));

        TextView activateLabel = new TextView(this);
        activateLabel.setText("  Tap here to activate");
        activateLabel.setTextColor(Color.WHITE);
        activateLabel.setTextSize(17);
        activateLabel.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        activateRow.addView(activateLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        switchActivate = new Switch(this);
        switchActivate.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (updatingSwitch) return;
            setActivated(isChecked);
        });
        activateRow.addView(switchActivate);

        // ---------- Botão grande ----------
        bigButton = new BigButtonView(this);
        bigButton.setAccent(accentColor);
        LinearLayout bigWrap = new LinearLayout(this);
        bigWrap.setOrientation(LinearLayout.HORIZONTAL);
        bigWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams bigLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(230));
        bigLp.topMargin = dp(18);
        bigWrap.addView(bigButton, new LinearLayout.LayoutParams(dp(220), dp(220)));
        bigButton.setOnClickListener(v -> {
            boolean target = !prefs.getBoolean(KEY_ACTIVE, false);
            setActivated(target);
        });
        root.addView(bigWrap, bigLp);

        statusText = new TextView(this);
        statusText.setTextColor(0xFF9A9A9E);
        statusText.setTextSize(13);
        statusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(6);
        root.addView(statusText, statusLp);

        // ---------- Botão de permissão ----------
        permissionButton = new Button(this);
        permissionButton.setText("Permitir exibição sobre outros apps");
        permissionButton.setTextColor(Color.WHITE);
        permissionButton.setAllCaps(false);
        permissionButton.setTextSize(15);
        permissionButton.setBackground(rounded(0xFFE30613, 14));
        permissionButton.setOnClickListener(v -> requestOverlayPermission());
        LinearLayout.LayoutParams permLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        permLp.topMargin = dp(18);
        root.addView(permissionButton, permLp);

        // ---------- Premium ----------
        Button premiumButton = new Button(this);
        premiumButton.setText("👑  Ver ferramentas Premium");
        premiumButton.setTextColor(Color.WHITE);
        premiumButton.setAllCaps(false);
        premiumButton.setTextSize(15);
        GradientDrawable premiumBg = rounded(0xFF1A1A1E, 14);
        premiumBg.setStroke(dp(1), 0xFFE30613);
        premiumButton.setBackground(premiumBg);
        premiumButton.setOnClickListener(v ->
                startActivity(new Intent(this, PremiumActivity.class)));
        LinearLayout.LayoutParams premiumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        premiumLp.topMargin = dp(12);
        root.addView(premiumButton, premiumLp);

        // ---------- Color theme ----------
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(18));
        card.setBackground(rounded(0xFF101014, 20));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(20);
        root.addView(card, cardLp);

        LinearLayout cardHeader = new LinearLayout(this);
        cardHeader.setOrientation(LinearLayout.HORIZONTAL);
        cardHeader.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(cardHeader);

        TextView palette = new TextView(this);
        palette.setText("🎨");
        palette.setGravity(Gravity.CENTER);
        palette.setBackground(rounded(0xFF2A2A2E, 10));
        cardHeader.addView(palette, new LinearLayout.LayoutParams(dp(38), dp(38)));

        TextView cardTitle = new TextView(this);
        cardTitle.setText("  Color theme");
        cardTitle.setTextColor(Color.WHITE);
        cardTitle.setTextSize(17);
        cardTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        cardHeader.addView(cardTitle);

        colorGrid = new GridLayout(this);
        colorGrid.setColumnCount(6);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gridLp.topMargin = dp(16);
        card.addView(colorGrid, gridLp);
        buildColorGrid();

        TextView footer = new TextView(this);
        footer.setText("Sem anúncios e sem assinatura: neste APK todas as ferramentas já vêm liberadas.");
        footer.setTextColor(0xFF7A7A7E);
        footer.setTextSize(12);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = dp(18);
        root.addView(footer, footerLp);

        setContentView(scroll);
    }

    private void buildColorGrid() {
        colorGrid.removeAllViews();
        int size = dp(44);
        int gap = dp(8);
        for (int color : THEME_COLORS) {
            View swatch = new View(this);
            applySwatchStyle(swatch, color, color == accentColor);
            swatch.setOnClickListener(v -> selectColor(color));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = size;
            lp.height = size;
            lp.setMargins(gap, gap, gap, gap);
            colorGrid.addView(swatch, lp);
        }
    }

    private void applySwatchStyle(View view, int color, boolean selected) {
        GradientDrawable bg = rounded(color, 12);
        if (selected) {
            bg.setStroke(dp(3), Color.WHITE);
        }
        view.setBackground(bg);
    }

    private void selectColor(int color) {
        accentColor = color;
        prefs.edit().putInt(KEY_COLOR, color).apply();
        bigButton.setAccent(color);
        buildColorGrid();
        // Atualiza o botão flutuante somente se ele estiver ativo
        if (prefs.getBoolean(KEY_ACTIVE, false)) {
            Intent intent = new Intent(this, FloatingButtonService.class);
            intent.setAction(FloatingButtonService.ACTION_UPDATE_COLOR);
            intent.putExtra(FloatingButtonService.EXTRA_COLOR, color);
            startServiceCompat(intent);
        }
    }

    private void startServiceCompat(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void setActivated(boolean on) {
        if (on) {
            if (!Settings.canDrawOverlays(this)) {
                refreshActivationUi(false);
                permissionButton.setVisibility(View.VISIBLE);
                toast("Primeiro permita a exibição sobre outros apps.");
                requestOverlayPermission();
                return;
            }
            Intent intent = new Intent(this, FloatingButtonService.class);
            intent.setAction(FloatingButtonService.ACTION_START);
            intent.putExtra(FloatingButtonService.EXTRA_COLOR, accentColor);
            startServiceCompat(intent);
            prefs.edit().putBoolean(KEY_ACTIVE, true).apply();
            refreshActivationUi(true);
            toast("Botão ativado — arraste ele sobre outros apps.");
        } else {
            stopService(new Intent(this, FloatingButtonService.class));
            prefs.edit().putBoolean(KEY_ACTIVE, false).apply();
            refreshActivationUi(false);
        }
    }

    private void refreshActivationUi(boolean active) {
        updatingSwitch = true;
        switchActivate.setChecked(active);
        updatingSwitch = false;
        bigButton.setActive(active);
        statusText.setText(active
                ? "Botão ativado — arraste sobre outros apps e toque para pulsar"
                : "Botão desativado");
        statusText.setTextColor(active ? 0xFF4ADE80 : 0xFF9A9A9E);
    }

    private void requestOverlayPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    /** Kunai branca dentro do círculo, igual ao ícone das capturas. */
    static class KunaiLogoView extends View {
        KunaiLogoView(android.content.Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float scale = Math.min(getWidth(), getHeight()) / 108f;
            canvas.save();
            canvas.translate(cx, cy);
            canvas.rotate(45);
            canvas.scale(scale, scale);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(0xFFE30613);
            paint.setStrokeWidth(4f);
            canvas.drawCircle(0, 0, 24, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            Path blade = new Path();
            blade.moveTo(0, -10);
            blade.lineTo(9, 4);
            blade.lineTo(0, 34);
            blade.lineTo(-9, 4);
            blade.close();
            canvas.drawPath(blade, paint);
            canvas.drawRect(-3, -26, 3, 16, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.6f);
            canvas.drawCircle(0, -30, 4.5f, paint);
            canvas.restore();
        }
    }

    /** Botão circular grande da tela principal. */
    static class BigButtonView extends View {
        private int accent = 0xFFE30613;
        private boolean active = false;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BigButtonView(android.content.Context context) {
            super(context);
        }

        void setAccent(int color) {
            accent = color;
            invalidate();
        }

        void setActive(boolean value) {
            active = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(getWidth(), getHeight()) / 2f - 6f;

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(7f);
            paint.setColor(accent);
            canvas.drawCircle(cx, cy, radius, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(active ? 0xFF2A1215 : 0xFF1B1B1F);
            canvas.drawCircle(cx, cy, radius - 14f, paint);

            // Kunai branca ao centro
            canvas.save();
            canvas.translate(cx, cy);
            float s = radius / 110f;
            canvas.scale(s, s);
            paint.setColor(Color.WHITE);
            Path blade = new Path();
            blade.moveTo(0, -8);
            blade.lineTo(15, 12);
            blade.lineTo(0, 62);
            blade.lineTo(-15, 12);
            blade.close();
            canvas.drawPath(blade, paint);
            canvas.drawRect(-4, -44, 4, 26, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4.5f);
            canvas.drawCircle(0, -52, 8, paint);
            canvas.restore();
        }
    }
}
