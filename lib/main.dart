import 'package:flutter/material.dart';

void main() {
  runApp(const PainelAdmApp());
}

class PainelAdmApp extends StatelessWidget {
  const PainelAdmApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Painel Adm',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.dark,
        colorScheme: ColorScheme.dark(
          primary: Colors.red,
          secondary: Colors.redAccent,
          surface: const Color(0xFF121212),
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
  bool _isOverlayActive = false;

  void _requestPermissionAndActivate() {
    setState(() {
      _isOverlayActive = true;
    });
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Ícone flutuante ativado! Toque no botão para abrir o painel.'),
        backgroundColor: Colors.red,
      ),
    );
  }

  void _closeOverlay() {
    setState(() {
      _isOverlayActive = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Painel Adm - Controle'),
        backgroundColor: const Color(0xFF1F1F1F),
      ),
      body: Stack(
        children: [
          Center(
            child: Padding(
              padding: const EdgeInsets.all(24.0),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  const Icon(
                    Icons.admin_panel_settings,
                    size: 80,
                    color: Colors.red,
                  ),
                  const SizedBox(height: 24),
                  const Text(
                    'Gerenciador de Sobreposição',
                    style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold),
                    textAlign: TextAlign.center,
                  ),
                  const SizedBox(height: 12),
                  const Text(
                    'Permita o uso de SYSTEM_ALERT_WINDOW para exibir o painel flutuante sobre outros aplicativos.',
                    style: TextStyle(color: Colors.grey, fontSize: 14),
                    textAlign: TextAlign.center,
                  ),
                  const SizedBox(height: 32),
                  ElevatedButton.icon(
                    onPressed: _requestPermissionAndActivate,
                    style: ElevatedButton.styleFrom(
                      backgroundColor: Colors.red,
                      foregroundColor: Colors.white,
                      padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 12),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(8),
                      ),
                    ),
                    icon: const Icon(Icons.layers),
                    label: const Text('Ativar Ícone Flutuante'),
                  ),
                ],
              ),
            ),
          ),
          if (_isOverlayActive)
            FloatingPanelOverlay(onClose: _closeOverlay),
        ],
      ),
    );
  }
}

class FloatingPanelOverlay extends StatefulWidget {
  final VoidCallback onClose;

  const FloatingPanelOverlay({super.key, required.isNotRequired: false, required this.onClose});

  @override
  State<FloatingPanelOverlay> createState() => _FloatingPanelOverlayState();
}

class _FloatingPanelOverlayState extends State<FloatingPanelOverlay> {
  bool _isPanelOpen = false;
  double _opacity = 0.85;
  double _scale = 1.0;
  
  // Switches
  bool _switchAimbot = false;
  bool _switchEsp = false;
  bool _switchSpeed = false;

  int _selectedTab = 0;

