package com.botaopro.app;

import android.os.RemoteException;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Serviço remoto do Shizuku: roda em processo separado, com identidade de
 * shell (UID 2000) ou root (UID 0). É aqui que o comando `input` é executado
 * de verdade — por isso o toque funciona até sobre outros apps e jogos,
 * sem precisar de root no aparelho do usuário.
 *
 * O construtor sem argumentos é obrigatório para o Shizuku instanciar a classe.
 */
public class HeadTrickUserService extends IHeadTrickService.Stub {

    private static final String TAG = "HeadTrickUserService";

    public HeadTrickUserService() {
        Log.i(TAG, "constructor");
    }

    @Override
    public void destroy() {
        Log.i(TAG, "destroy");
        System.exit(0);
    }

    @Override
    public void exit() {
        destroy();
    }

    @Override
    public String ping() throws RemoteException {
        return "uid=" + android.os.Process.myUid()
                + ", pid=" + android.os.Process.myPid();
    }

    @Override
    public boolean tap(int x, int y) throws RemoteException {
        return runShell("input tap " + x + " " + y);
    }

    @Override
    public boolean swipe(int x1, int y1, int x2, int y2, int durationMs)
            throws RemoteException {
        int duration = Math.max(1, durationMs);
        return runShell("input swipe " + x1 + " " + y1 + " " + x2 + " " + y2 + " " + duration);
    }

    @Override
    public boolean shell(String command) throws RemoteException {
        if (command == null || command.trim().isEmpty()) {
            return false;
        }
        return runShell(command.trim());
    }

    private boolean runShell(String command) {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"sh", "-c", command});
            // Drena a saída para o processo não travar em buffer cheio.
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                Log.d(TAG, line);
            }
            int code = process.waitFor();
            return code == 0;
        } catch (Exception e) {
            Log.e(TAG, "Falha ao executar: " + command, e);
            return false;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }
}
