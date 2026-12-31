import 'package:flutter/material.dart';

void main() {
  runApp(const PainelAdmApp());
}

class PainelAdmApp extends StatelessWidget {
  const PainelAdmApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Painel ADM',
      debugShowCheckedModeBanner: false,
      themeMode: ThemeMode.dark,
      darkTheme: ThemeData(
        useMaterial3: true,
        colorScheme: const ColorScheme.dark(
          primary: Colors.redAccent,
          secondary: Colors.red,
          surface: Color(0xFF121212),
        ),
        scaffoldBackgroundColor: const Color(0xFF0A0A0A),
      ),
      home: const MainDashboardScreen(),
    );
  }
}

class MainDashboardScreen extends StatefulWidget {
  const MainDashboardScreen({super.key});

  @override
  State<MainDashboardScreen> createState() => _MainDashboardScreenState();
}

class _MainDashboardScreenState extends State<MainDashboardScreen> {
  bool _overlayActive = false;
  bool _aimbotEnabled = false;
  double _aimbotFOV = 45.0;
  bool _espLine = false;
  bool _espBox = false;
  bool _headshotRate = false;
  bool _noRecoil = false;
  bool _speedHack = false;

  void _toggleOverlay() {
    setState(() {
      _overlayActive = !_overlayActive;
    });
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(_overlayActive ? 'Mod Menu Flutuante Ativado' : 'Mod Menu Flutuante Fechado'),
        backgroundColor: _overlayActive ? Colors.green : Colors.red,
        duration: const Duration(seconds: 1),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('PAINEL ADM - FIRE STRIKE'),
        centerTitle: true,
        backgroundColor: const Color(0xFF1E1E1E),
        elevation: 4,
      ),
      body: Stack(
        children: [
          Padding(
            padding: const EdgeInsets.all(16.0),
            child: ListView(
              children: [
                Card(
                  color: const Color(0xFF1E1E1E),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                    side: const BorderSide(color: Colors.redAccent, width: 1),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(16.0),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text(
                          'STATUS DO SISTEMA',
                          style: TextStyle(color: Colors.redAccent, fontWeight: FontWeight.bold, fontSize: 16),
                        ),
                        const SizedBox(height: 10),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            const Text('Permissão Sobreposição:'),
                            Text(
                              _overlayActive ? 'CONCEDIDA' : 'PENDENTE',
                              style: TextStyle(
                                color: _overlayActive ? Colors.green : Colors.orange,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        const Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text('Fire Strike Status:'),
                            Text('DETECTADO', style: TextStyle(color: Colors.green, fontWeight: FontWeight.bold)),
                          ],
                        ),
                        const SizedBox(height: 16),
                        ElevatedButton.icon(
                          onPressed: _toggleOverlay,
                          style: ElevatedButton.styleFrom(
                            backgroundColor: _overlayActive ? Colors.red : Colors.redAccent,
                            foregroundColor: Colors.white,
                            minimumSize: const Size(double.infinity, 45),
                          ),
                          icon: Icon(_overlayActive ? Icons.visibility_off : Icons.visibility),
                          label: Text(_overlayActive ? 'OCULTAR MENU FLUTUANTE' : 'EXIBIR MENU FLUTUANTE'),
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 20),
                const Text(
                  'CONFIGURAÇÕES DE COMBATE (AIM & ESP)',
                  style: TextStyle(color: Colors.grey, fontSize: 12, fontWeight: FontWeight.bold),
                ),
                const SizedBox(height: 10),
                SwitchListTile(
                  title: const Text('Aimbot Assist'),
                  subtitle: const Text('Mira automática no alvo mais próximo'),
                  secondary: const Icon(Icons.gps_fixed, color: Colors.redAccent),
                  value: _aimbotEnabled,
                  onChanged: (bool value) {
                    setState(() {
                      _aimbotEnabled = value;
                    });
                  },
                ),
                if (_aimbotEnabled) ...[
                  Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 16.0),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('FOV do Aimbot: ${_aimbotFOV.toInt()}°'),
                        Slider(
                          value: _aimbotFOV,
                          min: 10,
                          max: 120,
                          divisions: 11,
                          activeColor: Colors.redAccent,
                          onChanged: (double val) {
                            setState(() {
                              _aimbotFOV = val;
                            });
                          },
                        ),
                      ],
                    ),
                  ),
                ],
                SwitchListTile(
                  title: const Text('ESP Linha'),
                  subtitle: const Text('Traça linha até os inimigos'),
                  secondary: const Icon(Icons.linear_scale, color: Colors.redAccent),
                  value: _espLine,
                  onChanged: (bool value) {
                    setState(() {
                      _espLine = value;
                    });
                  },
                ),
                SwitchListTile(
                  title: const Text('ESP Box'),
                  subtitle: const Text('Caixa 3D ao redor do inimigo'),
                  secondary: const Icon(Icons.crop_square, color: Colors.redAccent),
                  value: _espBox,
                  onChanged: (bool value) {
                    setState(() {
                      _espBox = value;
                    });
                  },
                ),
                SwitchListTile(
                  title: const Text('Headshot Rate 100%'),
                  subtitle: const Text('Força dano crítico na cabeça'),
                  secondary: const Icon(Icons.bolt, color: Colors.redAccent),
                  value: _headshotRate,
                  onChanged: (bool value) {
                    setState(() {
                      _headshotRate = value;
                    });
                  },
                ),
                SwitchListTile(
                  title: const Text('No Recoil'),
                  subtitle: const Text('Remove o recuo das armas'),
                  secondary: const Icon(Icons.shield, color: Colors.redAccent),
                  value: _noRecoil,
                  onChanged: (bool value) {
                    setState(() {
                      _noRecoil = value;
                    });
                  },
                ),
                SwitchListTile(
                  title: const Text('Speed Hack'),
                  subtitle: const Text('Aumenta a velocidade de movimento'),
                  secondary: const Icon(Icons.fast_forward, color: Colors.redAccent),
                  value: _speedHack,
                  onChanged: (bool value) {
                    setState(() {
                      _speedHack = value;
                    });
                  },
                ),
              ],
            ),
          ),
          if (_overlayActive)
            Positioned(
              top: 100,
              right: 20,
              child: FloatingModMenu(
                onClose: _toggleOverlay,
                aimbot: _aimbotEnabled,
                esp: _espLine || _espBox,
                headshot: _headshotRate,
              ),
            ),
        ],
      ),
    );
  }
}

