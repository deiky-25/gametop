@echo off
title GAMETOP - VERSI PRESENTASI (FRONTEND)
color 0B
cls

echo ======================================================================
echo           GAMETOP - PRESENTASI FRONTEND (STANDALONE)
echo        Tanpa server dan database, langsung dibuka di browser
echo ======================================================================
echo.
echo  Membuka halaman utama...
start "" "%~dp0frontend\index.html"
echo.
echo  [OK] Berhasil dibuka di browser!
echo  Login: ketik email admin@gametop.id untuk masuk ke dashboard admin,
echo         email lain (misal nama@email.com) untuk halaman customer.
echo.
ping -n 7 127.0.0.1 >nul
exit
