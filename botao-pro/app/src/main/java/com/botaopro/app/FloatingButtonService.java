package com.botaopro.app;

import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;


public class FloatingButtonService extends Service {

    public static final String ACTION_START = "com.botaopro.app.START";
    public static final String ACTION_STOP = "com.botaopro.app.STOP";
    public static final String ACTION_UPDATE_COLOR = "com.botaopro.app.UPDATE_COLOR";
    public static final String ACTION_UPDATE_HEAD_TRICK = "com.botaopro.app.UPDATE_HEAD_TRICK";
    public static final String ACTION_UPDATE_BUTTON_SETTINGS = "com.botaopro.app.UPDATE_BUTTON_SETTINGS";
    public static final String EXTRA_COLOR = "extra_color";

    private static final String CHANNEL_ID = "botao_pro_flutuante";
    private static final int NOTIFICATION_ID = 1001;

    private WindowManager windowManager;
    private OverlayView overlayView;
    private WindowManager.LayoutParams params;
    private boolean viewAttached = false;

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
            return START_STICKY;
        }

        attachOverlay(color);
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
        try {
            windowManager.addView(overlayView, params);
            viewAttached = true;
        } catch (Exception ignored) {
            viewAttached = false;
        }
    }

    private void removeOverlay() {
        if (viewAttached && overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (Exception ignored) {
            }
            viewAttached = false;
            overlayView = null;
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
        private boolean injecting = false;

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
            applyButtonSize();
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
            try {
                windowManager.updateViewLayout(overlayView, params);
            } catch (Exception ignored) {
            }
            invalidate();
        }

        /** Dispara o Head Trick: via Shizuku quando disponível; senão, só o pulso visual. */
        private void fireHeadTrick() {
            pulse();
            if (ShizukuHelper.isRemoteBound()) {
                int x = headTrickX;
                int y = headTrickY;
                if (x < 0 || y < 0) {
                    int[] location = new int[2];
                    getLocationOnScreen(location);
                    x = location[0] + getWidth() / 2;
                    y = location[1] + getHeight() / 2;
                }
                final int targetX = x;
                final int targetY = y;
                final int duration = headTrickDurationMs;
                final int times = Math.max(1, Math.min(10, headTrickRepeat));
                injectThroughOverlay(done -> ShizukuHelper.headTrickSequenceAsync(
                        targetX, targetY, duration, times, done));
            }
            // Sem Shizuku: fallback gracioso — pulso visual + vibração, sem travar.
        }
        /**
         * Modo 100% Capa: dispara via Shizuku um swipe rápido de baixo para cima,
         * terminando na altura da capa (ponto final configurável). Sem Shizuku,
         * fica só no pulso visual (fallback gracioso, sem travar).
         */
        private void fireCapa() {
            pulse();
            if (!ShizukuHelper.isRemoteBound()) {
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

        /** Libera a área do overlay enquanto o Shizuku envia o toque ao app abaixo. */
        private void injectThroughOverlay(java.util.function.Consumer<Runnable> submit) {
            if (injecting || !viewAttached || overlayView != this || params == null) return;
            injecting = true;
            final int previousFlags = params.flags;
            final float previousAlpha = params.alpha;
            Runnable restore = () -> {
                injecting = false;
                if (!viewAttached || overlayView != this || params == null) return;
                params.flags = previousFlags;
                params.alpha = previousAlpha;
                try { windowManager.updateViewLayout(this, params); }
                catch (Exception ignored) { }
            };
            params.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            params.alpha = 0f;
            try {
                windowManager.updateViewLayout(this, params);
            } catch (Exception e) {
                restore.run();
                return;
            }
            postDelayed(() -> {
                if (!viewAttached || overlayView != this) {
                    restore.run();
                    return;
                }
                try { submit.accept(restore); }
                catch (Exception e) { restore.run(); }
            }, 50);
        }

        void setAccent(int color) {
            accent = color;
            invalidate();
        }

        private boolean onDragTouch(MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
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
                        try {
                            windowManager.updateViewLayout(overlayView, params);
                        } catch (Exception ignored) {
                        }
                    }
                    return true;
                case MotionEvent.ACTION_UP:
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
                        fireHeadTrick();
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
            int translucent = Color.argb(70, Color.red(accent), Color.green(accent), Color.blue(accent));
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
