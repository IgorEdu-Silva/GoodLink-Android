#!/usr/bin/env bash
# Uso: tapel.sh "<texto ou id=...>" [n]  -> toca no centro do n-ésimo (padrão 1) elemento da tela atual
export PATH="$HOME/Android/Sdk/platform-tools:$PATH"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
read -r x y <<< "$(adb exec-out cat /sdcard/ui.xml | python3 -I -c '
import sys,re,xml.etree.ElementTree as ET
q=sys.argv[1]; n=int(sys.argv[2]); hits=[]
for e in ET.fromstring(sys.stdin.read()).iter("node"):
    rid=e.get("resource-id","").split("/")[-1]; t=e.get("text","") or e.get("content-desc","")
    if (q.startswith("id=") and rid==q[3:]) or (not q.startswith("id=") and t==q):
        a,b,c,d=map(int,re.findall(r"\d+",e.get("bounds"))); hits.append(((a+c)//2,(b+d)//2))
print(*hits[n-1]) if len(hits)>=n else print("")
' "$1" "${2:-1}")"
[ -z "$x" ] && { echo "NÃO ENCONTRADO: $1"; exit 1; }
exec "$(dirname "$0")/tap.sh" "$x" "$y"
