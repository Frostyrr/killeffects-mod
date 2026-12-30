$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if (!(Test-Path api.jar)) { & ./prepare.ps1 }
$out=New-Item -ItemType Directory -Path ("build/"+[guid]::NewGuid())
$target=if ((javac -version 2>&1 | Out-String) -match '1\.8\.') { '-source','8','-target','8' } else {'--release','8'}
$files=(Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
javac @target -encoding UTF-8 -cp 'api.jar;mc.jar;lwjgl.jar' -d $out.FullName @files
if ($LASTEXITCODE) {throw 'Compilation failed'}
jar cf KillEffects-1.1.0.jar -C $out.FullName . -C src/main/resources .
if ($LASTEXITCODE) {throw 'Packaging failed'}
