#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

if ! grep -qE '^curseforge_project=.+' gradle.properties; then
    echo "curseforge_project is not set in gradle.properties; create the CurseForge listing first." >&2
    exit 1
fi

if [[ -z "${CURSEFORGE_API_KEY:-}" ]]; then
    if ! command -v secret-tool >/dev/null 2>&1; then
        echo "CURSEFORGE_API_KEY is not set and secret-tool is unavailable." >&2
        exit 1
    fi
    CURSEFORGE_API_KEY="$(secret-tool lookup service curseforge || true)"
    if [[ -z "$CURSEFORGE_API_KEY" ]]; then
        echo "No CURSEFORGE_API_KEY in the environment and no Secret Service entry (service=curseforge)." >&2
        exit 1
    fi
    export CURSEFORGE_API_KEY
fi

exec ./gradlew publishCurseforge "$@"
