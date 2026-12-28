# Draws the capes in src/main/resources/assets/bloodlust/textures/cape. Needs Windows (System.Drawing).
# Usage: powershell -File tools/build_capes.ps1
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$out = Join-Path $PSScriptRoot '..\src\main\resources\assets\bloodlust\textures\cape'
New-Item -ItemType Directory -Force $out | Out-Null
$logo = [Drawing.Image]::FromFile((Join-Path $PSScriptRoot '..\branding\logo-transparent-1024.png'))

# The game's layout is 64 x 32. Eight times that keeps the gradient and the logo smooth.
$s = 8
$capes = @{
	dusk     = '#9D6BFF', '#3FE0E8', '#F2EFFB'
	ember    = '#FF6B7D', '#FFC15E', '#FFF4DC'
	aurora   = '#1E7F78', '#B7F064', '#F1FFE0'
	midnight = '#0E0B16', '#3A2D6B', '#C9BCFF'
	# For supporters.
	bloodlust = '#1B1B20', '#A32636', '#F3F3F6'
	gold     = '#F6D77A', '#B9791F', '#2B1D0A'
}

# The outline of a wing on its 10 x 20 sheet: narrow at the shoulder, wide in the middle, rounded at the tip.
$wing = @((0, 0), (5.5, 0), (7.6, 1.6), (9, 5), (10, 9.5), (10, 18.4), (9.4, 20), (4, 20), (2.4, 18.4), (1, 15.6), (0, 12))

foreach ($name in $capes.Keys) {
	$top, $bottom, $light = $capes[$name] | ForEach-Object { [Drawing.ColorTranslator]::FromHtml($_) }
	$image = New-Object Drawing.Bitmap (64 * $s), (32 * $s)
	$g = [Drawing.Graphics]::FromImage($image)
	# No smoothing here. Half see-through pixels at the borders show up as dark seams in the game.
	$g.SmoothingMode = 'None'

	function Get-Mixed([double]$t) {
		[Drawing.Color]::FromArgb([int]($top.R + ($bottom.R - $top.R) * $t), [int]($top.G + ($bottom.G - $top.G) * $t),
			[int]($top.B + ($bottom.B - $top.B) * $t))
	}

	# Fills an area given in the game's units. The gradient runs from $start to $end of the way between both colours.
	function Add-Area([double]$x, [double]$y, [double]$width, [double]$height, [double]$start, [double]$end) {
		$rows = [int]($height * $s)

		for ($row = 0; $row -lt $rows; $row++) {
			$brush = New-Object Drawing.SolidBrush (Get-Mixed ($start + ($end - $start) * ($row + 0.5) / $rows))
			$g.FillRectangle($brush, [int]($x * $s), [int]($y * $s) + $row, [int]($width * $s), 1)
			$brush.Dispose()
		}
	}

	# The same, but only inside an outline.
	function Add-Shape($outline, [double]$x, [double]$y, [double]$width, [double]$height, [double]$start, [double]$end) {
		$points = [Drawing.PointF[]]($outline | ForEach-Object {
			New-Object Drawing.PointF ([float](($x + $_[0]) * $s)), ([float](($y + $_[1]) * $s)) })
		$path = New-Object Drawing.Drawing2D.GraphicsPath
		$path.AddPolygon($points)
		$g.SetClip($path)
		Add-Area $x $y $width $height $start $end
		$g.ResetClip()
		$path.Dispose()
	}

	# The cape: the edge at the shoulders, the edge at the bottom, then all four sides.
	Add-Area 1 0 10 1 0 0
	Add-Area 11 0 10 1 1 1
	Add-Area 0 1 22 16 0 1

	# The side others see has the logo on it.
	$g.InterpolationMode = 'HighQualityBicubic'
	$tint = New-Object Drawing.Imaging.ColorMatrix
	$tint.Matrix00 = 0; $tint.Matrix11 = 0; $tint.Matrix22 = 0
	$tint.Matrix40 = $light.R / 255; $tint.Matrix41 = $light.G / 255; $tint.Matrix42 = $light.B / 255
	$attributes = New-Object Drawing.Imaging.ImageAttributes
	$attributes.SetColorMatrix($tint)
	$place = New-Object Drawing.Rectangle ([int](2.8 * $s)), ([int](4.4 * $s)), ([int](6.4 * $s)), ([int](6.4 * $s))
	$g.DrawImage($logo, $place, 0, 0, $logo.Width, $logo.Height, 'Pixel', $attributes)
	$attributes.Dispose()

	# Elytra take their colours from here. Only the wing itself is filled, otherwise it would look like a plank.
	Add-Shape $wing 36 2 10 20 0 1

	# The thin sides of the wing, which run out to nothing: along the outside, along the back, at the shoulder and at the tip.
	Add-Shape @((1, 0), (2, 0), (2, 12)) 34 2 2 12 0 0.6
	Add-Shape @((0, 0), (1, 3), (1, 6), (0, 8.9)) 22 11.5 2 8.9 0.475 0.92
	Add-Area 28.5 0 5.5 1 0 0
	Add-Area 34.6 0 5.4 1 1 1

	$g.Dispose()
	$image.Save((Join-Path $out "$name.png"), [Drawing.Imaging.ImageFormat]::Png)
	$image.Dispose()
}

$logo.Dispose()
