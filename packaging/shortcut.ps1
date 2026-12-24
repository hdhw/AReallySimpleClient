# Puts an AReallySimpleClient shortcut on the desktop that starts the client through Prism Launcher.
param([Parameter(Mandatory)][string]$Instance)
$prism = @("$env:LOCALAPPDATA\Programs\PrismLauncher\prismlauncher.exe", "$env:ProgramFiles\PrismLauncher\prismlauncher.exe") | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $prism) { throw 'Prism Launcher is not installed. Get it from https://prismlauncher.org and run this again.' }
$link = (New-Object -ComObject WScript.Shell).CreateShortcut((Join-Path ([Environment]::GetFolderPath('Desktop')) 'AReallySimpleClient.lnk'))
$link.TargetPath = $prism
$link.Arguments = '--launch AReallySimpleClient'
$link.IconLocation = Join-Path $Instance 'areallysimpleclient.ico'
$link.Description = 'AReallySimpleClient for Minecraft 1.8.9'
$link.Save()

# A Prism that is already open scanned the folder before it was filled. Any change in there makes it look again.
$nudge = Join-Path (Split-Path $Instance) '.areallysimpleclient-refresh'
New-Item -ItemType Directory -Force $nudge | Out-Null
Start-Sleep -Milliseconds 500
Remove-Item $nudge
