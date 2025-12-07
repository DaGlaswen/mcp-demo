@REM ----------------------------------------------------------------------------
@REM Лицензировано Apache Software Foundation (ASF) в соответствии с одним
@REM или несколькими соглашениями о лицензировании участников. См. файл NOTICE
@REM для получения дополнительной информации
@REM о праве собственности на авторские права. ASF лицензирует этот файл
@REM для вас в соответствии с Apache License, версия 2.0 (the
@REM "License"); вы можете использовать этот файл только в соответствии с лицензией.
@REM Вы можете получить копию лицензии на
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Если не указано иное в соответствии с действующим законодательством или согласовано в письменной форме,
@REM программное обеспечение, распространяемое по лицензии, распространяется на условиях
@REM "AS IS", БЕЗ ГАРАНТИЙ ИЛИ УСЛОВИЙ ЛЮБОГО РОДА,
@REM явных или подразумеваемых. См. лицензию для получения информации
@REM о конкретном языке, регулирующем разрешения и ограничения
@REM по лицензии.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Скрипт запуска Maven2
@REM
@REM Необходимые переменные окружения:
@REM JAVA_HOME - расположение домашней директории JDK
@REM
@REM Необязательные переменные окружения
@REM M2_HOME - расположение домашней директории установленного maven2
@REM MAVEN_BATCH_ECHO - установить в 'on' для включения эхо-печати команд batch
@REM MAVEN_BATCH_PAUSE - установить в 'on' для ожидания нажатия клавиши перед завершением
@REM MAVEN_OPTS - параметры, передаваемые в Java VM при запуске Maven
@REM     например, для отладки самого Maven, используйте
@REM set MAVEN_OPTS=-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=8000
@REM MAVEN_SKIP_RC - флаг для отключения загрузки файлов mavenrc
@REM ----------------------------------------------------------------------------

@REM Begin all REM lines with '@' in case MAVEN_BATCH_ECHO is 'on'
@echo off
@REM set title of command window
title %0
@REM enable echoing my setting MAVEN_BATCH_ECHO to 'on'
@if "%MAVEN_BATCH_ECHO%" == "on"  echo %MAVEN_BATCH_ECHO%

@REM set %HOME% to equivalent of $HOME
if "%HOME%" == "" (set "HOME=%HOMEDRIVE%%HOMEPATH%")

@REM Execute a user defined script before this one
if not "%MAVEN_SKIP_RC%" == "" goto skipRcPre
@REM check for pre script, once with legacy .bat ending and once with .cmd ending
if exist "%HOME%\mavenrc_pre.bat" call "%HOME%\mavenrc_pre.bat"
if exist "%HOME%\mavenrc_pre.cmd" call "%HOME%\mavenrc_pre.cmd"
:skipRcPre

@setlocal

set ERROR_CODE=0

@REM To isolate internal variables from possible post scripts, we use another setlocal
@setlocal

@REM ==== START VALIDATION ====
if not "%JAVA_HOME%" == "" goto OkJHome

echo.
echo Ошибка: JAVA_HOME не найден в вашем окружении. >&2
echo Пожалуйста, установите переменную JAVA_HOME в вашем окружении, чтобы она соответствовала >&2
echo расположению вашей установки Java. >&2
echo.
goto error

:OkJHome
if exist "%JAVA_HOME%\bin\java.exe" goto init

echo.
echo Ошибка: JAVA_HOME установлен в недействительный каталог. >&2
echo JAVA_HOME = "%JAVA_HOME%" >&2
echo Пожалуйста, установите переменную JAVA_HOME в вашем окружении, чтобы она соответствовала >&2
echo расположению вашей установки Java. >&2
echo.
goto error

@REM ==== END VALIDATION ====

:init

@REM Найти базовую директорию проекта, т.е. директорию, содержащую папку ".mvn".
@REM Возврат к текущей рабочей директории, если не найдено.

set MAVEN_PROJECTBASEDIR=%MAVEN_BASEDIR%
IF NOT "%MAVEN_PROJECTBASEDIR%"=="" goto endDetectBaseDir

