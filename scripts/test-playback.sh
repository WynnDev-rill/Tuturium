#!/usr/bin/env bash
set -euo pipefail

# The app now explicitly selects Google Speech Services. Installing eSpeak and
# forcing it as the system default would no longer test the production engine.
# Instrumented tests validate safe first-play behavior even when Google's
# Indonesian offline voice pack is absent on a CI emulator.
adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb shell settings put secure show_ime_with_hard_keyboard 1 || true
adb shell settings put global private_dns_mode off || true
adb shell cmd connectivity airplane-mode disable || true
adb shell svc wifi enable || true

# Test the new native loader and real Libra narration first, so unrelated UI or
# network failures in the broad regression suite cannot skip the new engine.
libra_status=0
./gradlew --no-daemon connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.libraVoiceSmoke=true \
  '-Pandroid.testInstrumentationRunnerArguments.class=id.tuturium.app.OfflineVoiceRuntimeTest#libraIndonesianVoiceProducesAudioAndCache' || libra_status=$?
adb logcat -d -s TuturiumVoiceBenchmark:I TuturiumLibra:E AndroidRuntime:E
regression_status=0
./gradlew --no-daemon connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.offlineVoiceSmoke=true || regression_status=$?
if [[ "$libra_status" == 0 && "$regression_status" == 0 ]]; then
    adb logcat -d -s TuturiumVoiceBenchmark:I
    exit 0
fi
echo "Libra smoke exit: $libra_status; remaining regressions exit: $regression_status"

adb logcat -d -s TextToSpeech:V AndroidRuntime:E TuturiumPlayback:E TuturiumVoice:E
python3 - <<'PYREPORT'
from pathlib import Path
from xml.etree import ElementTree
for report in Path("app/build/outputs/androidTest-results").rglob("TEST-*.xml"):
    for failure in ElementTree.parse(report).getroot().iter("failure"):
        print(failure.text or failure.get("message", "Android test failed"))
PYREPORT
exit 1
