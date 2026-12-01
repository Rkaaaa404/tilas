@echo off
rem Opens the Tilas design in FigCraft with the control channel Claude Code attaches to (port 7979).
rem Override FIGCRAFT if FigCraft is installed elsewhere.
if not defined FIGCRAFT set "FIGCRAFT=C:\Program Files\ArtCraft\FigCraft\figcraft.exe"
set "P=%~dp0.."
start "" "%FIGCRAFT%" --control 7979 --automation-read-root "%P%" --automation-write-root "%~dp0." "%~dp0tilas-wireframe.figcraft"
