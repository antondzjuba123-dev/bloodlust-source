# Packs the built mod into one Windows installer: dist\Bloodlust-Installer-<version>.exe
# Build the mod first (.\gradlew.bat assemble), then run this. It uses the C# compiler that comes with Windows.
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$settings = @{}
Get-Content "$project\gradle.properties" | Where-Object { $_ -match '^\s*([\w.]+)\s*=\s*(.+?)\s*$' } | ForEach-Object { $settings[$Matches[1]] = $Matches[2] }
$version = $settings['version']
$minecraft = $settings['minecraft_version']
$jarName = "bloodlust-$minecraft-$version.jar"
$jar = "$project\build\libs\$jarName"
if (-not (Test-Path $jar)) { throw "$jar is not there. Run .\gradlew.bat assemble first." }
$minLoader = ((Get-Content "$project\src\main\resources\fabric.mod.json" -Raw | ConvertFrom-Json).depends.fabricloader) -replace '[^\d.]', ''

# Fabric's own description of the version that the launcher starts. It only has to be fetched when Fabric or Minecraft changes.
$loader = $settings['loader_version']
$fabric = "$PSScriptRoot\fabric-loader-$loader-$minecraft.json"
if (-not (Test-Path $fabric)) { Invoke-WebRequest -UseBasicParsing "https://meta.fabricmc.net/v2/versions/loader/$minecraft/$loader/profile/json" -OutFile $fabric }
$described = Get-Content $fabric -Raw | ConvertFrom-Json
if ($described.id -ne "fabric-loader-$loader-$minecraft" -or $described.inheritsFrom -ne $minecraft) { throw "$fabric is about something else." }

$work = "$project\build\installer"
New-Item -ItemType Directory -Force $work, "$project\dist" | Out-Null

@"
[assembly: System.Reflection.AssemblyTitle("Bloodlust Installer")]
[assembly: System.Reflection.AssemblyProduct("Bloodlust")]
[assembly: System.Reflection.AssemblyVersion("$version.0")]
[assembly: System.Reflection.AssemblyFileVersion("$version.0")]
namespace Bloodlust.Installer {
	public static class BuildInfo {
		public const string Version = "$version";
		public const string Minecraft = "$minecraft";
		public const string Loader = "$loader";
		public const string MinLoader = "$minLoader";
		public const string JarName = "$jarName";
	}
}
"@ | Set-Content "$work\BuildInfo.cs" -Encoding UTF8

# An .ico is a list of sizes followed by the pictures, which may be PNGs.
Add-Type -AssemblyName System.Drawing
$source = [Drawing.Image]::FromFile("$project\branding\icon-dark-512.png")
$pictures = foreach ($size in 16, 24, 32, 48, 64, 256) {
	$picture = New-Object Drawing.Bitmap($size, $size)
	$graphics = [Drawing.Graphics]::FromImage($picture)
	$graphics.InterpolationMode = 'HighQualityBicubic'
	$graphics.PixelOffsetMode = 'HighQuality'
	$graphics.DrawImage($source, 0, 0, $size, $size)
	$stream = New-Object IO.MemoryStream
	$picture.Save($stream, [Drawing.Imaging.ImageFormat]::Png)
	$graphics.Dispose(); $picture.Dispose()
	[pscustomobject]@{ Size = $size; Bytes = $stream.ToArray() }
}
$source.Dispose()
[IO.File]::WriteAllBytes("$work\profile.png", ($pictures | Where-Object Size -eq 64).Bytes)
$ico = New-Object IO.BinaryWriter([IO.File]::Create("$work\installer.ico"))
$ico.Write([uint16]0); $ico.Write([uint16]1); $ico.Write([uint16]$pictures.Count)
$offset = 6 + 16 * $pictures.Count
foreach ($p in $pictures) {
	$ico.Write([byte]($p.Size % 256)); $ico.Write([byte]($p.Size % 256)); $ico.Write([uint16]0); $ico.Write([uint16]1); $ico.Write([uint16]32)
	$ico.Write([uint32]$p.Bytes.Length); $ico.Write([uint32]$offset)
	$offset += $p.Bytes.Length
}
foreach ($p in $pictures) { $ico.Write([byte[]]$p.Bytes) }
$ico.Close()

$framework = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319"
$exe = "$project\dist\Bloodlust-Installer-$version.exe"
& "$framework\csc.exe" /nologo /target:winexe /optimize+ /warn:4 /codepage:65001 "/out:$exe" "/win32icon:$work\installer.ico" `
	"/win32manifest:$PSScriptRoot\app.manifest" "/lib:$framework\WPF" `
	/reference:PresentationFramework.dll /reference:PresentationCore.dll /reference:WindowsBase.dll "/reference:$framework\System.Xaml.dll" /reference:System.Web.Extensions.dll `
	"/resource:$jar,mod.jar" "/resource:$PSScriptRoot\Window.xaml,window.xaml" "/resource:$project\branding\logo-transparent-1024.png,logo.png" `
	"/resource:$fabric,fabric.json" "/resource:$work\profile.png,icon.png" `
	"$PSScriptRoot\Installer.cs" "$work\BuildInfo.cs"
if ($LASTEXITCODE -ne 0) { throw 'The installer did not compile.' }
Get-Item $exe
