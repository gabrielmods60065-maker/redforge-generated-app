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
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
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
    public static final String KEY_HT_X = "head_trick_x";
    public static final String KEY_HT_Y = "head_trick_y";
    public static final String KEY_HT_DURATION = "head_trick_duration_ms";
    public static final String KEY_HT_REPEAT = "head_trick_repeat";
    public static final String KEY_CAPA_ENABLED = "capa_enabled";
    public static final String KEY_CAPA_HEIGHT = "capa_height_px";
    public static final String KEY_CAPA_DURATION = "capa_duration_ms";
    public static final String KEY_CAPA_END_X = "capa_end_x";
    public static final String KEY_CAPA_END_Y = "capa_end_y";
    public static final String KEY_BUTTON_SIZE_DP = "button_size_dp";
    public static final String KEY_BUTTON_LOCKED = "button_locked";
    public static final String KEY_AUTO_TAP_ENABLED = "auto_tap_enabled";
    public static final String KEY_OPACITY = "button_opacity";
    public static final int DEFAULT_BUTTON_SIZE_DP = 76;
    public static final int MIN_BUTTON_SIZE_DP = 40;
    public static final int MAX_BUTTON_SIZE_DP = 150;
    public static final int DEFAULT_OPACITY = 100;
    public static final int MIN_OPACITY = 10;
    public static final int MAX_OPACITY = 100;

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
    private TextView shizukuStatusText;
    private TextView headTrickInfoText;
    private Switch capaSwitch;
    private SeekBar buttonSizeBar;
    private TextView buttonSizeValue;
    private SeekBar opacityBar;
    private TextView opacityValue;
    private Switch lockSwitch;
    private final ShizukuHelper.Listener SHIZUKU_LISTENER = (status, message) ->
            runOnUiThread(() -> refreshShizukuUi(status));
    // Sincroniza tamanho/trava/toque automático quando mudam pelo painel flutuante,
    // mesmo com esta tela em primeiro plano. Guarda contra loops de atualização.
    private boolean syncingFromPrefs = false;
    private final SharedPreferences.OnSharedPreferenceChangeListener PREFS_LISTENER =
            (sharedPreferences, key) -> {
                if (syncingFromPrefs || key == null) return;
                if (KEY_BUTTON_SIZE_DP.equals(key) || KEY_BUTTON_LOCKED.equals(key)
                        || KEY_AUTO_TAP_ENABLED.equals(key) || KEY_OPACITY.equals(key)) {
                    runOnUiThread(() -> {
                        syncingFromPrefs = true;
                        try {
                            refreshButtonControls();
                            refreshHeadTrickInfo();
                        } finally {
                            syncingFromPrefs = false;
                        }
                    });
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        accentColor = prefs.getInt(KEY_COLOR, THEME_COLORS[0]);
        buildUi();
        ShizukuHelper.init(SHIZUKU_LISTENER);
        prefs.registerOnSharedPreferenceChangeListener(PREFS_LISTENER);
    }

    @Override
    protected void onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(PREFS_LISTENER);
        ShizukuHelper.release();
        super.onDestroy();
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
        ShizukuHelper.refreshStatus(this);
        refreshHeadTrickInfo();
        refreshButtonControls();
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
        activateLabel.setText("  Ativar Botão Flutuante");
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

        // ---------- Shizuku + Head Trick ----------
        LinearLayout shizukuCard = new LinearLayout(this);
        shizukuCard.setOrientation(LinearLayout.VERTICAL);
        shizukuCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        shizukuCard.setBackground(rounded(0xFF101014, 20));
        LinearLayout.LayoutParams shizukuLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shizukuLp.topMargin = dp(20);
        root.addView(shizukuCard, shizukuLp);

        LinearLayout shizukuHeader = new LinearLayout(this);
        shizukuHeader.setOrientation(LinearLayout.HORIZONTAL);
        shizukuHeader.setGravity(Gravity.CENTER_VERTICAL);
        shizukuCard.addView(shizukuHeader);

        TextView shizukuIcon = new TextView(this);
        shizukuIcon.setText("⚡");
        shizukuIcon.setGravity(Gravity.CENTER);
        shizukuIcon.setBackground(rounded(0xFF2A2A2E, 10));
        shizukuHeader.addView(shizukuIcon, new LinearLayout.LayoutParams(dp(38), dp(38)));

        TextView shizukuTitle = new TextView(this);
        shizukuTitle.setText("  Shizuku · Head Trick");
        shizukuTitle.setTextColor(Color.WHITE);
        shizukuTitle.setTextSize(17);
        shizukuTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        shizukuHeader.addView(shizukuTitle);

        shizukuStatusText = new TextView(this);
        shizukuStatusText.setText("Verificando Shizuku…");
        shizukuStatusText.setTextColor(0xFF9A9A9E);
        shizukuStatusText.setTextSize(14);
        shizukuStatusText.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams shizukuStatusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shizukuStatusLp.topMargin = dp(12);
        shizukuCard.addView(shizukuStatusText, shizukuStatusLp);

        TextView shizukuHelp = new TextView(this);
        shizukuHelp.setText("Com o Shizuku rodando, o botão Head Trick dispara o toque "
                + "pelo shell privilegiado (input tap/swipe), sem root. "
                + "No botão flutuante, toque rápido abre o painel; use o atalho "
                + "Toque automático dentro dele para repetir o Head Trick com pausa de 1 segundo "
                + "enquanto estiver ligado. "
                + "Para ativar: instale o Shizuku, inicie o serviço (Depuração sem fio no "
                + "Android 11+) e autorize este app. Sem Shizuku, o botão flutuante segue "
                + "no modo sobreposição.");
        shizukuHelp.setTextColor(0xFF9A9A9E);
        shizukuHelp.setTextSize(12);
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        helpLp.topMargin = dp(6);
        shizukuCard.addView(shizukuHelp, helpLp);

        headTrickInfoText = new TextView(this);
        headTrickInfoText.setTextColor(Color.WHITE);
        headTrickInfoText.setTextSize(13);
        LinearLayout.LayoutParams htInfoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        htInfoLp.topMargin = dp(10);
        shizukuCard.addView(headTrickInfoText, htInfoLp);

        Button shizukuButton = new Button(this);
        shizukuButton.setText("Conectar / autorizar o Shizuku");
        shizukuButton.setTextColor(Color.WHITE);
        shizukuButton.setAllCaps(false);
        shizukuButton.setTextSize(14);
        shizukuButton.setBackground(rounded(0xFFE30613, 12));
        shizukuButton.setOnClickListener(v -> {
            boolean requested = ShizukuHelper.requestPermissionOrGuide(this);
            if (requested) {
                toast("Autorize o Botão PRO na tela do Shizuku.");
            }
            ShizukuHelper.refreshStatus(this);
        });
        LinearLayout.LayoutParams shizukuBtnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        shizukuBtnLp.topMargin = dp(12);
        shizukuCard.addView(shizukuButton, shizukuBtnLp);

        LinearLayout capaRow = new LinearLayout(this);
        capaRow.setOrientation(LinearLayout.HORIZONTAL);
        capaRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams capaRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capaRowLp.topMargin = dp(12);
        shizukuCard.addView(capaRow, capaRowLp);

        TextView capaLabel = new TextView(this);
        capaLabel.setText("🎯  Modo 100% Capa — arrastar para cima dispara a capa");
        capaLabel.setTextColor(Color.WHITE);
        capaLabel.setTextSize(14);
        capaLabel.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        capaRow.addView(capaLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        capaSwitch = new Switch(this);
        capaSwitch.setChecked(prefs.getBoolean(KEY_CAPA_ENABLED, true));
        capaSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_CAPA_ENABLED, isChecked).apply();
            refreshHeadTrickInfo();
            if (prefs.getBoolean(KEY_ACTIVE, false)) {
                Intent intent = new Intent(this, FloatingButtonService.class);
                intent.setAction(FloatingButtonService.ACTION_UPDATE_HEAD_TRICK);
                startServiceCompat(intent);
            }
            toast(isChecked ? "Modo 100% Capa ligado." : "Modo 100% Capa desligado.");
        });
        capaRow.addView(capaSwitch);

        Button headTrickConfigButton = new Button(this);
        headTrickConfigButton.setText("Configurar Head Trick + 100% Capa");
        headTrickConfigButton.setTextColor(Color.WHITE);
        headTrickConfigButton.setAllCaps(false);
        headTrickConfigButton.setTextSize(14);
        GradientDrawable htBg = rounded(0xFF1A1A1E, 12);
        htBg.setStroke(dp(1), 0xFFE30613);
        headTrickConfigButton.setBackground(htBg);
        headTrickConfigButton.setOnClickListener(v -> showHeadTrickConfigDialog());
        LinearLayout.LayoutParams htBtnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        htBtnLp.topMargin = dp(10);
        shizukuCard.addView(headTrickConfigButton, htBtnLp);

        Button testButton = new Button(this);
        testButton.setText("🎯 HEAD TRICK REAL — disparar toque agora");
        testButton.setTextColor(Color.WHITE);
        testButton.setAllCaps(false);
        testButton.setTextSize(14);
        testButton.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        testButton.setBackground(rounded(0xFFE30613, 12));
        testButton.setOnClickListener(v -> testHeadTrick());
        LinearLayout.LayoutParams testLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        testLp.topMargin = dp(10);
        shizukuCard.addView(testButton, testLp);
        Button capaTestButton = new Button(this);
        capaTestButton.setText("🎯 100% CAPA REAL — disparar swipe agora");
        capaTestButton.setTextColor(Color.WHITE);
        capaTestButton.setAllCaps(false);
        capaTestButton.setTextSize(14);
        capaTestButton.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        capaTestButton.setBackground(rounded(0xFFE30613, 12));
        capaTestButton.setOnClickListener(v -> testCapa());
        LinearLayout.LayoutParams capaTestLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        capaTestLp.topMargin = dp(10);
        shizukuCard.addView(capaTestButton, capaTestLp);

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
        cardTitle.setText("  Aparência");
        cardTitle.setTextColor(Color.WHITE);
        cardTitle.setTextSize(17);
        cardTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        cardHeader.addView(cardTitle);

        TextView appearanceHint = new TextView(this);
        appearanceHint.setText("Cor da borda e do centro do botão flutuante — muda na hora.");
        appearanceHint.setTextColor(0xFF9A9A9E);
        appearanceHint.setTextSize(12);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = dp(8);
        card.addView(appearanceHint, hintLp);

        colorGrid = new GridLayout(this);
        colorGrid.setColumnCount(6);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gridLp.topMargin = dp(16);
        card.addView(colorGrid, gridLp);
        buildColorGrid();

        // ---------- Ajustes do Botão Flutuante ----------
        LinearLayout settingsCard = new LinearLayout(this);
        settingsCard.setOrientation(LinearLayout.VERTICAL);
        settingsCard.setPadding(dp(16), dp(16), dp(16), dp(18));
        settingsCard.setBackground(rounded(0xFF101014, 20));
        LinearLayout.LayoutParams settingsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        settingsLp.topMargin = dp(20);
        root.addView(settingsCard, settingsLp);

        LinearLayout settingsHeader = new LinearLayout(this);
        settingsHeader.setOrientation(LinearLayout.HORIZONTAL);
        settingsHeader.setGravity(Gravity.CENTER_VERTICAL);
        settingsCard.addView(settingsHeader);

        View settingsIcon = new View(this);
        settingsIcon.setBackground(rounded(0xFF2A2A2E, 10));
        settingsHeader.addView(settingsIcon, new LinearLayout.LayoutParams(dp(38), dp(38)));

        TextView settingsTitle = new TextView(this);
        settingsTitle.setText("  Tamanho e Posição");
        settingsTitle.setTextColor(Color.WHITE);
        settingsTitle.setTextSize(17);
        settingsTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        settingsHeader.addView(settingsTitle);

        LinearLayout sizeRow = new LinearLayout(this);
        sizeRow.setOrientation(LinearLayout.HORIZONTAL);
        sizeRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams sizeRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sizeRowLp.topMargin = dp(16);
        settingsCard.addView(sizeRow, sizeRowLp);

        TextView sizeLabel = new TextView(this);
        sizeLabel.setText("Tamanho do Botão");
        sizeLabel.setTextColor(Color.WHITE);
        sizeLabel.setTextSize(14);
        sizeRow.addView(sizeLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int savedSizeDp = prefs.getInt(KEY_BUTTON_SIZE_DP, DEFAULT_BUTTON_SIZE_DP);
        savedSizeDp = Math.max(MIN_BUTTON_SIZE_DP, Math.min(MAX_BUTTON_SIZE_DP, savedSizeDp));
        buttonSizeValue = new TextView(this);
        buttonSizeValue.setText(savedSizeDp + " dp");
        buttonSizeValue.setTextColor(Color.WHITE);
        buttonSizeValue.setTextSize(14);
        buttonSizeValue.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        sizeRow.addView(buttonSizeValue);

        buttonSizeBar = new SeekBar(this);
        buttonSizeBar.setMax(MAX_BUTTON_SIZE_DP - MIN_BUTTON_SIZE_DP);
        buttonSizeBar.setProgress(savedSizeDp - MIN_BUTTON_SIZE_DP);
        buttonSizeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int sizeDp = MIN_BUTTON_SIZE_DP + progress;
                buttonSizeValue.setText(sizeDp + " dp");
                if (!fromUser || syncingFromPrefs) return;
                prefs.edit().putInt(KEY_BUTTON_SIZE_DP, sizeDp).apply();
                if (prefs.getBoolean(KEY_ACTIVE, false)) {
                    sendButtonSettingsUpdate();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        settingsCard.addView(buttonSizeBar);

        LinearLayout opacityRow = new LinearLayout(this);
        opacityRow.setOrientation(LinearLayout.HORIZONTAL);
        opacityRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams opacityRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        opacityRowLp.topMargin = dp(12);
        settingsCard.addView(opacityRow, opacityRowLp);

        TextView opacityLabel = new TextView(this);
        opacityLabel.setText("Opacidade");
        opacityLabel.setTextColor(Color.WHITE);
        opacityLabel.setTextSize(14);
        opacityRow.addView(opacityLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int savedOpacity = prefs.getInt(KEY_OPACITY, DEFAULT_OPACITY);
        savedOpacity = Math.max(MIN_OPACITY, Math.min(MAX_OPACITY, savedOpacity));
        opacityValue = new TextView(this);
        opacityValue.setText(savedOpacity + "%");
        opacityValue.setTextColor(Color.WHITE);
        opacityValue.setTextSize(14);
        opacityValue.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        opacityRow.addView(opacityValue);

        opacityBar = new SeekBar(this);
        opacityBar.setMax(MAX_OPACITY - MIN_OPACITY);
        opacityBar.setProgress(savedOpacity - MIN_OPACITY);
        opacityBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int opacity = MIN_OPACITY + progress;
                opacityValue.setText(opacity + "%");
                if (!fromUser || syncingFromPrefs) return;
                prefs.edit().putInt(KEY_OPACITY, opacity).apply();
                if (prefs.getBoolean(KEY_ACTIVE, false)) {
                    sendButtonSettingsUpdate();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        settingsCard.addView(opacityBar);

        LinearLayout lockRow = new LinearLayout(this);
        lockRow.setOrientation(LinearLayout.HORIZONTAL);
        lockRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lockRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lockRowLp.topMargin = dp(8);
        settingsCard.addView(lockRow, lockRowLp);

        TextView lockLabel = new TextView(this);
        lockLabel.setText("Travar posição");
        lockLabel.setTextColor(Color.WHITE);
        lockLabel.setTextSize(14);
        lockLabel.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        lockRow.addView(lockLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        lockSwitch = new Switch(this);
        lockSwitch.setChecked(prefs.getBoolean(KEY_BUTTON_LOCKED, false));
        lockSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (syncingFromPrefs) return;
            prefs.edit().putBoolean(KEY_BUTTON_LOCKED, isChecked).apply();
            if (prefs.getBoolean(KEY_ACTIVE, false)) {
                sendButtonSettingsUpdate();
            }
            toast(isChecked ? "Botão travado — não arrasta mais."
                    : "Botão destravado — pode arrastar de novo.");
        });
        lockRow.addView(lockSwitch);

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

    /** Avisa o serviço do botão flutuante para reaplicar tamanho/trava na hora. */
    private void sendButtonSettingsUpdate() {
        Intent intent = new Intent(this, FloatingButtonService.class);
        intent.setAction(FloatingButtonService.ACTION_UPDATE_BUTTON_SETTINGS);
        startServiceCompat(intent);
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
                ? "Botão ativado — toque para abrir o painel e arraste para mover"
                : "Botão desativado");
        statusText.setTextColor(active ? 0xFF4ADE80 : 0xFF9A9A9E);
    }

    private void refreshShizukuUi(ShizukuHelper.Status status) {
        if (shizukuStatusText == null) {
            return;
        }
        String label = ShizukuHelper.statusLabel(status);
        String privilege = ShizukuHelper.privilegeLabel();
        if (status == ShizukuHelper.Status.READY && !privilege.isEmpty()) {
            label = label + " (" + privilege + ")";
        }
        shizukuStatusText.setText(label);
        switch (status) {
            case READY:
                shizukuStatusText.setTextColor(0xFF4ADE80);
                break;
            case NO_PERMISSION:
            case NOT_RUNNING:
                shizukuStatusText.setTextColor(0xFFFBBF24);
                break;
            default:
                shizukuStatusText.setTextColor(0xFF9A9A9E);
                break;
        }
    }

    private void refreshHeadTrickInfo() {
        if (headTrickInfoText == null) {
            return;
        }
        int x = prefs.getInt(KEY_HT_X, -1);
        int y = prefs.getInt(KEY_HT_Y, -1);
        int duration = prefs.getInt(KEY_HT_DURATION, 90);
        int repeat = prefs.getInt(KEY_HT_REPEAT, 1);
        String position = (x < 0 || y < 0)
                ? "posição: centro do botão flutuante"
                : "posição: " + x + ", " + y;
        boolean capaOn = prefs.getBoolean(KEY_CAPA_ENABLED, true);
        int capaHeight = prefs.getInt(KEY_CAPA_HEIGHT, 220);
        int capaDuration = prefs.getInt(KEY_CAPA_DURATION, 80);
        int capaEndX = prefs.getInt(KEY_CAPA_END_X, -1);
        int capaEndY = prefs.getInt(KEY_CAPA_END_Y, -1);
        String capaEnd = (capaEndX >= 0 && capaEndY >= 0)
                ? " · fim fixo " + capaEndX + ", " + capaEndY
                : "";
        headTrickInfoText.setText("Head Trick — " + position
                + " · duração " + duration + " ms · repetições " + repeat + "\n"
                + (prefs.getBoolean(KEY_AUTO_TAP_ENABLED, false)
                        ? "Toque automático LIGADO" : "Toque automático desligado")
                + "\n"
                + (capaOn ? "🎯 100% Capa LIGADO" : "100% Capa desligado")
                + " · subida " + capaHeight + " px · " + capaDuration + " ms" + capaEnd);
    }

    /** Recarrega tamanho/trava caso tenham sido alterados pelo painel flutuante. */
    private void refreshButtonControls() {
        if (buttonSizeBar == null || buttonSizeValue == null || lockSwitch == null) return;
        int sizeDp = prefs.getInt(KEY_BUTTON_SIZE_DP, DEFAULT_BUTTON_SIZE_DP);
        sizeDp = Math.max(MIN_BUTTON_SIZE_DP, Math.min(MAX_BUTTON_SIZE_DP, sizeDp));
        buttonSizeValue.setText(sizeDp + " dp");
        if (buttonSizeBar.getProgress() != sizeDp - MIN_BUTTON_SIZE_DP) {
            buttonSizeBar.setProgress(sizeDp - MIN_BUTTON_SIZE_DP);
        }
        boolean locked = prefs.getBoolean(KEY_BUTTON_LOCKED, false);
        if (lockSwitch.isChecked() != locked) {
            boolean previous = syncingFromPrefs;
            syncingFromPrefs = true;
            try { lockSwitch.setChecked(locked); } finally { syncingFromPrefs = previous; }
        }
        if (opacityBar != null && opacityValue != null) {
            int opacity = prefs.getInt(KEY_OPACITY, DEFAULT_OPACITY);
            opacity = Math.max(MIN_OPACITY, Math.min(MAX_OPACITY, opacity));
            opacityValue.setText(opacity + "%");
            if (opacityBar.getProgress() != opacity - MIN_OPACITY) {
                opacityBar.setProgress(opacity - MIN_OPACITY);
            }
        }
    }

    private void testHeadTrick() {
        if (!ShizukuHelper.isRemoteBound()) {
            if (ShizukuHelper.isReady(this)) {
                ShizukuHelper.bindRemoteService();
                toast("Conectando ao Shizuku… toque de novo em 1 segundo.");
            } else {
                toast("Shizuku não conectado — toque em Conectar/autorizar o Shizuku.");
                ShizukuHelper.refreshStatus(this);
            }
            return;
        }
        int x = prefs.getInt(KEY_HT_X, -1);
        int y = prefs.getInt(KEY_HT_Y, -1);
        if (x < 0 || y < 0) {
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            x = metrics.widthPixels / 2;
            y = metrics.heightPixels / 2;
        }
        int duration = prefs.getInt(KEY_HT_DURATION, 90);
        int repeat = Math.max(1, Math.min(10, prefs.getInt(KEY_HT_REPEAT, 1)));
        // Disparo REAL com confirmação: o sucesso só é anunciado quando o
        // comando `input` retorna código 0 no shell do Shizuku.
        final int targetX = x, targetY = y, targetDuration = duration, targetRepeat = repeat;
        java.util.concurrent.atomic.AtomicInteger remaining =
                new java.util.concurrent.atomic.AtomicInteger(targetRepeat);
        java.util.concurrent.atomic.AtomicInteger failures =
                new java.util.concurrent.atomic.AtomicInteger(0);
        for (int i = 0; i < targetRepeat; i++) {
            ShizukuHelper.InjectCallback callback = (success, message) -> {
                if (!success) failures.incrementAndGet();
                if (remaining.decrementAndGet() == 0) {
                    if (failures.get() == 0) {
                        toast("✅ Head Trick REAL disparado em " + targetX + ", " + targetY
                                + " (" + targetRepeat + "x, " + targetDuration + " ms)");
                    } else {
                        toast("❌ Falha na injeção pelo Shizuku — nenhum toque garantido.");
                    }
                }
            };
            if (targetDuration <= 0) {
                ShizukuHelper.injectTapRealAsync(targetX, targetY, callback);
            } else {
                ShizukuHelper.injectCapaRealAsync(targetX, targetY, targetX, targetY,
                        targetDuration, callback);
            }
        }
    }

    private void testCapa() {
        if (!ShizukuHelper.isRemoteBound()) {
            if (ShizukuHelper.isReady(this)) {
                ShizukuHelper.bindRemoteService();
                toast("Conectando ao Shizuku… toque de novo em 1 segundo.");
            } else {
                toast("Shizuku não conectado — toque em Conectar/autorizar o Shizuku.");
                ShizukuHelper.refreshStatus(this);
            }
            return;
        }
        int height = Math.max(1, prefs.getInt(KEY_CAPA_HEIGHT, 220));
        int duration = Math.max(1, prefs.getInt(KEY_CAPA_DURATION, 80));
        int endX = prefs.getInt(KEY_CAPA_END_X, -1);
        int endY = prefs.getInt(KEY_CAPA_END_Y, -1);
        int startX;
        int startY;
        if (endX < 0 || endY < 0) {
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            endX = metrics.widthPixels / 2;
            endY = Math.max(0, metrics.heightPixels / 2 - height);
        }
        startX = endX;
        startY = endY + height;
        final int fromX = startX, fromY = startY, toX = endX, toY = endY;
        ShizukuHelper.injectCapaRealAsync(fromX, fromY, toX, toY, duration,
                (success, message) -> toast(success
                        ? "✅ 100% CAPA REAL: swipe " + fromX + "," + fromY
                                + " → " + toX + "," + toY + " injetado pelo Shizuku"
                        : "❌ " + message));
    }

    private void showHeadTrickConfigDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        TextView positionLabel = new TextView(this);
        positionLabel.setText("Posição do toque (X, Y em pixels) — vazio = centro do botão flutuante");
        positionLabel.setTextColor(Color.DKGRAY);
        positionLabel.setTextSize(13);
        form.addView(positionLabel);

        LinearLayout xyRow = new LinearLayout(this);
        xyRow.setOrientation(LinearLayout.HORIZONTAL);
        form.addView(xyRow);

        EditText xInput = new EditText(this);
        xInput.setHint("X");
        xInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        int savedX = prefs.getInt(KEY_HT_X, -1);
        if (savedX >= 0) xInput.setText(String.valueOf(savedX));
        xyRow.addView(xInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        EditText yInput = new EditText(this);
        yInput.setHint("Y");
        yInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        int savedY = prefs.getInt(KEY_HT_Y, -1);
        if (savedY >= 0) yInput.setText(String.valueOf(savedY));
        xyRow.addView(yInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView durationLabel = new TextView(this);
        int savedDuration = prefs.getInt(KEY_HT_DURATION, 90);
        durationLabel.setText("Duração do toque: " + savedDuration + " ms (0 = tap instantâneo)");
        durationLabel.setTextColor(Color.DKGRAY);
        durationLabel.setTextSize(13);
        LinearLayout.LayoutParams durationLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        durationLabelLp.topMargin = dp(14);
        form.addView(durationLabel, durationLabelLp);

        SeekBar durationBar = new SeekBar(this);
        durationBar.setMax(500);
        durationBar.setProgress(Math.max(0, Math.min(500, savedDuration)));
        durationBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                durationLabel.setText("Duração do toque: " + progress + " ms (0 = tap instantâneo)");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        form.addView(durationBar);

        TextView repeatLabel = new TextView(this);
        int savedRepeat = prefs.getInt(KEY_HT_REPEAT, 1);
        repeatLabel.setText("Repetições: " + savedRepeat + "x");
        repeatLabel.setTextColor(Color.DKGRAY);
        repeatLabel.setTextSize(13);
        LinearLayout.LayoutParams repeatLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        repeatLabelLp.topMargin = dp(10);
        form.addView(repeatLabel, repeatLabelLp);

        // ----- Modo 100% Capa -----
        TextView capaTitle = new TextView(this);
        capaTitle.setText("🎯 Modo 100% Capa (arrastar para cima no botão flutuante)");
        capaTitle.setTextColor(Color.DKGRAY);
        capaTitle.setTextSize(14);
        capaTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams capaTitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capaTitleLp.topMargin = dp(16);
        form.addView(capaTitle, capaTitleLp);

        TextView capaHeightLabel = new TextView(this);
        int savedCapaHeight = prefs.getInt(KEY_CAPA_HEIGHT, 220);
        capaHeightLabel.setText("Altura da subida da capa: " + savedCapaHeight + " px");
        capaHeightLabel.setTextColor(Color.DKGRAY);
        capaHeightLabel.setTextSize(13);
        LinearLayout.LayoutParams capaHeightLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capaHeightLp.topMargin = dp(10);
        form.addView(capaHeightLabel, capaHeightLp);

        SeekBar capaHeightBar = new SeekBar(this);
        capaHeightBar.setMax(600);
        capaHeightBar.setProgress(Math.max(20, Math.min(600, savedCapaHeight)));
        capaHeightBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                capaHeightLabel.setText("Altura da subida da capa: " + progress + " px");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        form.addView(capaHeightBar);

        TextView capaDurationLabel = new TextView(this);
        int savedCapaDuration = prefs.getInt(KEY_CAPA_DURATION, 80);
        capaDurationLabel.setText("Duração do swipe da capa: " + savedCapaDuration + " ms");
        capaDurationLabel.setTextColor(Color.DKGRAY);
        capaDurationLabel.setTextSize(13);
        LinearLayout.LayoutParams capaDurationLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capaDurationLp.topMargin = dp(10);
        form.addView(capaDurationLabel, capaDurationLp);

        SeekBar capaDurationBar = new SeekBar(this);
        capaDurationBar.setMax(300);
        capaDurationBar.setProgress(Math.max(10, Math.min(300, savedCapaDuration)));
        capaDurationBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                capaDurationLabel.setText("Duração do swipe da capa: " + progress + " ms");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        form.addView(capaDurationBar);

        TextView capaEndLabel = new TextView(this);
        capaEndLabel.setText("Ponto final da capa (X, Y em pixels) — vazio = altura acima do botão flutuante");
        capaEndLabel.setTextColor(Color.DKGRAY);
        capaEndLabel.setTextSize(13);
        LinearLayout.LayoutParams capaEndLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capaEndLp.topMargin = dp(10);
        form.addView(capaEndLabel, capaEndLp);

        LinearLayout capaXYRow = new LinearLayout(this);
        capaXYRow.setOrientation(LinearLayout.HORIZONTAL);
        form.addView(capaXYRow);

        EditText capaXInput = new EditText(this);
        capaXInput.setHint("X final");
        capaXInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        int savedCapaEndX = prefs.getInt(KEY_CAPA_END_X, -1);
        if (savedCapaEndX >= 0) capaXInput.setText(String.valueOf(savedCapaEndX));
        capaXYRow.addView(capaXInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        EditText capaYInput = new EditText(this);
        capaYInput.setHint("Y final");
        capaYInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        int savedCapaEndY = prefs.getInt(KEY_CAPA_END_Y, -1);
        if (savedCapaEndY >= 0) capaYInput.setText(String.valueOf(savedCapaEndY));
        capaXYRow.addView(capaYInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SeekBar repeatBar = new SeekBar(this);
        repeatBar.setMax(9);
        repeatBar.setProgress(Math.max(0, Math.min(9, savedRepeat - 1)));
        repeatBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                repeatLabel.setText("Repetições: " + (progress + 1) + "x");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        form.addView(repeatBar);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Configurar Head Trick")
                .setView(form)
                .setPositiveButton("Salvar", (DialogInterface d, int which) -> {
                    int x = parseIntOr(xInput.getText().toString(), -1);
                    int y = parseIntOr(yInput.getText().toString(), -1);
                    prefs.edit()
                            .putInt(KEY_HT_X, x)
                            .putInt(KEY_HT_Y, y)
                            .putInt(KEY_HT_DURATION, durationBar.getProgress())
                            .putInt(KEY_HT_REPEAT, repeatBar.getProgress() + 1)
                            .putInt(KEY_CAPA_HEIGHT, capaHeightBar.getProgress())
                            .putInt(KEY_CAPA_DURATION, capaDurationBar.getProgress())
                            .putInt(KEY_CAPA_END_X, parseIntOr(capaXInput.getText().toString(), -1))
                            .putInt(KEY_CAPA_END_Y, parseIntOr(capaYInput.getText().toString(), -1))
                            .apply();
                    refreshHeadTrickInfo();
                    if (prefs.getBoolean(KEY_ACTIVE, false)) {
                        Intent intent = new Intent(this, FloatingButtonService.class);
                        intent.setAction(FloatingButtonService.ACTION_UPDATE_HEAD_TRICK);
                        startServiceCompat(intent);
                    }
                    toast("Head Trick atualizado.");
                })
                .setNegativeButton("Cancelar", null)
                .create();
        dialog.show();
    }

    private int parseIntOr(String text, int fallback) {
        try {
            String trimmed = text == null ? "" : text.trim();
            return trimmed.isEmpty() ? fallback : Integer.parseInt(trimmed);
        } catch (Exception e) {
            return fallback;
        }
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
