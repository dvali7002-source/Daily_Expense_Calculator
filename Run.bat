
@echo off
cd /d "%~dp0"
java --enable-native-access=javafx.graphics --module-path "C:\Users\skibr\Downloads\openjfx-25_windows-x64_bin-sdk\javafx-sdk-25\lib" --add-modules javafx.controls DailyExpenseCalculator
pause
