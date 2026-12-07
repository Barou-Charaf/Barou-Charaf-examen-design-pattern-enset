#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
repository="${MAVEN_REPO:-$HOME/.m2/repository}"
weaver="$repository/org/aspectj/aspectjweaver/1.9.22.1/aspectjweaver-1.9.22.1.jar"
runtime="$repository/org/aspectj/aspectjrt/1.9.22.1/aspectjrt-1.9.22.1.jar"
javafx_path=""
for module in base graphics controls; do
    jar="$repository/org/openjfx/javafx-$module/17.0.10/javafx-$module-17.0.10-linux.jar"
    if [[ ! -f "$jar" ]]; then echo "Dépendance JavaFX absente. Exécuter mvn test." >&2; exit 1; fi
    javafx_path="${javafx_path:+$javafx_path:}$jar"
done
if [[ ! -f "$weaver" || ! -f "$runtime" || ! -f target/classes/ma/enset/expedition/gui/LanceurJavaFx.class ]]; then
    echo "Exécuter mvn test avant le lancement." >&2; exit 1
fi
entry="ma.enset.expedition.gui.LanceurJavaFx"
classpath="target/classes:$runtime"
if [[ "${1:-}" == "--check" ]]; then
    entry="ma.enset.expedition.gui.JavaFxSmokeCheck"
    classpath="target/test-classes:$classpath"
    shift
fi
exec java "-javaagent:$weaver" --module-path "$javafx_path" --add-modules javafx.controls \
    -cp "$classpath" "$entry" "$@"
