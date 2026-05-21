# Run Addis Ababa Nexus
$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$out = Join-Path $root "out"
$lib = Join-Path $root "lib"
$gson = Join-Path $lib "gson-2.11.0.jar"

if (-not (Test-Path (Join-Path $out "com\nexus\Main.class"))) {
    Write-Error "Not compiled. Run: .\compile.ps1"
}

$javafxHome = $env:JAVAFX_HOME
if (-not $javafxHome) {
    $javafxHome = Join-Path $lib "javafx-sdk-11"
}
$javafxLib = Join-Path $javafxHome "lib"

Push-Location $root
try {
    & java `
        --module-path $javafxLib `
        --add-modules javafx.controls,javafx.fxml,javafx.web `
        -cp "$out;$gson" `
        com.nexus.Main
} finally {
    Pop-Location
}
