Set-Location "$PSScriptRoot/.."
$cp='KillEffects-1.0.0.jar;lwjgl.jar;tests'
if (!(Test-Path 'natives/lwjgl64.dll')){
 Invoke-WebRequest 'https://libraries.minecraft.net/org/lwjgl/lwjgl/lwjgl-platform/2.9.4-nightly-20150209/lwjgl-platform-2.9.4-nightly-20150209-natives-windows.jar' -OutFile natives.jar
 New-Item -ItemType Directory -Force natives | Out-Null
 Push-Location natives
 try { jar xf ../natives.jar } finally { Pop-Location }
}
javac --release 8 -cp $cp -d tests tests/Frames.java tests/Logic.java
if ($LASTEXITCODE) { throw "Failed to compile tests" }
java -cp $cp com.killeffects.Logic
if ($LASTEXITCODE) { throw "Logic tests failed" }
java --enable-native-access=ALL-UNNAMED '-Djava.library.path=natives' -cp $cp com.killeffects.Frames


