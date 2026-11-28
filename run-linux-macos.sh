#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
if ! command -v mvn >/dev/null 2>&1; then
  echo "No se encontro Maven. Instala Maven 3.6.3 o superior."
  exit 1
fi
mvn spring-boot:run
