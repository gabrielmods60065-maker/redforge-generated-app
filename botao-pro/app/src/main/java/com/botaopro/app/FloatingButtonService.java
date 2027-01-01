package com.botaopro.app;

import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;


public class FloatingButtonService extends Service {

    public static final String ACTION_START = "com.botaopro.app.START";
    public static final String ACTION_STOP = "com.botaopro.app.STOP";
    public static final String ACTION_UPDATE_COLOR = "com.botaopro.app.UPDATE_COLOR";
    public static final String ACTION_UPDATE_HEAD_TRICK = "com.botaopro.app.UPDATE_HEAD_TRICK";
    public static final String ACTION_UPDATE_BUTTON_SETTINGS = "com.botaopro.app.UPDATE_BUTTON_SETTINGS";
    public static final String EXTRA_COLOR = "extra_color";

    private static final String CHANNEL_ID = "botao_pro_flutuante";
    private static final int NOTIFICATION_ID = 1001;
    // Uma pausa utilizável entre sequências, sem acumular injeções.
    private static final long AUTO_TAP_INTERVAL_MS = 1000L;

    private WindowManager windowManager;
    private OverlayView overlayView;
    private WindowManager.LayoutParams params;
    private boolean viewAttached = false;
    private QuickPanelView quickPanelView;
    private ScrollView quickPanelWindow;
    private boolean panelInteracting = false;
    private WindowManager.LayoutParams quickPanelParams;
    private boolean quickPanelAttached = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private volatile boolean autoTapRunning = false;
    private volatile int autoTapGeneration = 0;
    private final Runnable autoTapTick = new Runnable() {
        @Override
        public void run() {
            if (!autoTapRunning || overlayView == null) return;
            // Releitura defensiva: se a preferência foi desligada, para o ciclo.
            if (!prefs().getBoolean(MainActivity.KEY_AUTO_TAP_ENABLED, false)) {
                stopAutoTap();
                return;
            }
            if (panelInteracting || overlayView.touching || overlayView.injecting) {
                mainHandler.postDelayed(this, 250);
                return;
            }
            final int generation = autoTapGeneration;
            overlayView.fireHeadTrickNow(true, () -> {
                if (autoTapRunning && generation == autoTapGeneration) {
                    mainHandler.postDelayed(this, AUTO_TAP_INTERVAL_MS);
                }
            });
        }
    };

    private void startAutoTap() {
        if (autoTapRunning || overlayView == null) return;
        autoTapRunning = true;
        mainHandler.removeCallbacks(autoTapTick);
        mainHandler.post(autoTapTick);
    }

    private void stopAutoTap() {
        autoTapRunning = false;
        autoTapGeneration++;
        mainHandler.removeCallbacks(autoTapTick);
    }

