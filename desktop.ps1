$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
$hashes = @{
    web = "0B089740F4F6EE2C395F4F0041418BFD7512523426246A571A2427E7EC4222EA"
    media = "A72F02B0863DE5616776658EC54360B7E7694C55734B1369CE63D9B10CE67F4B"
    base = "99541DF56CD25016D80C328C1223F895B038D91A5A4425E17B0EF4CBE4A2660F"
    graphics = "70A76F1AD42190B94E28513B4092A4BAD183BAF40D053EC14C11F7F44640CFD4"
    controls = "1B9D5D6BE6AD4C46FF897345071C6D1567FB9B8F60C7C8B276385E433A67C9EA"
}
New-Item -Type Directory -Force bin/fx,bin/desktop | Out-Null
foreach ($m in $hashes.Keys) {
    $jar = "bin/fx/$m.jar"
    if (!(Test-Path $jar)) {
        Write-Host "Downloading JavaFX $m..."
        Invoke-WebRequest "https://repo.maven.apache.org/maven2/org/openjfx/javafx-$m/17.0.14/javafx-$m-17.0.14-win.jar" -UseBasicParsing -OutFile $jar
    }
    if ((Get-FileHash $jar).Hash -ne $hashes[$m]) { throw "Invalid checksum for $jar" }
}
$fx = @("--module-path","bin/fx","--add-modules","javafx.controls,javafx.web")
javac --release 17 -encoding UTF-8 @fx -d bin/desktop *.java desktop/*.java
if ($LASTEXITCODE) { exit $LASTEXITCODE }
if ($args -contains "--build-only") { exit 0 }
java @fx -cp bin/desktop MetroDesktop @args
exit $LASTEXITCODE

