# Build with a Windows x64 JDK 17. Each run uses a fresh staging directory.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function Check-Exit { if ($LASTEXITCODE) { throw "Build failed ($LASTEXITCODE)" } }
powershell.exe -NoProfile -File .\desktop.ps1 --build-only
Check-Exit
java -cp bin/desktop PlannerBundle
Check-Exit
$stage = "bin/package-" + [guid]::NewGuid().ToString('N')
New-Item -ItemType Directory "$stage/input" -Force | Out-Null
jar --create --file "$stage/input/MetroMind.jar" -C bin/desktop . -C bin MetroMind.html
Check-Exit
jpackage --type app-image --dest $stage --name MetroMind --app-version 1.0.0 --input "$stage/input" --main-jar MetroMind.jar --main-class MetroDesktop --module-path bin/fx --add-modules javafx.controls,javafx.web
Check-Exit
# Maven distributes the native JavaFX libraries inside each module JAR.
Add-Type -AssemblyName System.IO.Compression.FileSystem
foreach ($file in Get-ChildItem bin/fx/*.jar) {
    $zip = [IO.Compression.ZipFile]::OpenRead($file.FullName)
    try {
        foreach ($entry in $zip.Entries) {
            if ($entry.Name -like '*.dll') {
                [IO.Compression.ZipFileExtensions]::ExtractToFile($entry,"$PWD/$stage/MetroMind/runtime/bin/$($entry.Name)",$true)
            }
        }
    } finally { $zip.Dispose() }
}
$legal = "$stage/MetroMind/runtime/legal/openjfx"
New-Item -ItemType Directory -Force $legal | Out-Null
$source = 'https://raw.githubusercontent.com/openjdk/jfx17u/dd3c3615967fff280a427ea4304fba9b6502b9be'
$files = @('LICENSE','ADDITIONAL_LICENSE_INFO')
$modules = @{graphics='jpeg_fx mesa3d'; media='directshow glib gstreamer libffi'; web='icu_web libxml2 libxslt webkit'}
foreach ($module in $modules.Keys) {
    foreach ($notice in $modules[$module].Split(' ')) {
        $files += "modules/javafx.$module/src/main/legal/$notice.md"
    }
}
foreach ($file in $files) {
    Invoke-WebRequest "$source/$file" -UseBasicParsing -OutFile "$legal/$(Split-Path $file -Leaf)"
}
'OpenJFX 17.0.14 source https://github.com/openjdk/jfx17u/tree/dd3c3615967fff280a427ea4304fba9b6502b9be' | Set-Content "$legal/SOURCE.txt"
tar.exe -a -cf bin/MetroMind-Windows-x64.zip -C $stage MetroMind
Check-Exit
Write-Output "$stage/MetroMind/MetroMind.exe"
