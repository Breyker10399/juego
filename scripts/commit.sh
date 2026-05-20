#!/bin/sh
# Commit script for Unix-like environments
# Usage: ./scripts/commit.sh "Commit message"
MSG=${1:-"chore: finalize prototype v1.0"}

if ! command -v git >/dev/null 2>&1; then
  echo "git not found in PATH. Install git or run the commands manually." >&2
  exit 1
fi

echo "Staging all changes..."
git add -A

echo "Committing with message: $MSG"
git commit -m "$MSG"

if [ $? -eq 0 ]; then
  echo "Commit creado correctamente."
else
  echo "Falló el commit. Revisa el estado de git." >&2
fi
