#!/usr/bin/env bash
# Uso: tap.sh x y   | tap.sh back  -> só age se o GoodLink estiver em primeiro plano
export PATH="$HOME/Android/Sdk/platform-tools:$PATH"
top=$(adb shell dumpsys activity activities | grep -m1 topResumedActivity)
case "$top" in *io.github.igoredusilva.goodlink/*) ;; *) echo "ABORTADO: GoodLink não está na tela -> $top"; exit 1;; esac
if [ "$1" = back ]; then adb shell input keyevent BACK; else adb shell input tap "$1" "$2"; fi
sleep "${SLEEP:-1.5}"
adb shell dumpsys activity activities | grep -m1 topResumedActivity | grep -oE '[A-Za-z]+ t[0-9]+|launcher[^ ]*'
