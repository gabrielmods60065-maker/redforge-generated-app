import 'package:flutter/material.dart';

void main() {
  runApp(const HeadTrickApp());
}

class HeadTrickApp extends StatelessWidget {
  const HeadTrickApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Botao Head Trick FF 2027',
      debugShowCheckedModeBanner: false,
      themeMode: ThemeMode.dark,
      darkTheme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.dark,
        scaffoldBackgroundColor: Colors.black,
        colorScheme: const ColorScheme.dark(
          primary: Colors.red,
          surface: Colors.black,
          onSurface: Colors.white,
        ),
      ),
      home: const HeadTrickHomeScreen(),
    );
  }
}

class HeadTrickHomeScreen extends StatefulWidget {
  const HeadTrickHomeScreen({super.key});

  @override
  State<HeadTrickHomeScreen> createState() => _HeadTrickHomeScreenState();
}

class _HeadTrickHomeScreenState extends State<HeadTrickHomeScreen> {
  bool _isActive = false;
  double _buttonSize = 140.0;
  bool _showCrosshair = false;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Colors.black,
        title: const Text(
          'HEAD TRICK FF 2027',
          style: TextStyle(
            color: Colors.red,
            fontWeight: FontWeight.bold,
            letterSpacing: 2.0,
          ),
        ),
        centerTitle: true,
        elevation: 0,
      ),
      body: Stack(
        children: [
          // Conteúdo Principal
          SafeArea(
            child: Padding(
              padding: const EdgeInsets.all(24.0),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  const Spacer(),
                  // Botão Circular Grande e Centralizado
                  Center(
                    child: GestureDetector(
                      onTap: () {
                        setState(() {
                          _isActive = !_isActive;
                        });
                        ScaffoldMessenger.of(context).showSnackBar(
                          SnackBar(
                            content: Text(
                              _isActive
                                  ? 'HEAD TRICK ATIVADO!'
                                  : 'HEAD TRICK DESATIVADO',
                              style: const TextStyle(fontWeight: FontWeight.bold),
                            ),
                            backgroundColor: _isActive ? Colors.green : Colors.red,
                            duration: const Duration(seconds: 1),
                          ),
                        );
                      },
                      child: AnimatedContainer(
                        duration: const Duration(milliseconds: 300),
                        width: _buttonSize,
                        height: _buttonSize,
                        decoration: BoxDecoration(
                          shape: BoxShape.circle,
                          color: _isActive ? Colors.green : Colors.black,
                          border: Border.all(
                            color: _isActive ? Colors.greenAccent : Colors.red,
                            width: 5,
                          ),
                          boxShadow: [
                            BoxShadow(
                              color: (_isActive ? Colors.green : Colors.red)
                                  .withValues(alpha: 0.6),
                              blurRadius: 20,
                              spreadRadius: 2,
                            ),
                          ],
                        ),
                        child: Center(
                          child: Padding(
                            padding: const EdgeInsets.all(12.0),
                            child: Text(
                              _isActive ? 'ATIVO' : 'ATIVAR\nHEAD TRICK',
                              textAlign: TextAlign.center,
                              style: TextStyle(
                                color: Colors.white,
                                fontSize: _buttonSize * 0.13,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                  const Spacer(),
                  // Controle deslizante para ajustar o tamanho do botão
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                    decoration: BoxDecoration(
                      color: Colors.grey[900],
                      borderRadius: BorderRadius.circular(12),
                      border: Border.all(color: Colors.red.withValues(alpha: 0.3)),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            const Text(
                              'Tamanho do Botão:',
                              style: TextStyle(color: Colors.white70, fontSize: 14),
                            ),
                            Text(
                              '${_buttonSize.toInt()} px',
                              style: const TextStyle(
                                color: Colors.red,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ],
                        ),
                        Slider(
                          value: _buttonSize,
                          min: 100.0,
                          max: 220.0,
                          activeColor: Colors.red,
                          inactiveColor: Colors.grey[800],
                          onChanged: (value) {
                            setState(() {
                              _buttonSize = value;
                            });
                          },
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 16),
                  // Opção para ativar mira fixa circular vermelha
                  SwitchListTile(
                    title: const Text(
                      'Ativar Mira Fixa',
                      style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold),
                    ),
                    subtitle: const Text(
                      'Exibe mira centralizada na tela',
                      style: TextStyle(color: Colors.white54, fontSize: 12),
                    ),
                    value: _showCrosshair,
                    activeThumbColor: Colors.red,
                    tileColor: Colors.grey[900],
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                      side: BorderSide(color: Colors.red.withValues(alpha: 0.3)),
                    ),
                    onChanged: (value) {
                      setState(() {
                        _showCrosshair = value;
                      });
                    },
                  ),
                  const SizedBox(height: 16),
                ],
              ),
            ),
          ),
          // Mira Fixa Circular Vermelha no Centro da Tela
          if (_showCrosshair)
            IgnorePointer(
              child: Center(
                child: Container(
                  width: 24,
                  height: 24,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    border: Border.all(
                      color: Colors.red,
                      width: 2.5,
                    ),
                  ),
                  child: Center(
                    child: Container(
                      width: 4,
                      height: 4,
                      decoration: const BoxDecoration(
                        shape: BoxShape.circle,
                        color: Colors.red,
                      ),
                    ),
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}
