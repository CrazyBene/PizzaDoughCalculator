#!/bin/sh
# Builds the Linux packages into build/jpackage: a .deb (Debian, Ubuntu, Mint) and a .tar.gz of the
# app folder for other distributions. Both bring their own Java runtime. Needs a JDK 17+ with
# jpackage, plus dpkg-deb and fakeroot. Run from the repository root.
set -eu

# The app's version is kept in one place: versionName in androidApp/module.yaml.
version=$(sed -n 's/^ *versionName: *//p' androidApp/module.yaml)
[ -n "$version" ] || { echo "No versionName in androidApp/module.yaml" >&2; exit 1; }

out=build/jpackage
packaging=desktopApp/packaging

# The toolchain builds only an executable JAR; jpackage turns it into packages with a runtime.
modules=java.base,java.desktop,java.instrument,java.logging,jdk.unsupported
modules=$modules,jdk.localedata,jdk.accessibility
jlink_options="--strip-debug --no-man-pages --no-header-files --strip-native-commands"
jlink_options="$jlink_options --include-locales=en,de"

run_jpackage() {
    # Modules from jdeps, plus German number formats (jdk.localedata) and screen readers
    # (jdk.accessibility). Only English and German locale data.
    jpackage \
        --input "$out/input" \
        --main-jar desktopApp-jvm-executable.jar \
        --name PizzaDoughCalculator \
        --app-version "$version" \
        --description "Works out the ingredients for pizza dough" \
        --vendor CrazyBene \
        --icon "$packaging/icon.png" \
        --add-modules "$modules" \
        --jlink-options "$jlink_options" \
        --dest "$out" \
        "$@"
}

./kotlin package -m desktopApp
rm -rf "$out"
mkdir -p "$out/input"
cp build/tasks/_desktopApp_executableJarJvm/desktopApp-jvm-executable.jar "$out/input/"

run_jpackage --type deb \
    --resource-dir "$packaging/linux" \
    --license-file LICENSE \
    --linux-package-name pizza-dough-calculator \
    --linux-shortcut \
    --linux-app-category utils

run_jpackage --type app-image
tar -czf "$out/PizzaDoughCalculator-$version-linux-x64.tar.gz" -C "$out" PizzaDoughCalculator

ls -l "$out"/*.deb "$out"/*.tar.gz
