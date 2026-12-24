# Builds the Windows packages into build\jpackage: an .msi installer and a .zip of the app folder
# (runs without installing). Both bring their own Java runtime. Needs a JDK 17+ with jpackage on
# the PATH and the WiX Toolset for the .msi (WiX 3.14, or WiX 4+ with JDK 24+). WiX 4+ also needs
# two extensions in exactly the version `wix --version` shows (else error WIX0144), e.g. 7.0.1;
# WiX 7 first wants its license accepted once (`wix eula accept wix7`):
#   wix extension add -g WixToolset.Util.wixext/7.0.1
#   wix extension add -g WixToolset.UI.wixext/7.0.1
# Run from the repository root in PowerShell: .\desktopApp\packaging\package-windows.ps1
$ErrorActionPreference = 'Stop'

# The app's version is kept in one place: versionName in androidApp/module.yaml.
$match = Select-String -Path 'androidApp\module.yaml' -Pattern '^\s*versionName:\s*(\S+)'
if (-not $match) { throw 'No versionName in androidApp\module.yaml' }
$version = $match.Matches[0].Groups[1].Value

$out = 'build\jpackage'
$packaging = 'desktopApp\packaging'

# The toolchain builds only an executable JAR; jpackage turns it into packages with a runtime.
$modules = 'java.base,java.desktop,java.instrument,java.logging,jdk.unsupported,' +
    'jdk.localedata,jdk.accessibility'
$jlinkOptions = '--strip-debug --no-man-pages --no-header-files --strip-native-commands ' +
    '--include-locales=en,de'

function Invoke-JPackage {
    param([string[]] $Options)
    # Modules from jdeps, plus German number formats (jdk.localedata) and screen readers
    # (jdk.accessibility, Java Access Bridge). Only English and German locale data.
    $common = @(
        '--input', "$out\input",
        '--main-jar', 'desktopApp-jvm-executable.jar',
        # Shown as is in the start menu and the installed apps list, so with spaces.
        '--name', 'Pizza Dough Calculator',
        '--app-version', $version,
        '--description', 'Works out the ingredients for pizza dough',
        '--vendor', 'CrazyBene',
        '--icon', "$packaging\icon.ico",
        '--add-modules', $modules,
        '--jlink-options', $jlinkOptions,
        '--dest', $out
    )
    & jpackage @common @Options
    if ($LASTEXITCODE -ne 0) { throw "jpackage failed with exit code $LASTEXITCODE" }
}

.\kotlin.bat package -m desktopApp
if ($LASTEXITCODE -ne 0) { throw "kotlin package failed with exit code $LASTEXITCODE" }

if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Path "$out\input" | Out-Null
Copy-Item 'build\tasks\_desktopApp_executableJarJvm\desktopApp-jvm-executable.jar' "$out\input\"

# Installs for the current user only (no admin rights), with a start menu entry and a desktop
# shortcut. The upgrade UUID must never change: it lets a newer .msi replace an installed version.
Invoke-JPackage @(
    '--type', 'msi',
    '--license-file', 'LICENSE',
    '--win-per-user-install',
    '--win-menu',
    '--win-menu-group', 'Pizza Dough Calculator',
    '--win-shortcut',
    '--win-dir-chooser',
    '--win-upgrade-uuid', '6d5f5c1a-cd68-40bd-be4d-02d5122b4a5e'
)

Invoke-JPackage @('--type', 'app-image')
Compress-Archive -Path "$out\Pizza Dough Calculator" `
    -DestinationPath "$out\PizzaDoughCalculator-$version-windows-x64.zip" -Force

Get-ChildItem "$out\*.msi", "$out\*.zip" | Format-Table Name, Length
