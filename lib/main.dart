import 'package:flutter/material.dart';

void main() {
  runApp(const HeadTrickApp());
}

class HeadTrickApp extends StatelessWidget {
  const HeadTrickApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Head Trick Ativo',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.dark,
        scaffoldBackgroundColor: Colors.black,
        colorScheme: const ColorScheme.dark(
          primary: Colors.red,
          surface: Colors.black,
        ),
      ),
      home: const HomeScreen(),
    );
  }
}

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  bool _isActive = false;
  double _buttonSize = 140.0;
  bool _showCrosshair = false;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('HEAD TRICK CONTROLLER'),
        centerTitle: true,
        backgroundColor: Colors.black,
        foregroundColor: Colors.red,
      ),
      body: Stack(
        children: [
          Center(
            child: Padding(
              padding: const EdgeInsets.all(24.0),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  GestureDetector(
                    onTap: () {
                      setState(() {
                        _isActive = !_isActive;
                      });
                    },
                    child: AnimatedContainer(
                      duration: const Duration(milliseconds: 300),
                      width: _buttonSize,
                      height: _buttonSize,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: _isActive ? Colors.green : Colors.red,
                        boxShadow: [
                          BoxShadow(
                            color: (_isActive ? Colors.green : Colors.red).withValues(alpha: 0.6),
                            blurRadius: 20,
                            spreadRadius: 5,
                          ),
                        ],
                      ),
                      child: Center(
                        child: Text(
                          _isActive ? 'ATIVO' : 'ATIVAR\nHEAD TRICK',
                          textAlign: TextAlign.center,
                          style: const TextStyle(
                            color: Colors.white,
                            fontWeight: FontWeight.bold,
                            fontSize: 16,
                          ),
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 48),
                  const Text(
                    'Ajustar Tamanho do Botão',
                    style: TextStyle(color: Colors.grey, fontSize: 14),
                  ),
                  Slider(
                    value: _buttonSize,
                    min: 100.0,
                    max: 220.0,
                    activeColor: Colors.red,
                    inactiveColor: Colors.grey,
                    onChanged: (value) {
                      setState(() {
                        _buttonSize = value;
                      });
                    },
                  ),
                  const SizedBox(height: 24),
                  SwitchListTile(
                    title: const Text('Ativar Mira Fixa'),
                    subtitle: const Text('Exibe mira vermelha central'),
                    value: _showCrosshair,
                    activeThumbColor: Colors.red,
                    onChanged: (value) {
                      setState(() {
                        _showCrosshair = value;
                      });
                    },
                  ),
                ],
              ),
            ),
          ),
          if (_showCrosshair)
            Center(
              child: IgnorePointer(
                child: Container(
                  width: 16,
                  height: 16,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    border: Border.all(color: Colors.red, width: 2),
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