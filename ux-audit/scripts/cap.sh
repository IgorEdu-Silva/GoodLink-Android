#!/usr/bin/env bash
# Uso: cap.sh <nome>  -> salva telas/<nome>.png e telas/<nome>.txt (elementos da tela)
set -e
export PATH="$HOME/Android/Sdk/platform-tools:$PATH"
D="$(cd "$(dirname "$0")/.." && pwd)/telas"; mkdir -p "$D"
# Privacidade: só captura se a janela em foco for do GoodLink (nada de tela de bloqueio, notificações ou outros apps)
F=$(adb shell dumpsys window | grep -E 'mCurrentFocus=' | grep -v '=null' | tr -d '\r')
case "$F" in *io.github.igoredusilva.goodlink/*) ;; *) echo "ABORTADO (privacidade): foco fora do GoodLink -> $F" >&2; exit 3;; esac
adb exec-out screencap -p > "$D/$1.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
adb exec-out cat /sdcard/ui.xml | python3 -I -c '
import sys,xml.etree.ElementTree as ET
r=ET.fromstring(sys.stdin.read())
for n in r.iter("node"):
    rid=n.get("resource-id","").split("/")[-1]; t=n.get("text","") or n.get("content-desc","")
    if not (rid or t or n.get("clickable")=="true"): continue
    cls=n.get("class","").split(".")[-1]
    c="[toque]" if n.get("clickable")=="true" else ""
    print(cls, "id="+rid if rid else "", repr(t) if t else "", c, n.get("bounds"))
' > "$D/$1.txt"
echo "$D/$1.png"
