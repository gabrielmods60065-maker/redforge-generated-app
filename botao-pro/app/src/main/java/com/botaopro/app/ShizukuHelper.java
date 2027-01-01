package com.botaopro.app;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteException;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

/**
 * Ponte entre o app e o Shizuku.
 *
 * Fluxo:
 * 1. O ShizukuProvider (declarado no manifesto) entrega o binder quando o
 *    serviço do Shizuku está rodando no aparelho.
 * 2. Pedimos a permissão do Shizuku com requestPermission().
 * 3. Com permissão, ligamos o HeadTrickUserService (processo remoto com
 *    privilégio de shell) e passamos a disparar tap/swipe por ele.
 *
 * Sem Shizuku instalado/rodando, tudo degrada com calma: o botão flutuante
 * continua funcionando no modo sobreposição (fallback).
 */
public class ShizukuHelper {

    public static final int REQUEST_CODE = 100;

    public static final String SHIZUKU_PACKAGE = "moe.shizuku.privileged.api";
    public static final String SHIZUKU_DOWNLOAD_URL = "https://shizuku.rikka.app/download/";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public enum Status {
        NOT_INSTALLED, NOT_RUNNING, PRE_V11, NO_PERMISSION, READY, ERROR
    }

    public interface Listener {
        void onStatusChanged(Status status, String message);
    }

    /** Resultado real de uma injeção: sucesso só quando o comando `input` retorna 0. */
    public interface InjectCallback {
        void onResult(boolean success, String message);
    }

    private static volatile IHeadTrickService remoteService;
    private static volatile boolean binding = false;
    private static Listener listener;

    private static final Shizuku.OnBinderReceivedListener BINDER_RECEIVED =
            () -> notifyStatus();

    private static final Shizuku.OnBinderDeadListener BINDER_DEAD = () -> {
        remoteService = null;
        binding = false;
        notifyStatus();
    };

    private static final Shizuku.OnRequestPermissionResultListener PERMISSION_RESULT =
            (requestCode, grantResult) -> {
                if (requestCode == REQUEST_CODE
                        && grantResult == PackageManager.PERMISSION_GRANTED) {
                    bindRemoteService();
                }
                notifyStatus();
            };