class FloatingModMenu extends StatelessWidget {
  final VoidCallback onClose;
  final bool aimbot;
  final bool esp;
  final bool headshot;

  const FloatingModMenu({
    super.key,
    required this.onClose,
    required this.aimbot,
    required this.esp,
    required this.headshot,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 220,
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: const Color(0xEE1E1E1E),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: Colors.redAccent, width: 2),
        boxShadow: const [
          BoxShadow(
            color: Colors.black54,
            blurRadius: 10,
            spreadRadius: 2,
          )
        ],
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text(
                'MOD MENU',
                style: TextStyle(color: Colors.redAccent, fontWeight: FontWeight.bold, fontSize: 14),
              ),
              IconButton(
                icon: const Icon(Icons.close, size: 18, color: Colors.white),
                onPressed: onClose,
                padding: EdgeInsets.zero,
                constraints: const BoxConstraints(),
              ),
            ],
          ),
          const Divider(color: Colors.grey),
          const SizedBox(height: 4),
          Text(
            '• Aimbot: ${aimbot ? "ON" : "OFF"}',
            style: TextStyle(color: aimbot ? Colors.green : Colors.red, fontSize: 12),
          ),
          Text(
            '• ESP: ${esp ? "ON" : "OFF"}',
            style: TextStyle(color: esp ? Colors.green : Colors.red, fontSize: 12),
          ),
          Text(
            '• Headshot: ${headshot ? "ON" : "OFF"}',
            style: TextStyle(color: headshot ? Colors.green : Colors.red, fontSize: 12),
          ),
          const SizedBox(height: 8),
          const Text(
            'FIRE STRIKE ATIVO',
            style: TextStyle(color: Colors.grey, fontSize: 10),
          ),
        ],
      ),
    );
  }
}