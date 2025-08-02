import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  // This widget is the root of your application.
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Flutter Demo',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
      ),
      home: const AlarmScreen(),
    );
  }
}

class AlarmScreen extends StatefulWidget {
  const AlarmScreen({super.key});

  @override
  // ignore: library_private_types_in_public_api
  _AlarmScreenState createState() => _AlarmScreenState();
}

class _AlarmScreenState extends State<AlarmScreen> {
  var now = DateTime.now();
  DateTime? alarmTime;
  Timer? _timer;
  static const platform = MethodChannel('com.my_alarmmanager_sample/alarm');

  @override
  void initState() {
    super.initState();
    // 알람 이벤트 수신 설정
    platform.setMethodCallHandler(_handleAlarmEvent);

    // 매초마다 현재 시간 업데이트
    _timer = Timer.periodic(Duration(seconds: 1), (timer) {
      setState(() {
        now = DateTime.now();
      });
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  Future<dynamic> _handleAlarmEvent(MethodCall call) async {
    if (call.method == 'alarmTriggered') {
      // 알람이 울렸을 때 처리
      final Map<String, dynamic>? data = call.arguments
          ?.cast<String, dynamic>();
      final int? triggerTime = data?['trigger_time'];
      final String? message = data?['message'];

      _showAlarmDialog(triggerTime: triggerTime, message: message);
    }
  }

  void _showAlarmDialog({int? triggerTime, String? message}) {
    // 시간 포맷팅
    String timeInfo = '';
    if (triggerTime != null) {
      final DateTime alarmTime = DateTime.fromMillisecondsSinceEpoch(
        triggerTime,
      );
      timeInfo =
          '\n알람 시간: ${alarmTime.hour.toString().padLeft(2, '0')}:${alarmTime.minute.toString().padLeft(2, '0')}:${alarmTime.second.toString().padLeft(2, '0')}';
    }

    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        title: Text('알람!'),
        content: Text('${message ?? '설정한 시간이 되었습니다.'}$timeInfo'),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.of(context).pop();
              // 알람 끄기 로직
            },
            child: Text('확인'),
          ),
        ],
      ),
    );
  }

  Future<void> _setAlarm() async {
    try {
      setState(() {
        alarmTime = DateTime.now().add(Duration(seconds: 5));
      });
      await platform.invokeMethod('setAlarm', {
        'hour': alarmTime!.hour,
        'minute': alarmTime!.minute,
        'second': alarmTime!.second,
      });

      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(
              '알람이 설정되었습니다: ${alarmTime!.toString().split('.')[0]}',
            ),
          ),
        );
      }
    } catch (e) {
      print('알람 설정 실패: $e');
    }
  }

  Future<void> _cancelAlarm() async {
    await platform.invokeMethod('cancelAlarm');
    setState(() {
      alarmTime = null;
    });
    if (mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text('알람이 취소 되었습니다')));
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('백그라운드 알람')),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text(
              '현재 시간: ${now.toString().split('.')[0]}',
              style: TextStyle(fontSize: 20),
            ),
            Text(
              '알람 시간: ${alarmTime?.toString().split('.')[0] ?? '설정된 시간 없음'}',
              style: TextStyle(fontSize: 20, color: Colors.blueAccent),
            ),
            SizedBox(height: 20),
            ElevatedButton(onPressed: _setAlarm, child: Text('5초 뒤 알람 설정')),
            SizedBox(height: 20),
            ElevatedButton(onPressed: _cancelAlarm, child: Text('알람 취소')),
          ],
        ),
      ),
    );
  }
}
