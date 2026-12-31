import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_overlay_window/flutter_overlay_window.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const MaterialApp(home: MainScreen()));
}

@pragma('vm:entry-point')
void overlayMain() {
  runApp(const MaterialApp(
    debugShowCheckedModeBanner: false,
    home: OverlayWindow(),
  ));
}

class MainScreen extends StatefulWidget {
  const MainScreen({super.key});

  @override
  State<MainScreen> createState() => _MainScreenState();
}

class _MainScreenState extends State<MainScreen> {
  Future<void> _requestPermission() async {
    final status = await FlutterOverlayWindow.isPermissionGranted();
    if (!status) {
      await FlutterOverlayWindow.requestPermission();
    }
  }

  Future<void> _showOverlay() async {
    if (await FlutterOverlayWindow.isPermissionGranted()) {
      await FlutterOverlayWindow.showOverlay(
        enableDrag: true,
        overlayTitle: 'Painel ADM',
        overlayContent: 'Ativo',
        flag: OverlayFlag.defaultFlag,
        visibility: NotificationVisibility.visibilityPublic,
        positionGravity: PositionGravity.auto,
        height: 400,
        width: 300,
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      appBar: AppBar(title: const Text('Painel ADM'), backgroundColor: Colors.grey[900]),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            ElevatedButton(
              onPressed: _requestPermission,
              child: const Text('Conceder Permissão Overlay'),
            ),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: _showOverlay,
              child: const Text('Abrir Janela Flutuante'),
            ),
          ],
        ),
      ),
    );
  }
}

class OverlayWindow extends StatefulWidget {
  const OverlayWindow({super.key});

  @override
  State<OverlayWindow> createState() => _OverlayWindowState();
}

class _OverlayWindowState extends State<OverlayWindow> {
  bool aimbot = false;
  bool espLinha = false;
  bool espBox = false;
  bool headshot = false;
  bool noRecoil = false;
  bool speedHack = false;

  Widget _buildSwitch(String title, bool value, Function(bool) onChanged) {
    return SwitchListTile(
      title: Text(title, style: const TextStyle(color: Colors.white, fontSize: 14)),
      value: value,
      onChanged: onChanged,
      activeColor: Colors.redAccent,
      inactiveTrackColor: Colors.grey[800],
    );
  }

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Colors.transparent,
      child: Container(
        decoration: BoxDecoration(
          color: Colors.black.withAlpha(230),
          borderRadius: BorderRadius.circular(16),
          border: Border.all(color: Colors.redAccent, width: 2),
        ),
        child: Column(
          children: [
            Container(
              padding: const EdgeInsets.all(8),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text('PAINEL ADM', style: TextStyle(color: Colors.redAccent, fontWeight: FontWeight.bold)),
                  IconButton(icon: const Icon(Icons.close, color: Colors.white), onPressed: () => FlutterOverlayWindow.closeOverlay()),
                ],
              ),
            ),
            Expanded(
              child: ListView(
                children: [
                  _buildSwitch('Aimbot', aimbot, (v) => setState(() => aimbot = v)),
                  _buildSwitch('ESP Linha', espLinha, (v) => setState(() => espLinha = v)),
                  _buildSwitch('ESP Box', espBox, (v) => setState(() => espBox = v)),
                  _buildSwitch('Headshot', headshot, (v) => setState(() => headshot = v)),
                  _buildSwitch('No Recoil', noRecoil, (v) => setState(() => noRecoil = v)),
                  _buildSwitch('Speed Hack', speedHack, (v) => setState(() => speedHack = v)),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}