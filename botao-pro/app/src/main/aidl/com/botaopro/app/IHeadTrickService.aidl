package com.botaopro.app;

// Serviço remoto executado pelo Shizuku (privilégio shell/root) em processo separado.
// O código de transação 16777114 é reservado pelo servidor do Shizuku para o método destroy.
interface IHeadTrickService {
    void destroy() = 16777114;
    void exit() = 1;
    String ping() = 2;
    boolean tap(int x, int y) = 3;
    boolean swipe(int x1, int y1, int x2, int y2, int durationMs) = 4;
    boolean shell(String command) = 5;
}
