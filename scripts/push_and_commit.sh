#!/bin/sh
# Push and commit script for Unix-like environments
# Usage: ./scripts/push_and_commit.sh "Commit message" [remote] [branch]
MSG=${1:-"chore: finalize prototype v1.0"}
REMOTE=${2:-origin}
BRANCH=${3:-$(git rev-parse --abbrev-ref HEAD 2>/dev/null)}

if ! command -v git >/dev/null 2>&1; then
  echo "git not found in PATH. Install git or run the commands manually." >&2
  exit 1
fi

echo "Staging all changes..."
git add -A

echo "Committing with message: $MSG"
git commit -m "$MSG" || echo "No changes to commit or commit failed."

echo "Pushing to $REMOTE/$BRANCH..."
git push "$REMOTE" "$BRANCH"

if [ $? -eq 0 ]; then
  echo "Push completed successfully."
else
  echo "Push failed. Revisa el estado de git y permisos para push." >&2
fi
