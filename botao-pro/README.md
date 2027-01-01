# Botão PRO

App Android inspirado nas capturas do "Botão PRO": tela principal preta com botão circular central e seletor de tema, botão flutuante translúcido arrastável sobre outros apps e tela Premium "Comece Como um Profissional".

## Como ativar o botão flutuante

1. Abra o app e toque em **Tap here to activate** (ou no botão circular central).
2. Na primeira vez, toque em **Permitir exibição sobre outros apps** e habilite a permissão do Botão PRO nas configurações do Android.
3. Volte ao app e ative novamente — o botão flutuante aparece sobre outros apps.
4. Arraste o botão para onde quiser. Um toque rápido abre o painel de atalhos; arrastar para cima continua disparando o 100% Capa.
5. Para trocar a cor, use o seletor **Color theme** na tela principal — o botão flutuante muda na hora.
6. Para desligar, volte ao app e desative o interruptor (ou o botão central).

## Build

Build em nuvem via GitHub Actions (`.github/workflows/botao-pro.yml`): a cada push relevante na `main`, gera o APK release assinado e publica na Release configurada. Também é possível rodar manualmente em Actions → Build Botao PRO APK → Run workflow.

O build release exige as variáveis de ambiente de assinatura configuradas pelo workflow. O usuário não precisa de computador para instalar o APK.

Package: `com.botaopro.app` · minSdk 26 · targetSdk 36 · Java 17 · Gradle 8.9 / AGP 8.7.3.

## Observações

- A tela Premium é demonstrativa (espelha as capturas, com a tabela de recursos e o botão "START WITH 0 BRL"). Neste APK todas as ferramentas aparecem liberadas — não há cobrança nem anúncios reais.
- O banner "Bônus de boas-vindas R$ 28,00" é apenas visual, igual às capturas.

## Shizuku + Head Trick (v1.1)

O botão flutuante vira o **Head Trick**: o atalho Toque automático do painel dispara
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
   sobreposição), abra o painel com um toque rápido e use Toque automático.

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
O gesto dispara uma vez por arrastada; o toque rápido no botão abre o painel
de atalhos. Sem Shizuku, fica só o pulso visual (fallback).

- Liga/desliga no interruptor **Modo 100% Capa** do card "Shizuku · Head Trick"
  na tela principal (vem ligado por padrão).
- Ajustes em **Configurar Head Trick + 100% Capa**: altura da subida em pixels
  (padrão 220), duração do swipe em ms (padrão 80 ms, rápido) e ponto final
  X/Y fixo opcional (vazio = termina a altura configurada acima do centro do
  botão flutuante).
- **Testar 100% Capa agora** dispara o gesto na hora para conferir a mira.

O Gofile continua sendo só o canal de download do APK — o app não abre o
Gofile sozinho.

## Tamanho do botão e "Travar posição" (v1.3; cartão dedicado na v1.5)

Logo abaixo da seção **Color theme**, a tela principal tem o cartão
**"Ajustes do Botão Flutuante"** com exatamente duas opções:

- **Slider "Tamanho do botão"**: de 30dp a 120dp (padrão 76dp), mostrando o
  valor atual ao lado (ex.: "80 dp"). Muda o tamanho do botão flutuante em
  tempo real via `WindowManager.updateViewLayout`, sem precisar
  desativar/ativar, e fica salvo.
- **Switch "Travar posição"**: quando ligado, o arrastar do botão flutuante é
  bloqueado — ele não sai mais do lugar durante o uso. O clique curto abre o
  painel e o gesto de subir (100% Capa) continua funcionando.
  Desligado, volta a arrastar normalmente. O estado fica salvo e sincronizado
  com a trava do painel flutuante (mesma preferência).

A partir da v1.3 o APK usa uma chave de assinatura privada guardada nos
segredos do GitHub Actions. Próximas versões assinadas com essa mesma chave
podem ser instaladas por cima. A v1.2 usou outra chave, portanto precisa ser
desinstalada uma vez para instalar a v1.3; isso apaga os dados do app.

## Painel flutuante (v1.4)

Um toque rápido no botão flutuante abre um painel compacto ao lado dele.
Arraste pela barra superior para mover o painel; o botão minimizar o fecha
sem desligar o botão flutuante.

- **Toque automático**: começa desligado. Quando ligado, repete a sequência
  configurada com pausa de 1 segundo após cada conclusão; ao desligar, não inicia
  novas sequências e interrompe entre os toques. O estado fica salvo. **Disparar**
  executa uma sequência manual, independentemente da chave. Sem Shizuku, o
  fallback é apenas visual e não injeta toques.
- **Tamanho do botão**: botões − e + de 30dp a 120dp, sincronizados com a
  tela principal.
- **Travar botão**: impede mover o botão flutuante; o painel continua
  acessível e pode ser arrastado pela própria barra.
- **Minimizar**: recolhe o painel de volta ao botão flutuante.

O gesto de arrastar para cima a partir do botão flutuante continua sendo o
100% Capa.
