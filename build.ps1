param(
  [string]$AppName = "DijkstraDemo",
  [string]$MainClass = "DijkstraDemo",
  [string]$SrcDir = "src",
  [string]$OutDir = "dist",
  [string]$ShortPkgRoot = "C:\\jpkg",
  [string]$PortableDirName = "portable"
)

$ErrorActionPreference = "Stop"

Write-Host "[1/4] Cleaning..."
if (Test-Path $OutDir) { Remove-Item -Recurse -Force $OutDir }
New-Item -ItemType Directory -Path $OutDir | Out-Null

$classesDir = Join-Path $OutDir "classes"
New-Item -ItemType Directory -Path $classesDir | Out-Null

Write-Host "[2/4] Compiling..."
# Compile all Java files in src
$javaFiles = Get-ChildItem -Path $SrcDir -Filter *.java -Recurse | ForEach-Object { $_.FullName }
if (-not $javaFiles -or $javaFiles.Count -eq 0) { throw "No .java files found under '$SrcDir'" }

javac -encoding UTF-8 -d $classesDir $javaFiles

Write-Host "[3/4] Building JAR..."
$manifestPath = Join-Path $OutDir "MANIFEST.MF"
"Manifest-Version: 1.0`r`nMain-Class: $MainClass`r`n" | Set-Content -Encoding ASCII $manifestPath

$jarPath = Join-Path $OutDir "$AppName.jar"
# Create jar (Windows: use jar tool from JDK)
jar cfm $jarPath $manifestPath -C $classesDir .

Write-Host "[4/4] Packaging as portable EXE folder (jpackage app-image)..."
$appImageDir = Join-Path $OutDir "app-image"
$portableRoot = Join-Path $OutDir $PortableDirName
$portableDir = Join-Path $portableRoot $AppName

# Use a short path to avoid Windows max path issues in jpackage
$shortDest = Join-Path $ShortPkgRoot $AppName
if (Test-Path $shortDest) { Remove-Item -Recurse -Force $shortDest }
New-Item -ItemType Directory -Path $shortDest | Out-Null

jpackage `
  --type app-image `
  --name $AppName `
  --input (Resolve-Path $OutDir) `
  --main-jar "$AppName.jar" `
  --main-class $MainClass `
  --dest $shortDest

# Copy back to project dist (both raw app-image and a nicer portable folder)
if (Test-Path $appImageDir) { Remove-Item -Recurse -Force $appImageDir }
New-Item -ItemType Directory -Path $appImageDir | Out-Null
Copy-Item -Recurse -Force (Join-Path $shortDest $AppName) $appImageDir

if (Test-Path $portableRoot) { Remove-Item -Recurse -Force $portableRoot }
New-Item -ItemType Directory -Path $portableRoot | Out-Null
Copy-Item -Recurse -Force (Join-Path $shortDest $AppName) $portableRoot

Write-Host "Done. Portable folder: $portableDir"
Write-Host "Run: $portableDir\\$AppName.exe"
Write-Host "Distribute: zip the entire folder '$portableDir'"
