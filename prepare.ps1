param([string]$Client="$env:APPDATA\.minecraft\versions\1.7.10\1.7.10.jar")
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$forge='https://maven.minecraftforge.net/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forge-1.7.10-10.13.4.1614-1.7.10'
Invoke-WebRequest "$forge-userdev.jar" -OutFile dev.jar
Invoke-WebRequest "$forge-universal.jar" -OutFile forge.jar
Invoke-WebRequest "https://maven.minecraftforge.net/net/md-5/SpecialSource/1.7.4/SpecialSource-1.7.4-shaded.jar" -OutFile ss.jar
Invoke-WebRequest 'https://libraries.minecraft.net/org/lwjgl/lwjgl/lwjgl/2.9.4-nightly-20150209/lwjgl-2.9.4-nightly-20150209.jar' -OutFile lwjgl.jar
jar xf dev.jar conf/packaged.srg
java -jar ss.jar -i $Client -o mc.jar -m conf/packaged.srg
if ($LASTEXITCODE) {throw 'Client mapping failed'}
java -jar ss.jar -i forge.jar -o api.jar -m conf/packaged.srg
if ($LASTEXITCODE) {throw 'Forge mapping failed'}
