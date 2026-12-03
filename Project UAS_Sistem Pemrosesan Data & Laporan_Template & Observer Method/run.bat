@echo off

javac src/autoreport/observer/*.java src/autoreport/exporter/*.java src/autoreport/scheduler/*.java src/autoreport/*.java

if %errorlevel% equ 0 (
    java -cp "src;lib/*" autoreport.TestExporterMandiri
)