import 'package:flutter/material.dart';

void main() {
  runApp(const HeadTrikApp());
}

class HeadTrikApp extends StatelessWidget {
  const HeadTrikApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'botão Head trik',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        brightness: Brightness.dark,
        scaffoldBackgroundColor: Colors.black,
        primaryColor: Colors.red,
        useMaterial3: true,
      ),
      home: const HeadTrikHomePage(),
    );
  }
}

class HeadTrikHomePage extends StatefulWidget {
  const HeadTrikHomePage({super.key});

  @override
  State<HeadTrikHomePage> createState() => _HeadTrikHomePageState();
}

class _HeadTrikHomePageState extends State<HeadTrikHomePage> {
  bool _isActive = false;
  double _buttonSize = 140.0;
  bool _showCrosshair = false;

  void _toggleActive() {
    setState(() {
      _isActive = !_isActive;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('botão Head trik', style: TextStyle(color: Colors.red, fontWeight: FontWeight.bold)),
        backgroundColor: Colors.black,
        centerTitle: true,
      ),
      body: Stack(
        children: [
          Center(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                GestureDetector(
                  onTap: _toggleActive,
                  child: AnimatedContainer(
                    duration: const Duration(milliseconds: 300),
                    width: _buttonSize,
                    height: _buttonSize,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: _isActive ? Colors.green : Colors.black,
                      border: Border.all(
                        color: _isActive ? Colors.greenAccent : Colors.red,
                        width: 4.0,
                      ),
                      boxShadow: [
                        BoxShadow(
                          color: (_isActive ? Colors.green : Colors.red).withValues(alpha: 0.5),
                          blurRadius: 15.0,
                          spreadRadius: 2.0,
                        ),
                      ],
                    ),
                    child: Center(
                      child: Text(
                        _isActive ? 'ATIVADO' : 'ATIVAR\nHEAD TRICK',
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          color: Colors.white,
                          fontWeight: FontWeight.bold,
                          fontSize: _buttonSize * 0.12,
                        ),
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 40),
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 40.0),
                  child: Column(
                    children: [
                      const Text(
                        'Tamanho do Botão',
                        style: TextStyle(color: Colors.redAccent, fontSize: 14),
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
                    ],
                  ),
                ),
                const SizedBox(height: 20),
                SwitchListTile(
                  title: const Text('Ativar Mira Fixa', style: TextStyle(color: Colors.white)),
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