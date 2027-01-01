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
