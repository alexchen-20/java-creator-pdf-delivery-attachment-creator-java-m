#!/usr/bin/env sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
OUT="$ROOT/out"
rm -rf "$OUT"
mkdir -p "$OUT"
javac -d "$OUT" $(find "$ROOT/src/main/java" "$ROOT/src/test/java" -name '*.java' -print)

if [ "${1:-test}" = "demo" ]; then
  java -cp "$OUT" com.example.delivery.DeliveryDemo
else
  java -cp "$OUT" com.example.delivery.ReportDeliveryTest
fi
