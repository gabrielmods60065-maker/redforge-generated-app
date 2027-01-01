# Botão PRO

App Android inspirado nas capturas do "Botão PRO": tela principal preta com botão circular central e seletor de tema, botão flutuante translúcido arrastável sobre outros apps e tela Premium "Comece Como um Profissional".

## Como ativar o botão flutuante

1. Abra o app e toque em **Tap here to activate** (ou no botão circular central).
2. Na primeira vez, toque em **Permitir exibição sobre outros apps** e habilite a permissão do Botão PRO nas configurações do Android.
3. Volte ao app e ative novamente — o botão flutuante aparece sobre outros apps.
4. Arraste o botão para onde quiser; toque nele para disparar o pulso. Toque longo não é necessário.
5. Para trocar a cor, use o seletor **Color theme** na tela principal — o botão flutuante muda na hora.
6. Para desligar, volte ao app e desative o interruptor (ou o botão central).

## Build

Build em nuvem via GitHub Actions (`.github/workflows/build.yml`): a cada push na `main`, gera o APK release assinado e publica na Release `v1.0`. Também é possível rodar manualmente em Actions → Build Botao PRO APK → Run workflow.

Localmente (com Android SDK instalado): `./gradlew assembleRelease` — o APK sai em `app/build/outputs/apk/release/app-release.apk`, já assinado e instalável direto no celular, sem PC.

Package: `com.botaopro.app` · minSdk 26 · targetSdk 36 · Java 17 · Gradle 8.9 / AGP 8.7.3.

## Observações

- A tela Premium é demonstrativa (espelha as capturas, com a tabela de recursos e o botão "START WITH 0 BRL"). Neste APK todas as ferramentas aparecem liberadas — não há cobrança nem anúncios reais.
- O banner "Bônus de boas-vindas R$ 28,00" é apenas visual, igual às capturas.

## Shizuku + Head Trick (v1.1)

O botão flutuante vira o **Head Trick**: ao tocar nele (toque curto), o app dispara
`input tap`/`input swipe` pelo shell privilegiado do Shizuku, sem root — funciona
sobre outros apps e jogos. Sem Shizuku, ele volta ao comportamento anterior
(pulso visual no modo sobreposição), sem travar.

### Como ativar o Shizuku no celular

1. Instale o app **Shizuku** (moe.shizuku.privileged.api) — download oficial em
   https://shizuku.rikka.app/download/ (também há na Play Store e no F-Droid).
2. Abra o Shizuku e inicie o serviço:
   - Android 11 ou superior: use a **Depuração sem fio** dentro do próprio app
     Shizuku (parear com o código), sem precisar de PC.
   - Android mais antigo: inicie via ADB no PC uma vez (o app mostra o comando).
   - Com root, o Shizuku também inicia direto pelo app.
3. Abra o Botão PRO e toque em **Conectar / autorizar o Shizuku**. Autorize na
   tela do Shizuku. O card mostra o status ("Shizuku conectado (shell ADB)" ou "(root)").
4. Ative o botão flutuante normalmente ("Tap here to activate" + permissão de
   sobreposição) e toque nele para disparar o Head Trick.

### Configurar o Head Trick

No card "Shizuku · Head Trick" da tela principal:

- **Configurar Head Trick**: posição X/Y do toque (vazio = centro do botão
  flutuante), duração do toque em ms (0 = tap instantâneo; padrão 90 ms) e
  repetições (1–10x).
- **Testar Head Trick agora**: dispara o toque na hora, para conferir a posição.

Observação: o Shizuku precisa ser reiniciado a cada reinicialização do celular
(sem root/ADB). É o comportamento padrão do próprio Shizuku.

## Modo 100% Capa (v1.2)

Com o Shizuku conectado, arrastar **para cima** a partir do botão flutuante
dispara o 100% Capa: um `input swipe` rápido e curto de baixo para cima,
terminando na altura da capa — pensado para a mira subir direto na cabeça.
O gesto dispara uma vez por arrastada; o toque curto continua disparando o
Head Trick normal. Sem Shizuku, fica só o pulso visual (fallback).

- Liga/desliga no interruptor **Modo 100% Capa** do card "Shizuku · Head Trick"
  na tela principal (vem ligado por padrão).
- Ajustes em **Configurar Head Trick + 100% Capa**: altura da subida em pixels
  (padrão 220), duração do swipe em ms (padrão 80 ms, rápido) e ponto final
  X/Y fixo opcional (vazio = termina a altura configurada acima do centro do
  botão flutuante).
- **Testar 100% Capa agora** dispara o gesto na hora para conferir a mira.

O Gofile continua sendo só o canal de download do APK — o app não abre o
Gofile sozinho.
