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

## Gofile (v1.2)

Ao abrir o Botão PRO, o app manda direto para https://gofile.io no navegador
(só na abertura — ao voltar do navegador para o app, ele não redireciona de
novo, sem loop). Na tela principal há o botão vermelho **Abrir Gofile** e o
banner do topo também é clicável para o mesmo destino, para voltar ao site
quando quiser. Se não houver navegador no aparelho, o app avisa e continua
aberto na tela principal.