    private static final ServiceConnection SERVICE_CONNECTION = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            binding = false;
            if (binder != null && binder.pingBinder()) {
                remoteService = IHeadTrickService.Stub.asInterface(binder);
            }
            notifyStatus();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            remoteService = null;
            binding = false;
            notifyStatus();
        }
    };

    /** Registrar uma vez, no início da MainActivity. */
    public static void init(Listener statusListener) {
        listener = statusListener;
        try {
            Shizuku.addBinderReceivedListenerSticky(BINDER_RECEIVED);
            Shizuku.addBinderDeadListener(BINDER_DEAD);
            Shizuku.addRequestPermissionResultListener(PERMISSION_RESULT);
        } catch (Throwable ignored) {
            // API indisponível: o fallback de overlay segue funcionando.
        }
    }

    public static void release() {
        try {
            Shizuku.removeBinderReceivedListener(BINDER_RECEIVED);
            Shizuku.removeBinderDeadListener(BINDER_DEAD);
            Shizuku.removeRequestPermissionResultListener(PERMISSION_RESULT);
        } catch (Throwable ignored) {
        }
        listener = null;
    }

    public static boolean isShizukuInstalled(Context context) {
        try {
            context.getPackageManager().getPackageInfo(SHIZUKU_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static Status getStatus(Context context) {
        if (!isShizukuInstalled(context)) {
            return Status.NOT_INSTALLED;
        }
        try {
            if (!Shizuku.pingBinder()) {
                return Status.NOT_RUNNING;
            }
            if (Shizuku.isPreV11()) {
                return Status.PRE_V11;
            }
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                return Status.NO_PERMISSION;
            }
            return Status.READY;
        } catch (Throwable t) {
            return Status.ERROR;
        }
    }

    public static String statusLabel(Status status) {
        switch (status) {
            case READY:
                return "Shizuku conectado";
            case NO_PERMISSION:
                return "Shizuku ativo — falta autorizar";
            case NOT_RUNNING:
                return "Shizuku não está rodando";
            case PRE_V11:
                return "Shizuku muito antigo — atualize o app Shizuku";
            case ERROR:
                return "Shizuku: erro ao verificar";
            case NOT_INSTALLED:
            default:
                return "Shizuku não detectado";
        }
    }

    public static boolean isReady(Context context) {
        return getStatus(context) == Status.READY;
    }

    public static boolean isRemoteBound() {
        return remoteService != null;
    }

    /**
     * Pede a permissão do Shizuku. Se o app Shizuku não estiver instalado,
     * abre a página oficial de download. Se estiver instalado mas parado,
     * abre o app Shizuku para o usuário iniciar o serviço.
     * Retorna true quando o pedido de permissão foi disparado.
     */
    public static boolean requestPermissionOrGuide(Context context) {
        Status status = getStatus(context);
        switch (status) {
            case NOT_INSTALLED: {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(SHIZUKU_DOWNLOAD_URL));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    context.startActivity(intent);
                } catch (Exception ignored) {
                    Toast.makeText(context,
                            "Instale o Shizuku: " + SHIZUKU_DOWNLOAD_URL,
                            Toast.LENGTH_LONG).show();
                }
                return false;
            }
            case NOT_RUNNING: {
                Intent launch = context.getPackageManager()
                        .getLaunchIntentForPackage(SHIZUKU_PACKAGE);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(launch);
                    Toast.makeText(context,
                            "Abra o Shizuku e toque em Iniciar",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(context,
                            "Abra o app Shizuku e inicie o serviço",
                            Toast.LENGTH_LONG).show();
                }
                return false;
            }
            case PRE_V11:
                Toast.makeText(context,
                        "Atualize o app Shizuku para continuar",
                        Toast.LENGTH_LONG).show();
                return false;
            case READY:
                bindRemoteService();
                return true;
            case NO_PERMISSION:
            default:
                try {
                    if (Shizuku.shouldShowRequestPermissionRationale()) {
                        Toast.makeText(context,
                                "Permissão negada antes. Autorize o Botão PRO dentro do Shizuku.",
                                Toast.LENGTH_LONG).show();
                        return false;
                    }
                    Shizuku.requestPermission(REQUEST_CODE);
                    return true;
                } catch (Throwable t) {
                    return false;
                }
        }
    }

    /** Liga o serviço remoto (UserService) que executa os toques. */
    public static void bindRemoteService() {
        if (remoteService != null || binding) {
            return;
        }
        try {
            if (!isBinderAlive()) {
                return;
            }
            binding = true;
            Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
                    new ComponentName(HeadTrickUserService.class.getPackage().getName(),
                            HeadTrickUserService.class.getName()))
                    .daemon(true)
                    .processNameSuffix("headtrick")
                    .debuggable(false)
                    .version(BuildConfig.VERSION_CODE);
            Shizuku.bindUserService(args, SERVICE_CONNECTION);
        } catch (Throwable t) {
            binding = false;
            notifyStatus();
        }
    }

    private static boolean isBinderAlive() {
        try {
            return Shizuku.pingBinder() && !Shizuku.isPreV11()
                    && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Dispara o toque do Head Trick pelo shell do Shizuku. Retorna na hora. */
    public static void tapAsync(final int x, final int y) {
        EXECUTOR.execute(() -> {
            IHeadTrickService service = remoteService;
            if (service == null) {
                bindRemoteService();
                return;
            }
            try {
                service.tap(x, y);
            } catch (RemoteException e) {
                remoteService = null;
                notifyStatus();
            }
        });
    }

    /** Dispara o swipe (toque com duração) do Head Trick pelo Shizuku. */
    public static void swipeAsync(final int x1, final int y1,
                                  final int x2, final int y2,
                                  final int durationMs) {
        EXECUTOR.execute(() -> {
            IHeadTrickService service = remoteService;
            if (service == null) {
                bindRemoteService();
                return;
            }
            try {
                service.swipe(x1, y1, x2, y2, durationMs);
            } catch (RemoteException e) {
                remoteService = null;
                notifyStatus();
            }
        });
    }

    /** Executa os toques em sequência e devolve a conclusão para a thread principal. */
    public static void headTrickSequenceAsync(int x, int y, int durationMs,
                                              int repeat, Runnable onComplete) {
        headTrickSequenceAsync(x, y, durationMs, repeat, () -> true, onComplete);
    }

    public static void headTrickSequenceAsync(int x, int y, int durationMs,
                                              int repeat, java.util.function.BooleanSupplier canContinue,
                                              Runnable onComplete) {
        EXECUTOR.execute(() -> {
            try {
                IHeadTrickService service = remoteService;
                if (service == null) {
                    bindRemoteService();
                } else {
                    for (int i = 0; i < repeat && canContinue.getAsBoolean(); i++) {
                        if (durationMs <= 0) service.tap(x, y);
                        else service.swipe(x, y, x, y, durationMs);
                    }
                }
            } catch (RemoteException e) {
                remoteService = null;
                notifyStatus();
            } finally {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(onComplete);
            }
        });
    }

    /** Executa o gesto e avisa a thread principal quando o comando terminar. */
    public static void capaSwipeAsync(int x1, int y1, int x2, int y2,
                                      int durationMs, Runnable onComplete) {
        EXECUTOR.execute(() -> {
            try {
                IHeadTrickService service = remoteService;
                if (service == null) bindRemoteService();
                else service.swipe(x1, y1, x2, y2, durationMs);
            } catch (RemoteException e) {
                remoteService = null;
                notifyStatus();
            } finally {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(onComplete);
            }
        });
    }

    /**
     * Head Trick REAL 100% Capa: injeta um swipe de baixo para cima pelo
     * UserService do Shizuku (`input swipe` no shell privilegiado).
     * O callback só reporta sucesso quando o comando retorna código 0 —
     * sem Shizuku conectado, nada é injetado e o callback recebe a falha.
     */
    public static void injectCapaRealAsync(int x1, int y1, int x2, int y2,
                                           int durationMs, InjectCallback callback) {
        EXECUTOR.execute(() -> {
            boolean ok = false;
            String message;
            try {
                IHeadTrickService service = remoteService;
                if (service == null) {
                    message = "Shizuku não conectado — nenhum toque foi injetado.";
                } else {
                    ok = service.swipe(x1, y1, x2, y2, Math.max(1, durationMs));
                    message = ok
                            ? "Head Trick real disparado: swipe " + x1 + "," + y1
                                    + " → " + x2 + "," + y2 + " (" + Math.max(1, durationMs) + " ms)"
                            : "O comando input swipe retornou erro no shell do Shizuku.";
                }
            } catch (RemoteException e) {
                remoteService = null;
                notifyStatus();
                message = "Falha na comunicação com o Shizuku — reconecte e tente de novo.";
            }
            final boolean success = ok;
            final String resultMessage = message;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(
                    () -> callback.onResult(success, resultMessage));
        });
    }

    /** Toque (tap) real pelo Shizuku, com callback de sucesso/erro. */
    public static void injectTapRealAsync(int x, int y, InjectCallback callback) {
        EXECUTOR.execute(() -> {
            boolean ok = false;
            String message;
            try {
                IHeadTrickService service = remoteService;
                if (service == null) {
                    message = "Shizuku não conectado — nenhum toque foi injetado.";
                } else {
                    ok = service.tap(x, y);
                    message = ok
                            ? "Toque real disparado em " + x + ", " + y
                            : "O comando input tap retornou erro no shell do Shizuku.";
                }
            } catch (RemoteException e) {
                remoteService = null;
                notifyStatus();
                message = "Falha na comunicação com o Shizuku — reconecte e tente de novo.";
            }
            final boolean success = ok;
            final String resultMessage = message;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(
                    () -> callback.onResult(success, resultMessage));
        });
    }

    private static void notifyStatus() {
        Listener current = listener;
        if (current == null) {
            return;
        }
        // O callback pode vir de qualquer thread; quem escuta atualiza a UI.
        Status status;
        try {
            status = isBinderAlive() ? Status.READY : Status.NO_PERMISSION;
            if (remoteService != null) {
                status = Status.READY;
            }
        } catch (Throwable t) {
            status = Status.ERROR;
        }
        current.onStatusChanged(status, statusLabel(status));
    }

    /** Versão usada pela tela: recomputa o status completo com o Context. */
    public static void refreshStatus(Context context) {
        Listener current = listener;
        if (current == null) {
            return;
        }
        Status status = getStatus(context);
        if (status == Status.READY && remoteService == null) {
            bindRemoteService();
        }
        current.onStatusChanged(status, statusLabel(status));
    }

    public static String privilegeLabel() {
        try {
            if (Shizuku.pingBinder()) {
                int uid = Shizuku.getUid();
                if (uid == 0) {
                    return "root";
                }
                if (uid == 2000) {
                    return "shell (ADB)";
                }
                return "uid " + uid;
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    public static int sdkVersion() {
        return Build.VERSION.SDK_INT;
    }
}
