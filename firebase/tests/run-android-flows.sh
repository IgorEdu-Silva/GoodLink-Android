#!/usr/bin/env bash
# T2: testes instrumentados (Espresso) dos fluxos críticos, no aparelho conectado por adb,
# contra o Firebase Emulator desta máquina (nada vai para o Firebase real).
# O celular alcança o emulador por "adb reverse" (127.0.0.1:8080 Firestore, 127.0.0.1:9099 Auth).
# Uso (na raiz do projeto): bash firebase/tests/run-android-flows.sh
set -euo pipefail
cd "$(dirname "$0")/../.."
ADB="${ANDROID_HOME:-$HOME/Android/Sdk}/platform-tools/adb"
"$ADB" reverse tcp:8080 tcp:8080
"$ADB" reverse tcp:9099 tcp:9099
firebase emulators:exec --project goodlink-ca475 --only firestore,auth \
  "./gradlew connectedDebugAndroidTest -Pgoodlink.useEmulator=true --console=plain"
