@echo off
setlocal
cd /d "%~dp0"
set "JDK_VER=25"
set "GRADLE_VER=9.4.1"
set "TOOLS=%~dp0.tools"
if not exist "%TOOLS%" mkdir "%TOOLS%"

echo ==== [1/3] Java %JDK_VER% ====
if exist "%TOOLS%\jdk\bin\java.exe" goto have_jdk
echo Downloading Java %JDK_VER% (first time only, please wait)...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/%JDK_VER%/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile '%TOOLS%\jdk.zip'; if (Test-Path '%TOOLS%\jdk_tmp') { Remove-Item -Recurse -Force '%TOOLS%\jdk_tmp' }; Expand-Archive -Force '%TOOLS%\jdk.zip' '%TOOLS%\jdk_tmp'; Move-Item (Get-ChildItem '%TOOLS%\jdk_tmp')[0].FullName '%TOOLS%\jdk'; Remove-Item -Force '%TOOLS%\jdk.zip'; Remove-Item -Recurse -Force '%TOOLS%\jdk_tmp'"
if not exist "%TOOLS%\jdk\bin\java.exe" goto fail
:have_jdk
set "JAVA_HOME=%TOOLS%\jdk"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ==== [2/3] Gradle %GRADLE_VER% ====
if exist "%TOOLS%\gradle-%GRADLE_VER%\bin\gradle.bat" goto have_gradle
echo Downloading Gradle %GRADLE_VER% (first time only)...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VER%-bin.zip' -OutFile '%TOOLS%\gradle.zip'; Expand-Archive -Force '%TOOLS%\gradle.zip' '%TOOLS%'; Remove-Item -Force '%TOOLS%\gradle.zip'"
if not exist "%TOOLS%\gradle-%GRADLE_VER%\bin\gradle.bat" goto fail
:have_gradle

echo ==== Connection check (Fabric Maven) ====
curl.exe -s -m 20 -o NUL -w "maven.fabricmc.net top: HTTP %%{http_code}\n" https://maven.fabricmc.net/
curl.exe -s -m 20 -o NUL -w "loom 1.18.4 pom: HTTP %%{http_code}\n" https://maven.fabricmc.net/net/fabricmc/fabric-loom/net.fabricmc.fabric-loom.gradle.plugin/1.18.4/net.fabricmc.fabric-loom.gradle.plugin-1.18.4.pom
echo Latest Loom versions on the server:
curl.exe -s -m 20 https://maven.fabricmc.net/net/fabricmc/fabric-loom/net.fabricmc.fabric-loom.gradle.plugin/maven-metadata.xml | findstr /i "latest release"
echo.
echo (Please take a screenshot of this window now, then press any key to continue)
pause

echo ==== [3/3] Building the mod (first time takes several minutes) ====
call "%TOOLS%\gradle-%GRADLE_VER%\bin\gradle.bat" build --no-daemon
if errorlevel 1 goto fail

echo.
echo ===== DONE! =====
echo The jar is in the build\libs folder.
echo Use the file WITHOUT "-sources" in its name.
explorer "%~dp0build\libs"
pause
exit /b 0

:fail
echo.
echo ===== FAILED =====
echo Please send a screenshot of this window (or copy the error text).
pause
exit /b 1
