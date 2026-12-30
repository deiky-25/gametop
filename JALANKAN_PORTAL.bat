@echo off
setlocal
title GAMETOP - TOP UP GAME (PORTAL)
color 0E
cls

:: =====================================================================
::  Isi password root MySQL XAMPP di sini jika ada (kosongkan jika tidak ada)
set "PASSWORD_MYSQL="
::  Port aplikasi
set "PORT=9090"
:: =====================================================================

if not "%PASSWORD_MYSQL%"=="" set "DB_PASSWORD=%PASSWORD_MYSQL%"
set "APP_DIR=%~dp0gametop-portal"
set "JAR=%APP_DIR%\target\gametop-1.0.0.jar"

echo ======================================================================
echo                 GAMETOP - TOP UP GAME ONLINE
echo        Tugas Besar Pemrograman Berorientasi Objek (Java + JDBC)
echo ======================================================================
echo.

:: 1. Cek MySQL XAMPP di port 3307
netstat -ano | findstr ":3307" >nul 2>&1
if %errorlevel% equ 0 (
    echo  [OK] MySQL terdeteksi aktif di port 3307.
) else (
    echo  [..] MySQL belum aktif, mencoba menyalakan MySQL XAMPP...
    if exist "C:\xampp\mysql\bin\mysqld.exe" (
        start "" /b "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --console
        ping -n 5 127.0.0.1 >nul
        echo  [OK] MySQL XAMPP dijalankan.
    ) else (
        echo  [PERINGATAN] mysqld.exe tidak ditemukan di C:\xampp\mysql\bin\
        echo  Nyalakan MySQL lewat XAMPP Control Panel terlebih dahulu.
    )
)
echo.

:: 2. Cek Java
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo  [GAGAL] Java tidak ditemukan. Install JDK 17 terlebih dahulu.
    pause
    exit /b 1
)

:: 3. Cek apakah server sudah berjalan
netstat -ano | findstr ":%PORT% " | findstr "LISTENING" >nul 2>&1
if %errorlevel% equ 0 (
    echo  [OK] Server GameTop sudah aktif di port %PORT%.
    goto buka
)

:: 4. Build ulang (supaya perubahan kode / password ikut terpakai)
set "MVN="
where mvn >nul 2>&1 && set "MVN=mvn"
if "%MVN%"=="" if exist "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" set "MVN=C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
if not "%MVN%"=="" (
    echo  [..] Membangun aplikasi dengan Maven, tunggu sebentar...
    pushd "%APP_DIR%"
    call "%MVN%" -q -DskipTests package
    popd
) else (
    echo  [INFO] Maven tidak ditemukan, memakai hasil build yang sudah ada.
)
if not exist "%JAR%" (
    echo  [GAGAL] File %JAR% tidak ada.
    echo  Buka folder gametop-portal di NetBeans lalu klik Clean and Build.
    pause
    exit /b 1
)

:: 5. Jalankan server
echo  [..] Menjalankan server GameTop (Spring Boot)...
pushd "%APP_DIR%"
start "GameTop Server (Port %PORT%)" /min java -jar "%JAR%"
popd

:: Tunggu sampai port terbuka (maks. 60 detik)
set /a TUNGGU=0
:tunggu
ping -n 3 127.0.0.1 >nul
netstat -ano | findstr ":%PORT% " | findstr "LISTENING" >nul 2>&1
if %errorlevel% equ 0 goto siap
set /a TUNGGU+=2
if %TUNGGU% lss 60 goto tunggu
echo  [GAGAL] Server belum aktif setelah 60 detik.
echo  Lihat jendela "GameTop Server" untuk pesan error (biasanya password MySQL salah).
pause
exit /b 1

:siap
echo  [OK] Server aktif di http://localhost:%PORT%

:buka
echo.
echo ======================================================================
echo  APLIKASI SIAP DIGUNAKAN!
echo ======================================================================
echo.
echo  Membuka browser ke http://localhost:%PORT% ...
start http://localhost:%PORT%/
echo.
echo  AKUN:
echo  ------------------------------------------------------------------
echo  - Customer : buat akun sendiri lewat tombol Daftar
echo  - Admin    : admin@gametop.id      sandi: admin123  (ganti di Profil)
echo  ------------------------------------------------------------------
echo.
echo  [INFO] Jangan tutup jendela ini selama aplikasi dipakai.
echo  Tekan sembarang tombol untuk menghentikan server...
pause >nul

taskkill /f /fi "WINDOWTITLE eq GameTop Server*" >nul 2>&1
endlocal
exit