set EXEC_DIR=%CD%
set WDIR=%EXEC_DIR%
:findBaseDir
IF EXIST "%WDIR%"\.mvn goto baseDirFound
cd ..
IF "%WDIR%"=="%CD%" goto baseDirNotFound
set WDIR=%CD%
goto findBaseDir

:baseDirFound
set MAVEN_PROJECTBASEDIR=%WDIR%
cd "%EXEC_DIR%"
goto endDetectBaseDir

:baseDirNotFound
set MAVEN_PROJECTBASEDIR=%EXEC_DIR%
cd "%EXEC_DIR%"

:endDetectBaseDir

IF NOT EXIST "%MAVEN_PROJECTBASEDIR%\.mvn\jvm.config" goto endReadAdditionalConfig

@setlocal EnableExtensions EnableDelayedExpansion
for /F "usebackq delims=" %%a in ("%MAVEN_PROJECTBASEDIR%\.mvn\jvm.config") do set JVM_CONFIG_MAVEN_PROPS=!JVM_CONFIG_MAVEN_PROPS! %%a
@endlocal & set JVM_CONFIG_MAVEN_PROPS=%JVM_CONFIG_MAVEN_PROPS%

:endReadAdditionalConfig

SET MAVEN_JAVA_EXE="%JAVA_HOME%\bin\java.exe"
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

set DOWNLOAD_URL="https://repo.maven.apache.org/maven2/io/takari/maven-wrapper/0.5.2/maven-wrapper-0.5.2.jar"

FOR /F "tokens=1,2 delims==" %%A IN ("%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties") DO (
    IF "%%A"=="wrapperUrl" SET DOWNLOAD_URL=%%B
)

@REM Расширение для автоматической загрузки maven-wrapper.jar из Maven-central
@REM Это позволяет использовать maven wrapper в проектах, где запрещена проверка бинарных данных.
if exist %WRAPPER_JAR% (
    echo Найден %WRAPPER_JAR%
) else (
	if not "%MVNW_REPOURL%" == "" (
	  SET DOWNLOAD_URL="%MVNW_REPOURL%/io/takari/maven-wrapper/0.5.2/maven-wrapper-0.5.2.jar"
	)
    echo Не удалось найти %WRAPPER_JAR%, загружаю ...
	echo Загрузка из: %DOWNLOAD_URL%
	
    powershell -Command "&{"^
		"$webclient = new-object System.Net.WebClient;"^
		"if (-not ([string]::IsNullOrEmpty('%MVNW_USERNAME%') -and [string]::IsNullOrEmpty('%MVNW_PASSWORD%'))) {"^
		"$webclient.Credentials = new-object System.Net.NetworkCredential('%MVNW_USERNAME%', '%MVNW_PASSWORD%');"^
		"}"^
		"[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $webclient.DownloadFile('%DOWNLOAD_URL%', '%WRAPPER_JAR%')"^
		"}"
    echo Завершена загрузка %WRAPPER_JAR%
)
@REM Конец расширения

%MAVEN_JAVA_EXE% %JVM_CONFIG_MAVEN_PROPS% %MAVEN_OPTS% %MAVEN_DEBUG_OPTS% -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %MAVEN_CONFIG% %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
@endlocal & set ERROR_CODE=%ERROR_CODE%

if not "%MAVEN_SKIP_RC%" == "" goto skipRcPost
@REM проверить наличие post-скрипта, сначала с legacy .bat расширением, затем с .cmd расширением
if exist "%HOME%\mavenrc_post.bat" call "%HOME%\mavenrc_post.bat"
if exist "%HOME%\mavenrc_post.cmd" call "%HOME%\mavenrc_post.cmd"
:skipRcPost

@REM приостановить скрипт, если MAVEN_BATCH_PAUSE установлен в 'on'
if "%MAVEN_BATCH_PAUSE%" == "on" pause

if "%MAVEN_TERMINATE_CMD%" == "on" exit %ERROR_CODE%

exit /B %ERROR_CODE%
