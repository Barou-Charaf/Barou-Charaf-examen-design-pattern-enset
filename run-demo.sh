#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
# Compiler d'abord avec mvn compile (mvn test compile également le modèle).
repository="${MAVEN_REPO:-$HOME/.m2/repository}"
aspectj_version="1.9.22.1"
weaver="$repository/org/aspectj/aspectjweaver/$aspectj_version/aspectjweaver-$aspectj_version.jar"
runtime="$repository/org/aspectj/aspectjrt/$aspectj_version/aspectjrt-$aspectj_version.jar"
if [[ ! -f "$weaver" || ! -f "$runtime" || ! -f target/classes/ma/enset/expedition/Main.class ]]; then
    echo "Exécuter mvn test avant la démonstration ; configurer MAVEN_REPO si le dépôt Maven est personnalisé." >&2
    exit 1
fi
exec java "-javaagent:$weaver" -cp "target/classes:$runtime" ma.enset.expedition.Main "$@"
