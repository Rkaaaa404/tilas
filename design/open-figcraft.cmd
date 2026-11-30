@echo off
rem Opens the Tilas design in FigCraft with the control channel Claude Code attaches to (port 7979).
set "P=%~dp0.."
start "" "C:\Program Files\ArtCraft\FigCraft\figcraft.exe" --control 7979 --automation-read-root "%P%" --automation-read-root "D:\main\Downloads" --automation-write-root "%~dp0." "%~dp0tilas-wireframe.figcraft"
