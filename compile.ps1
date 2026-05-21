# Compile NEXUS2 (Java 11 + JavaFX module path + Gson)
$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$out = Join-Path $root "out"
$lib = Join-Path $root "lib"
$gson = Join-Path $lib "gson-2.11.0.jar"

$javafxHome = $env:JAVAFX_HOME
if (-not $javafxHome) {
    $javafxHome = Join-Path $lib "javafx-sdk-11"
}
$javafxLib = Join-Path $javafxHome "lib"
if (-not (Test-Path $javafxLib)) {
    Write-Error "JavaFX not found. Set JAVAFX_HOME or extract SDK to lib\javafx-sdk-11. See README.md"
}
if (-not (Test-Path $gson)) {
    Write-Error "Gson not found. Run: .\setup-libs.ps1"
}

New-Item -ItemType Directory -Force -Path $out | Out-Null

$sources = Get-ChildItem -Path (Join-Path $root "src") -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
$srcList = Join-Path $root "sources.txt"
$sources | Set-Content $srcList

Write-Host "Compiling $($sources.Count) source files..."
& javac `
    --module-path $javafxLib `
    --add-modules javafx.controls,javafx.fxml,javafx.web `
    -cp $gson `
    -d $out `
    "@$srcList"

Remove-Item $srcList -ErrorAction SilentlyContinue
Write-Host "Done. Classes in $out"
