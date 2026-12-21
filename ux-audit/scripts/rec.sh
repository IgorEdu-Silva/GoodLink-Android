#!/usr/bin/env bash
# Uso: rec.sh <nome> <segundos>   (rodar em segundo plano; executar as ações durante a gravação)
# Grava videos/<nome>.mp4 e confere a privacidade (regras 7-9 do CLAUDE.local.md):
#  - consulta o foco da janela a cada 0,3 s; qualquer janela fora do GoodLink invalida o vídeo
#  - gera a folha de quadros (2 por segundo) em $SHEET_DIR/<nome>-quadros.png para conferência visual
# Se a gravação for invalidada, o vídeo é apagado e o script sai com código 2 (refazer).
export PATH="$HOME/Android/Sdk/platform-tools:$PATH"
NAME="$1"; SECS="${2:-10}"
DIR="$(cd "$(dirname "$0")/.." && pwd)"
SHEET_DIR="${SHEET_DIR:-/tmp/claude-1000/s/510561257636/scratchpad}"
OUT="$DIR/videos/$NAME.mp4"
mkdir -p "$SHEET_DIR"
adb shell screenrecord --time-limit "$SECS" /sdcard/rec.mp4 &
REC=$!
BAD=""
while kill -0 $REC 2>/dev/null; do
  F=$(adb shell dumpsys window 2>/dev/null | grep -E 'mCurrentFocus=' | grep -v '=null' | grep -v 'io.github.igoredusilva.goodlink/' | head -1 | tr -d '\r')
  if [ -n "$F" ]; then
    # menus/popups do próprio app aparecem como "PopupWindow:<id>", sem o pacote
    TOP=$(adb shell dumpsys activity activities 2>/dev/null | grep -m1 topResumedActivity | tr -d '\r')
    case "$F" in
      *PopupWindow:*) [[ "$TOP" == *io.github.igoredusilva.goodlink/* ]] || BAD="$F | $TOP" ;;
      *) BAD="$F" ;;
    esac
  fi
  sleep 0.3
done
adb pull /sdcard/rec.mp4 "$OUT" >/dev/null 2>&1; adb shell rm -f /sdcard/rec.mp4
if [ -n "$BAD" ]; then
  rm -f "$OUT"; echo "INVALIDO (foco fora do app: $BAD) - video apagado, refazer"; exit 2
fi
ffmpeg -loglevel error -y -i "$OUT" -vf "fps=2,scale=216:-1,tile=8x4" -frames:v 1 "$SHEET_DIR/$NAME-quadros.png"
echo "OK foco: $OUT  | conferir visualmente: $SHEET_DIR/$NAME-quadros.png"
