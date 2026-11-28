@echo off
cd /d "%~dp0"
javac -d out -sourcepath src src\webrunner\Main.java && java -cp out webrunner.Main