  @override
  Widget build(BuildContext context) {
    return Stack(
      children: [
        Positioned(
          top: 100,
          left: 20,
          child: GestureDetector(
            onTap: () {
              setState(() {
                _isPanelOpen = !_isPanelOpen;
              });
            },
            child: Container(
              width: 50,
              height: 50,
              decoration: BoxDecoration(
                color: Colors.red.withValues(alpha: 0.9),
                shape: BoxShape.circle,
                boxShadow: const [
                  BoxShadow(
                    color: Colors.black54,
                    blurRadius: 6,
                    offset: Offset(0, 3),
                  ),
                ],
              ),
              child: const Icon(
                Icons.bolt,
                color: Colors.white,
                size: 28,
              ),
            ),
          ),
        ),
        if (_isPanelOpen)
          Positioned(
            top: 160,
            left: 20,
            right: 20,
            child: Opacity(
              opacity: _opacity,
              child: Transform.scale(
                scale: _scale,
                child: Container(
                  height: 400,
                  decoration: BoxDecoration(
                    color: const Color(0xFF181818).withValues(alpha: 0.95),
                    borderRadius: BorderRadius.circular(16),
                    border: Border.all(color: Colors.red, width: 1.5),
                    boxShadow: const [
                      BoxShadow(
                        color: Colors.black87,
                        blurRadius: 10,
                        offset: Offset(0, 5),
                      ),
                    ],
                  ),
                  child: Column(
                    children: [
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                        decoration: const BoxDecoration(
                          border: Border(bottom: BorderSide(color: Colors.red, width: 1)),
                        ),
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            const Text(
                              'PAINEL ADM',
                              style: TextStyle(
                                color: Colors.red,
                                fontWeight: FontWeight.bold,
                                fontSize: 16,
                                letterSpacing: 1.2,
                              ),
                            ),
                            Row(
                              children: [
                                IconButton(
                                  icon: const Icon(Icons.close, color: Colors.white, size: 20),
                                  onPressed: () {
                                    setState(() {
                                      _isPanelOpen = false;
                                    });
                                  },
                                ),
                                IconButton(
                                  icon: const Icon(Icons.power_settings_new, color: Colors.red, size: 20),
                                  onPressed: widget.onClose,
                                ),
                              ],
                            ),
                          ],
                        ),
                      ),
                      Expanded(
                        child: Row(
                          children: [
                            NavigationRail(
                              backgroundColor: Colors.transparent,
                              selectedIndex: _selectedTab,
                              onDestinationSelected: (int index) {
                                setState(() {
                                  _selectedTab = index;
                                });
                              },
                              selectedIconTheme: const IconThemeData(color: Colors.red),
                              unselectedIconTheme: const IconThemeData(color: Colors.grey),
                              selectedLabelTextStyle: const TextStyle(color: Colors.red, fontSize: 12),
                              unselectedLabelTextStyle: const TextStyle(color: Colors.grey, fontSize: 12),
                              destinations: const [
                                NavigationRailDestination(
                                  icon: Icon(Icons.security),
                                  label: Text('Geral'),
                                ),
                                NavigationRailDestination(
                                  icon: Icon(Icons.tune),
                                  label: Text('Ajustes'),
                                ),
                              ],
                            ),
                            const VerticalDivider(thickness: 1, width: 1, color: Colors.redAccent),
                            Expanded(
                              child: Padding(
                                padding: const EdgeInsets.all(16.0),
                                child: _selectedTab == 0
                                    ? Column(
                                        crossAxisAlignment: CrossAxisAlignment.start,
                                        children: [
                                          SwitchListTile(
                                            title: const Text('Aimbot Mode', style: TextStyle(fontSize: 14)),
                                            value: _switchAimbot,
                                            activeThumbColor: Colors.red,
                                            onChanged: (val) {
                                              setState(() {
                                                _switchAimbot = val;
                                              });
                                            },
                                          ),
                                          SwitchListTile(
                                            title: const Text('ESP Visual', style: TextStyle(fontSize: 14)),
                                            value: _switchEsp,
                                            activeThumbColor: Colors.red,
                                            onChanged: (val) {
                                              setState(() {
                                                _switchEsp = val;
                                              });
                                            },
                                          ),
                                          SwitchListTile(
                                            title: const Text('Speed Hack', style: TextStyle(fontSize: 14)),
                                            value: _switchSpeed,
                                            activeThumbColor: Colors.red,
                                            onChanged: (val) {
                                              setState(() {
                                                _switchSpeed = val;
                                              });
                                            },
                                          ),
                                        ],
                                      )
                                    : Column(
                                        crossAxisAlignment: CrossAxisAlignment.start,
                                        children: [
                                          const Text('Opacidade do Painel', style: TextStyle(fontSize: 13, color: Colors.grey)),
                                          Slider(
                                            value: _opacity,
                                            min: 0.4,
                                            max: 1.0,
                                            activeColor: Colors.red,
                                            inactiveColor: Colors.grey,
                                            onChanged: (val) {
                                              setState(() {
                                                _opacity = val;
                                              });
                                            },
                                          ),
                                          const SizedBox(height: 10),
                                          const Text('Escala do Painel', style: TextStyle(fontSize: 13, color: Colors.grey)),
                                          Slider(
                                            value: _scale,
                                            min: 0.8,
                                            max: 1.2,
                                            activeColor: Colors.red,
                                            inactiveColor: Colors.grey,
                                            onChanged: (val) {
                                              setState(() {
                                                _scale = val;
                                              });
                                            },
                                          ),
                                        ],
                                      ),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
      ],
    );
  }
}