    private void syncAutoTap() {
        if (prefs().getBoolean(MainActivity.KEY_AUTO_TAP_ENABLED, false)
                && viewAttached && overlayView != null) {
            startAutoTap();
        } else {
            stopAutoTap();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            removeQuickPanel();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (intent != null && (ACTION_UPDATE_HEAD_TRICK.equals(intent.getAction())
                || ACTION_UPDATE_BUTTON_SETTINGS.equals(intent.getAction()))) {
            startAsForeground();
            if (!Settings.canDrawOverlays(this)) {
                stopSelf();
                return START_NOT_STICKY;
            }
            if (viewAttached && overlayView != null) {
                overlayView.reloadHeadTrickConfig();
                syncAutoTap();
                if (quickPanelView != null) quickPanelView.refreshFromPrefs();
            } else if (getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
                    .getBoolean(MainActivity.KEY_ACTIVE, false)) {
                int savedColor = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
                        .getInt(MainActivity.KEY_COLOR, 0xFFE30613);
                attachOverlay(savedColor);
            }
            return START_STICKY;
        }

        startAsForeground();

        int color = intent != null
                ? intent.getIntExtra(EXTRA_COLOR, 0xFFE30613)
                : 0xFFE30613;
        if (color == 0) {
            color = 0xFFE30613;
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (viewAttached && overlayView != null) {
            overlayView.setAccent(color);
            if (quickPanelView != null) quickPanelView.setAccent(color);
            return START_STICKY;
        }

        attachOverlay(color);
        if (!viewAttached) {
            getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
                    .edit().putBoolean(MainActivity.KEY_ACTIVE, false).apply();
            stopSelf();
            return START_NOT_STICKY;
        }
        syncAutoTap();
        return START_STICKY;
    }

    private void attachOverlay(int color) {
        overlayView = new OverlayView(color);
        int sizeDp = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
                .getInt(MainActivity.KEY_BUTTON_SIZE_DP, MainActivity.DEFAULT_BUTTON_SIZE_DP);
        sizeDp = Math.max(MainActivity.MIN_BUTTON_SIZE_DP,
                Math.min(MainActivity.MAX_BUTTON_SIZE_DP, sizeDp));
        int size = dp(sizeDp);
        params = new WindowManager.LayoutParams(
                size,
                size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = dp(24);
        params.y = dp(220);
        overlayView.clampOverlayToScreen();
        try {
            windowManager.addView(overlayView, params);
            viewAttached = true;
            syncAutoTap();
        } catch (Exception ignored) {
            viewAttached = false;
        }
    }

    private void removeOverlay() {
        stopAutoTap();
        removeQuickPanel();
        if (viewAttached && overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (Exception ignored) {
            }
            viewAttached = false;
            overlayView = null;
        }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE);
    }

    private int[] screenSize() {
        Point size = new Point();
        Display display = windowManager.getDefaultDisplay();
        if (display != null) display.getSize(size);
        if (size.x <= 0 || size.y <= 0) {
            size.set(getResources().getDisplayMetrics().widthPixels,
                    getResources().getDisplayMetrics().heightPixels);
        }
        return new int[]{size.x, size.y};
    }

    private void toggleQuickPanel() {
        if (quickPanelAttached) {
            removeQuickPanel();
            return;
        }
        if (!viewAttached || overlayView == null || params == null) return;
        quickPanelView = new QuickPanelView(overlayView.accent);
        quickPanelView.refreshFromPrefs();
        quickPanelWindow = new ScrollView(this) {
            @Override public boolean dispatchTouchEvent(MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) panelInteracting = true;
                if (event.getActionMasked() == MotionEvent.ACTION_UP
                        || event.getActionMasked() == MotionEvent.ACTION_CANCEL) panelInteracting = false;
                return super.dispatchTouchEvent(event);
            }
        };
        quickPanelWindow.setFillViewport(false);
        quickPanelWindow.addView(quickPanelView, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int[] screen = screenSize();
        int maxWidth = Math.max(1, screen[0] - dp(16));
        int preferredWidth = Math.min(dp(260), maxWidth);
        int rightSpace = Math.max(0, screen[0] - (params.x + params.width));
        int leftSpace = Math.max(0, params.x);
        boolean toRight = rightSpace >= preferredWidth || rightSpace >= leftSpace;
        int available = toRight ? rightSpace : leftSpace;
        int panelWidth = available >= dp(180)
                ? Math.min(preferredWidth, available) : preferredWidth;
        quickPanelWindow.measure(
                View.MeasureSpec.makeMeasureSpec(panelWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(Math.max(1, screen[1] - dp(16)), View.MeasureSpec.AT_MOST));
        int panelHeight = Math.max(1, quickPanelWindow.getMeasuredHeight());
        int panelX = toRight ? params.x + params.width : params.x - panelWidth;
        panelX = Math.max(0, Math.min(panelX, Math.max(0, screen[0] - panelWidth)));
        int panelY = Math.max(0, Math.min(params.y, Math.max(0, screen[1] - panelHeight)));
        quickPanelParams = new WindowManager.LayoutParams(
                panelWidth, panelHeight, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        quickPanelParams.gravity = Gravity.TOP | Gravity.LEFT;
        quickPanelParams.x = panelX;
        quickPanelParams.y = panelY;
        try {
            windowManager.addView(quickPanelWindow, quickPanelParams);
            quickPanelAttached = true;
            overlayView.pulse();
        } catch (Exception ignored) {
            quickPanelAttached = false;
            quickPanelView = null;
            quickPanelWindow = null;
            quickPanelParams = null;
        }
    }

    private void removeQuickPanel() {
        if (quickPanelAttached && quickPanelWindow != null) {
            try { windowManager.removeView(quickPanelWindow); }
            catch (Exception ignored) { }
        }
        panelInteracting = false;
        quickPanelAttached = false;
        quickPanelView = null;
        quickPanelWindow = null;
        quickPanelParams = null;
    }

    private void clampQuickPanel() {
        if (!quickPanelAttached || quickPanelParams == null) return;
        int[] screen = screenSize();
        quickPanelParams.x = Math.max(0, Math.min(quickPanelParams.x,
                Math.max(0, screen[0] - quickPanelParams.width)));
        quickPanelParams.y = Math.max(0, Math.min(quickPanelParams.y,
                Math.max(0, screen[1] - quickPanelParams.height)));
        try { windowManager.updateViewLayout(quickPanelWindow, quickPanelParams); }
        catch (Exception ignored) { }
    }

    private GradientDrawable panelBackground(int color, int alpha) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(18));
        drawable.setColor(Color.argb(alpha, 12, 12, 16));
        drawable.setStroke(dp(1), color);
        return drawable;
    }

    private class QuickPanelView extends LinearLayout {
        private int accent;
        private TextView sizeValue;
        private TextView opacityValue;
        private Switch autoTapSwitch;
        private Switch lockPanelSwitch;
        private float dragStartX;
        private float dragStartY;
        private float touchStartX;
        private float touchStartY;

        QuickPanelView(int color) {
            super(FloatingButtonService.this);
            accent = color;
            setOrientation(LinearLayout.VERTICAL);
            setPadding(dp(14), dp(10), dp(14), dp(14));
            setBackground(panelBackground(accent, 225));

            LinearLayout header = new LinearLayout(FloatingButtonService.this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(0, 0, 0, dp(8));
            header.setOnTouchListener((view, event) -> onHeaderTouch(event));
            addView(header, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

            TextView title = new TextView(FloatingButtonService.this);
            title.setText("Atalhos rápidos");
            title.setTextColor(Color.WHITE);
            title.setTextSize(16);
            title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            title.setOnTouchListener((view, event) -> onHeaderTouch(event));
            header.addView(title, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Button minimize = new Button(FloatingButtonService.this);
            minimize.setText("–");
            minimize.setTextColor(Color.WHITE);
            minimize.setAllCaps(false);
            minimize.setTextSize(18);
            minimize.setBackground(panelBackground(accent, 255));
            minimize.setOnClickListener(view -> removeQuickPanel());
            header.addView(minimize, new LinearLayout.LayoutParams(dp(42), dp(38)));

            TextView hint = new TextView(FloatingButtonService.this);
            hint.setText("Arraste pela barra superior. HEAD TRICK REAL injeta o swipe "
                    + "de verdade pelo Shizuku — sem Shizuku, nada é injetado.");
            hint.setTextColor(0xFFB8B8BE);
            hint.setTextSize(11);
            addView(hint);

            addAutoTapRow();
            addSizeRow();
            addOpacityRow();
            addLockRow();

            Button close = new Button(FloatingButtonService.this);
            close.setText("Minimizar painel");
            close.setTextColor(Color.WHITE);
            close.setAllCaps(false);
            close.setTextSize(14);
            close.setBackground(panelBackground(accent, 255));
            close.setOnClickListener(view -> removeQuickPanel());
            LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
            closeLp.topMargin = dp(8);
            addView(close, closeLp);
        }

        private TextView panelLabel(String text) {
            TextView label = new TextView(FloatingButtonService.this);
            label.setText(text);
            label.setTextColor(Color.WHITE);
            label.setTextSize(13);
            label.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            return label;
        }

        private LinearLayout horizontalRow(int topMargin) {
            LinearLayout row = new LinearLayout(FloatingButtonService.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(topMargin);
            addView(row, lp);
            return row;
        }

        private void addAutoTapRow() {
            LinearLayout row = horizontalRow(10);
            TextView label = panelLabel("Toque automático");
            row.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            autoTapSwitch = new Switch(FloatingButtonService.this);
            autoTapSwitch.setOnCheckedChangeListener((view, checked) -> {
                prefs().edit().putBoolean(MainActivity.KEY_AUTO_TAP_ENABLED, checked).apply();
                if (overlayView != null) overlayView.reloadHeadTrickConfig();
                if (checked) startAutoTap(); else stopAutoTap();
            });
            row.addView(autoTapSwitch);
            LinearLayout fireRow = horizontalRow(6);
            Button fire = new Button(FloatingButtonService.this);
            fire.setText("🎯 HEAD TRICK REAL — 100% CAPA (Shizuku)");
            fire.setTextColor(Color.WHITE);
            fire.setAllCaps(false);
            fire.setTextSize(13);
            fire.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            fire.setBackground(panelBackground(accent, 255));
            fire.setOnClickListener(view -> {
                if (overlayView != null) overlayView.fireHeadTrickReal();
            });
            fireRow.addView(fire, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));
        }

        private Button sizeButton(String text) {
            Button button = new Button(FloatingButtonService.this);
            button.setText(text);
            button.setTextColor(Color.WHITE);
            button.setAllCaps(false);
            button.setTextSize(17);
            button.setBackground(panelBackground(accent, 255));
            return button;
        }

        private void addSizeRow() {
            LinearLayout labelRow = horizontalRow(12);
            TextView label = panelLabel("Tamanho do botão");
            labelRow.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            sizeValue = new TextView(FloatingButtonService.this);
            sizeValue.setTextColor(Color.WHITE);
            sizeValue.setTextSize(13);
            sizeValue.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            labelRow.addView(sizeValue);

            LinearLayout controls = horizontalRow(6);
            Button minus = sizeButton("−");
            minus.setOnClickListener(view -> changeButtonSize(-5));
            controls.addView(minus, new LinearLayout.LayoutParams(dp(52), dp(42)));
            View spacer = new View(FloatingButtonService.this);
            controls.addView(spacer, new LinearLayout.LayoutParams(dp(8), 1));
            Button plus = sizeButton("+");
            plus.setOnClickListener(view -> changeButtonSize(5));
            controls.addView(plus, new LinearLayout.LayoutParams(dp(52), dp(42)));
        }

        private void addOpacityRow() {
            LinearLayout labelRow = horizontalRow(12);
            TextView label = panelLabel("Opacidade");
            labelRow.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            opacityValue = new TextView(FloatingButtonService.this);
            opacityValue.setTextColor(Color.WHITE);
            opacityValue.setTextSize(13);
            opacityValue.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            labelRow.addView(opacityValue);

            android.widget.SeekBar opacityBar = new android.widget.SeekBar(FloatingButtonService.this);
            opacityBar.setMax(MainActivity.MAX_OPACITY - MainActivity.MIN_OPACITY);
            int savedOpacity = prefs().getInt(MainActivity.KEY_OPACITY,
                    MainActivity.DEFAULT_OPACITY);
            savedOpacity = Math.max(MainActivity.MIN_OPACITY,
                    Math.min(MainActivity.MAX_OPACITY, savedOpacity));
            opacityBar.setProgress(savedOpacity - MainActivity.MIN_OPACITY);
            opacityValue.setText(savedOpacity + "%");
            opacityBar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
                    int opacity = MainActivity.MIN_OPACITY + progress;
                    opacityValue.setText(opacity + "%");
                    if (!fromUser) return;
                    prefs().edit().putInt(MainActivity.KEY_OPACITY, opacity).apply();
                    if (overlayView != null) overlayView.reloadHeadTrickConfig();
                }
                @Override public void onStartTrackingTouch(android.widget.SeekBar seekBar) { }
                @Override public void onStopTrackingTouch(android.widget.SeekBar seekBar) { }
            });
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barLp.topMargin = dp(2);
            addView(opacityBar, barLp);
        }

        private void addLockRow() {
            LinearLayout row = horizontalRow(12);
            TextView label = panelLabel("Travar botão");
            row.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            lockPanelSwitch = new Switch(FloatingButtonService.this);
            lockPanelSwitch.setOnCheckedChangeListener((view, checked) -> {
                prefs().edit().putBoolean(MainActivity.KEY_BUTTON_LOCKED, checked).apply();
                if (overlayView != null) overlayView.reloadHeadTrickConfig();
            });
            row.addView(lockPanelSwitch);
        }

        private void changeButtonSize(int delta) {
            int current = prefs().getInt(MainActivity.KEY_BUTTON_SIZE_DP,
                    MainActivity.DEFAULT_BUTTON_SIZE_DP);
            int next = Math.max(MainActivity.MIN_BUTTON_SIZE_DP,
                    Math.min(MainActivity.MAX_BUTTON_SIZE_DP, current + delta));
            prefs().edit().putInt(MainActivity.KEY_BUTTON_SIZE_DP, next).apply();
            sizeValue.setText(next + " dp");
            if (overlayView != null) overlayView.reloadHeadTrickConfig();
            clampQuickPanel();
        }

        void refreshFromPrefs() {
            SharedPreferences currentPrefs = prefs();
            int sizeDp = currentPrefs.getInt(MainActivity.KEY_BUTTON_SIZE_DP,
                    MainActivity.DEFAULT_BUTTON_SIZE_DP);
            sizeDp = Math.max(MainActivity.MIN_BUTTON_SIZE_DP,
                    Math.min(MainActivity.MAX_BUTTON_SIZE_DP, sizeDp));
            if (sizeValue != null) sizeValue.setText(sizeDp + " dp");
            if (opacityValue != null) {
                int opacity = currentPrefs.getInt(MainActivity.KEY_OPACITY,
                        MainActivity.DEFAULT_OPACITY);
                opacity = Math.max(MainActivity.MIN_OPACITY,
                        Math.min(MainActivity.MAX_OPACITY, opacity));
                opacityValue.setText(opacity + "%");
            }
            if (autoTapSwitch != null) {
                autoTapSwitch.setOnCheckedChangeListener(null);
                autoTapSwitch.setChecked(currentPrefs.getBoolean(
                        MainActivity.KEY_AUTO_TAP_ENABLED, false));
                autoTapSwitch.setOnCheckedChangeListener((view, checked) -> {
                    prefs().edit().putBoolean(MainActivity.KEY_AUTO_TAP_ENABLED, checked).apply();
                    if (overlayView != null) overlayView.reloadHeadTrickConfig();
                    if (checked) {
                        startAutoTap();
                    } else {
                        stopAutoTap();
                    }
                });
            }
            if (lockPanelSwitch != null) {
                lockPanelSwitch.setOnCheckedChangeListener(null);
                lockPanelSwitch.setChecked(currentPrefs.getBoolean(
                        MainActivity.KEY_BUTTON_LOCKED, false));
                lockPanelSwitch.setOnCheckedChangeListener((view, checked) -> {
                    prefs().edit().putBoolean(MainActivity.KEY_BUTTON_LOCKED, checked).apply();
                    if (overlayView != null) overlayView.reloadHeadTrickConfig();
                });
            }
        }

        void setAccent(int color) {
            accent = color;
            setBackground(panelBackground(accent, 225));
            refreshFromPrefs();
        }

        private boolean onHeaderTouch(MotionEvent event) {
            if (quickPanelParams == null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    dragStartX = quickPanelParams.x;
                    dragStartY = quickPanelParams.y;
                    touchStartX = event.getRawX();
                    touchStartY = event.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    quickPanelParams.x = (int) (dragStartX + event.getRawX() - touchStartX);
                    quickPanelParams.y = (int) (dragStartY + event.getRawY() - touchStartY);
                    clampQuickPanel();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    clampQuickPanel();
                    return true;
                default:
                    return false;
            }
        }
    }

    private void startAsForeground() {
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        Notification notification = builder
                .setSmallIcon(R.drawable.ic_stat_kunai)
                .setContentTitle("Botão PRO ativado")
                .setContentText("Botão flutuante ativo sobre outros apps")
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Botão flutuante",
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Mantém o botão flutuante do Botão PRO ativo");
            NotificationManager manager =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        removeOverlay();
        getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
                .edit().putBoolean(MainActivity.KEY_ACTIVE, false).apply();
        super.onDestroy();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class OverlayView extends View {
        private int accent;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float initialX;
        private float initialY;
        private float initialTouchX;
        private float initialTouchY;
        private long touchDownTime;
        private float pulseProgress = -1f;
        private ValueAnimator pulseAnimator;

        private int headTrickX = -1;
        private int headTrickY = -1;
        private int headTrickDurationMs = 90;
        private int headTrickRepeat = 1;
        private boolean capaEnabled = true;
        private int capaHeightPx = 220;
        private int capaDurationMs = 80;
        private int capaEndX = -1;
        private int capaEndY = -1;
        private boolean capaFired = false;
        private boolean buttonLocked = false;
        private int buttonSizeDp = MainActivity.DEFAULT_BUTTON_SIZE_DP;
        private int buttonOpacityPercent = MainActivity.DEFAULT_OPACITY;
        private boolean injecting = false;
        private boolean touching = false;

        OverlayView(int color) {
            super(FloatingButtonService.this);
            this.accent = color;
            reloadHeadTrickConfig();
            setOnTouchListener((view, event) -> onDragTouch(event));
        }

        void reloadHeadTrickConfig() {
            android.content.SharedPreferences prefs =
                    FloatingButtonService.this.getSharedPreferences(
                            MainActivity.PREFS, android.content.Context.MODE_PRIVATE);
            headTrickX = prefs.getInt(MainActivity.KEY_HT_X, -1);
            headTrickY = prefs.getInt(MainActivity.KEY_HT_Y, -1);
            headTrickDurationMs = prefs.getInt(MainActivity.KEY_HT_DURATION, 90);
            headTrickRepeat = prefs.getInt(MainActivity.KEY_HT_REPEAT, 1);
            capaEnabled = prefs.getBoolean(MainActivity.KEY_CAPA_ENABLED, true);
            capaHeightPx = prefs.getInt(MainActivity.KEY_CAPA_HEIGHT, 220);
            capaDurationMs = prefs.getInt(MainActivity.KEY_CAPA_DURATION, 80);
            capaEndX = prefs.getInt(MainActivity.KEY_CAPA_END_X, -1);
            capaEndY = prefs.getInt(MainActivity.KEY_CAPA_END_Y, -1);
            buttonLocked = prefs.getBoolean(MainActivity.KEY_BUTTON_LOCKED, false);
            buttonSizeDp = prefs.getInt(MainActivity.KEY_BUTTON_SIZE_DP,
                    MainActivity.DEFAULT_BUTTON_SIZE_DP);
            buttonOpacityPercent = prefs.getInt(MainActivity.KEY_OPACITY,
                    MainActivity.DEFAULT_OPACITY);
            buttonOpacityPercent = Math.max(MainActivity.MIN_OPACITY,
                    Math.min(MainActivity.MAX_OPACITY, buttonOpacityPercent));
            applyButtonSize();
            applyButtonOpacity();
            if (quickPanelView != null) quickPanelView.refreshFromPrefs();
        }

        /** Redimensiona o botão flutuante mantendo o centro no mesmo lugar. */
        private void applyButtonSize() {
            if (params == null || overlayView == null || windowManager == null) {
                return;
            }
            int sizeDp = Math.max(MainActivity.MIN_BUTTON_SIZE_DP,
                    Math.min(MainActivity.MAX_BUTTON_SIZE_DP, buttonSizeDp));
            int size = dp(sizeDp);
            if (params.width == size && params.height == size) {
                invalidate();
                return;
            }
            int oldSize = params.width;
            params.width = size;
            params.height = size;
            params.x += (oldSize - size) / 2;
            params.y += (oldSize - size) / 2;
            clampOverlayToScreen();
            try {
                windowManager.updateViewLayout(overlayView, params);
            } catch (Exception ignored) {
            }
            invalidate();
        }

        /** Aplica a opacidade do botão flutuante (10%–100%) em tempo real. */
        private void applyButtonOpacity() {
            if (params == null || overlayView == null || windowManager == null) {
                return;
            }
            float opacity = Math.max(MainActivity.MIN_OPACITY,
                    Math.min(MainActivity.MAX_OPACITY, buttonOpacityPercent)) / 100f;
            if (Math.abs(params.alpha - opacity) < 0.001f) {
                invalidate();
                return;
            }
            params.alpha = opacity;
            try {
                windowManager.updateViewLayout(overlayView, params);
            } catch (Exception ignored) {
            }
            invalidate();
        }

        /** Mantém o botão totalmente dentro da área visível. */
        private void clampOverlayToScreen() {
            if (params == null) return;
            int[] screen = screenSize();
            int maxX = Math.max(0, screen[0] - params.width);
            int maxY = Math.max(0, screen[1] - params.height);
            params.x = Math.max(0, Math.min(params.x, maxX));
            params.y = Math.max(0, Math.min(params.y, maxY));
        }

        /** Disparo manual independente da chave automática. */
        private void fireHeadTrickNow() { fireHeadTrickNow(false, () -> {}); }

        /**
         * HEAD TRICK REAL 100% CAPA — sem simulação.
         * Injeta um swipe real de baixo para cima via Shizuku
         * (`input swipe` no shell privilegiado, UID shell/root).
         * Sem Shizuku conectado, NADA é injetado: só o aviso é exibido.
         * O Toast de sucesso só aparece quando o comando retorna código 0.
         */
        private void fireHeadTrickReal() {
            if (!viewAttached) return;
            if (!ShizukuHelper.isRemoteBound()) {
                boolean ready = ShizukuHelper.isReady(FloatingButtonService.this);
                if (ready) ShizukuHelper.bindRemoteService();
                Toast.makeText(FloatingButtonService.this, ready
                        ? "Conectando ao Shizuku… toque de novo em 1 segundo. Nenhum toque foi injetado ainda."
                        : "Shizuku não conectado: nenhum toque foi injetado. Conecte o Shizuku e tente de novo.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            int startX;
            int startY;
            int endX;
            int endY;
            if (capaEndX >= 0 && capaEndY >= 0) {
                endX = capaEndX;
                endY = capaEndY;
                startX = endX;
                startY = endY + Math.max(1, capaHeightPx);
            } else {
                int[] location = new int[2];
                getLocationOnScreen(location);
                startX = location[0] + getWidth() / 2;
                startY = location[1] + getHeight() / 2;
                endX = startX;
                endY = Math.max(0, startY - Math.max(1, capaHeightPx));
            }
            int duration = Math.max(1, capaDurationMs);
            final int fromX = startX, fromY = startY, toX = endX, toY = endY;
            injectThroughOverlay(done -> ShizukuHelper.injectCapaRealAsync(
                    fromX, fromY, toX, toY, duration,
                    (success, message) -> {
                        Toast.makeText(FloatingButtonService.this, message,
                                success ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
                        done.run();
                    }));
        }

        private void fireHeadTrickNow(boolean automatic, Runnable onComplete) {
            if (injecting || !viewAttached) { onComplete.run(); return; }
            if (!ShizukuHelper.isRemoteBound()) {
                boolean ready = ShizukuHelper.isReady(FloatingButtonService.this);
                if (ready) ShizukuHelper.bindRemoteService();
                // Sem Shizuku: nenhum toque é injetado (sem simulação visual).
                if (!automatic) {
                    Toast.makeText(FloatingButtonService.this, ready
                            ? "Conectando ao Shizuku. Tente disparar novamente."
                            : "Shizuku não conectado: nenhum toque foi injetado.", Toast.LENGTH_LONG).show();
                }
                onComplete.run();
                return;
            }
            int x = headTrickX;
            int y = headTrickY;
            if (x < 0 || y < 0) {
                int[] location = new int[2];
                getLocationOnScreen(location);
                x = location[0] + getWidth() / 2;
                y = location[1] + getHeight() / 2;
            }
            final int targetX = x, targetY = y;
            final int generation = autoTapGeneration;
            final java.util.function.BooleanSupplier canContinue = () -> !automatic
                    || (autoTapRunning && generation == autoTapGeneration);
            final int duration = headTrickDurationMs;
            final int times = Math.max(1, Math.min(10, headTrickRepeat));
            injectThroughOverlay(done -> ShizukuHelper.headTrickSequenceAsync(
                    targetX, targetY, duration, times, canContinue, done), onComplete, canContinue);
        }
        /**
         * Modo 100% Capa: dispara via Shizuku um swipe rápido de baixo para cima,
         * terminando na altura da capa (ponto final configurável). Injeção
         * real via shell do Shizuku; sem Shizuku, nada é injetado (sem simulação).
         */
        private void fireCapa() {
            if (!ShizukuHelper.isRemoteBound()) {
                boolean ready = ShizukuHelper.isReady(FloatingButtonService.this);
                if (ready) ShizukuHelper.bindRemoteService();
                Toast.makeText(FloatingButtonService.this, ready
                        ? "Conectando ao Shizuku. Repita o gesto."
                        : "Shizuku não conectado: nenhum toque foi injetado.", Toast.LENGTH_LONG).show();
                return;
            }
            int startX;
            int startY;
            int endX;
            int endY;
            if (capaEndX >= 0 && capaEndY >= 0) {
                // Ponto final fixo configurado pelo usuário.
                endX = capaEndX;
                endY = capaEndY;
                startX = endX;
                startY = endY + Math.max(1, capaHeightPx);
            } else {
                // Começa no centro do botão flutuante e sobe até a altura da capa.
                int[] location = new int[2];
                getLocationOnScreen(location);
                startX = location[0] + getWidth() / 2;
                startY = location[1] + getHeight() / 2;
                endX = startX;
                endY = Math.max(0, startY - Math.max(1, capaHeightPx));
            }
            int duration = Math.max(1, capaDurationMs);
            final int fromX = startX, fromY = startY, toX = endX, toY = endY;
            injectThroughOverlay(done -> ShizukuHelper.capaSwipeAsync(
                    fromX, fromY, toX, toY, duration, done));
        }

        /** Libera as janelas durante a injeção e restaura na thread principal. */
        private void injectThroughOverlay(java.util.function.Consumer<Runnable> submit) {
            injectThroughOverlay(submit, () -> {}, () -> true);
        }

        private void injectThroughOverlay(java.util.function.Consumer<Runnable> submit,
                                          Runnable completed,
                                          java.util.function.BooleanSupplier canContinue) {
            if (injecting || !viewAttached || overlayView != this || params == null) {
                completed.run();
                return;
            }
            injecting = true;
            final WindowManager.LayoutParams buttonParams = params;
            final int previousFlags = buttonParams.flags;
            final float previousAlpha = buttonParams.alpha;
            final ScrollView panel = quickPanelAttached ? quickPanelWindow : null;
            final WindowManager.LayoutParams panelParams = panel != null ? quickPanelParams : null;
            final int previousPanelFlags = panelParams != null ? panelParams.flags : 0;
            final float previousPanelAlpha = panelParams != null ? panelParams.alpha : 1f;
            Runnable restore = () -> mainHandler.post(() -> {
                injecting = false;
                if (viewAttached && overlayView == this && params == buttonParams) {
                    buttonParams.flags = previousFlags;
                    buttonParams.alpha = previousAlpha;
                    try { windowManager.updateViewLayout(this, buttonParams); } catch (Exception ignored) { }
                }
                if (panel != null && quickPanelAttached && quickPanelWindow == panel
                        && quickPanelParams == panelParams) {
                    panelParams.flags = previousPanelFlags;
                    panelParams.alpha = previousPanelAlpha;
                    try { windowManager.updateViewLayout(panel, panelParams); } catch (Exception ignored) { }
                }
                completed.run();
            });
            buttonParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            buttonParams.alpha = 0f;
            try {
                if (panelParams != null) {
                    panelParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
                    panelParams.alpha = 0f;
                    windowManager.updateViewLayout(panel, panelParams);
                }
                windowManager.updateViewLayout(this, buttonParams);
            } catch (Exception e) { restore.run(); return; }
            mainHandler.postDelayed(() -> {
                if (!viewAttached || overlayView != this || !canContinue.getAsBoolean()) {
                    restore.run(); return;
                }
                try { submit.accept(restore); } catch (Exception e) { restore.run(); }
            }, 50);
        }

        void setAccent(int color) {
            accent = color;
            invalidate();
        }

        private boolean onDragTouch(MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    touching = true;
                    initialX = params.x;
                    initialY = params.y;
                    initialTouchX = event.getRawX();
                    initialTouchY = event.getRawY();
                    touchDownTime = System.currentTimeMillis();
                    capaFired = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    // Reconhece a subida; executa depois que o dedo é levantado.
                    if (capaEnabled && !capaFired) {
                        float dy = event.getRawY() - initialTouchY;
                        float dx = event.getRawX() - initialTouchX;
                        if (dy < -dp(28) && Math.abs(dy) > Math.abs(dx) * 1.5f) {
                            capaFired = true;
                        }
                    }
                    // Trava ligada: não move o botão, mas ainda reconhece a subida.
                    if (!buttonLocked) {
                        params.x = (int) (initialX + (event.getRawX() - initialTouchX));
                        params.y = (int) (initialY + (event.getRawY() - initialTouchY));
                        clampOverlayToScreen();
                        try {
                            windowManager.updateViewLayout(overlayView, params);
                        } catch (Exception ignored) {
                        }
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    touching = false;
                    capaFired = false;
                    clampOverlayToScreen();
                    try {
                        windowManager.updateViewLayout(overlayView, params);
                    } catch (Exception ignored) {
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    touching = false;
                    float finalDx = event.getRawX() - initialTouchX;
                    float finalDy = event.getRawY() - initialTouchY;
                    if (capaEnabled && !capaFired && finalDy < -dp(28)
                            && Math.abs(finalDy) > Math.abs(finalDx) * 1.5f) {
                        capaFired = true;
                    }
                    if (capaFired) {
                        fireCapa();
                        return true;
                    }
                    float moved = Math.abs(event.getRawX() - initialTouchX)
                            + Math.abs(event.getRawY() - initialTouchY);
                    long pressedFor = System.currentTimeMillis() - touchDownTime;
                    if (moved < dp(12) && pressedFor < 350) {
                        toggleQuickPanel();
                    }
                    return true;
                default:
                    return false;
            }
        }

        private void pulse() {
            if (pulseAnimator != null && pulseAnimator.isRunning()) {
                pulseAnimator.cancel();
            }
            pulseAnimator = ValueAnimator.ofFloat(0f, 1f);
            pulseAnimator.setDuration(550);
            pulseAnimator.setInterpolator(new DecelerateInterpolator());
            pulseAnimator.addUpdateListener(animation -> {
                pulseProgress = (float) animation.getAnimatedValue();
                invalidate();
            });
            pulseAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    pulseProgress = -1f;
                    invalidate();
                }
            });
            pulseAnimator.start();
            performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(getWidth(), getHeight()) / 2f - dp(6);

            if (pulseProgress >= 0f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(accent);
                paint.setAlpha((int) (200 * (1f - pulseProgress)));
                float pulseRadius = radius + dp(4) + pulseProgress * dp(18);
                canvas.drawCircle(cx, cy, pulseRadius, paint);
                paint.setAlpha(255);
            }

            // Círculo translúcido
            paint.setStyle(Paint.Style.FILL);
            int translucent = Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent));
            paint.setColor(translucent);
            canvas.drawCircle(cx, cy, radius, paint);

            // Borda
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            paint.setColor(accent);
            canvas.drawCircle(cx, cy, radius, paint);

            // Ponto central
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(accent);
            canvas.drawCircle(cx, cy, dp(9), paint);

            // Selo de expandir no canto inferior direito
            float badge = dp(22);
            float left = getWidth() - badge - dp(1);
            float top = getHeight() - badge - dp(1);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(accent);
            canvas.drawRoundRect(left, top, left + badge, top + badge, dp(6), dp(6), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(Color.WHITE);
            float bx = left + badge * 0.28f;
            float by = top + badge * 0.72f;
            float ex = left + badge * 0.72f;
            float ey = top + badge * 0.28f;
            canvas.drawLine(bx, by, ex, ey, paint);
            canvas.drawLine(ex - badge * 0.22f, ey, ex, ey, paint);
            canvas.drawLine(ex, ey + badge * 0.22f, ex, ey, paint);
            canvas.drawLine(bx, by, bx + badge * 0.22f, by, paint);
            canvas.drawLine(bx, by + badge * 0.22f, bx, by, paint);
        }
    }
}
