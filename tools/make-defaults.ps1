# Takes the owner's settings (Modrinth profile) as the start settings for every player.
# Left out: Protection / online counter, own texture packs, own pictures, presets, language, menu key, the yellow ! marks.
# Writes src/res/xletxzx_defaults/main.json and menu.json. Raise DEF_VER in both Config.java files to give it to everyone again.
$ErrorActionPreference = 'Stop'
$cfg = Join-Path $env:APPDATA 'ModrinthApp\profiles\XLetxzX Styles\config'
$out = Join-Path (Split-Path -Parent $PSScriptRoot) 'src\res\xletxzx_defaults'
New-Item -ItemType Directory -Force $out | Out-Null

$m = Get-Content (Join-Path $cfg 'xletxzx_visuals_main.json') -Raw -Encoding UTF8 | ConvertFrom-Json
foreach ($k in 'privacy','seenNew','markAll','mix','favTiles','editPack','installedPacks','packMerged','packsEverywhere',
               'presetStart','presetLast','presetDefault','nick','defVer') { $m.PSObject.Properties.Remove($k) }
foreach ($k in 'menuKey','forceEnglish','englishSet','discord') { $m.fx.PSObject.Properties.Remove($k) }
foreach ($k in 'cape','slotPic') { $m.cos.PSObject.Properties.Remove($k) }
$m.title.PSObject.Properties.Remove('text')
[IO.File]::WriteAllText((Join-Path $out 'main.json'), ($m | ConvertTo-Json -Depth 30), (New-Object Text.UTF8Encoding $false))

$u = Get-Content (Join-Path $cfg 'xletxzx_visuals_menu.json') -Raw -Encoding UTF8 | ConvertFrom-Json
foreach ($k in 'bgImage','lookVer','tourAuto','tutoDone','defVer') { $u.PSObject.Properties.Remove($k) }
[IO.File]::WriteAllText((Join-Path $out 'menu.json'), ($u | ConvertTo-Json -Depth 30), (New-Object Text.UTF8Encoding $false))
"main.json + menu.json written"
