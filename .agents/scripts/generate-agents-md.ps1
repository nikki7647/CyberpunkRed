param(
    [string]$RulesDir = ".agents/rules",
    [string]$OutputFile = "AGENTS.md"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path -LiteralPath $RulesDir -PathType Container)) {
    throw "Rules directory not found: $RulesDir"
}

$ruleFiles = Get-ChildItem -LiteralPath $RulesDir -File -Filter "*.md" | Sort-Object Name

if (-not $ruleFiles) {
    throw "No rule files found in: $RulesDir"
}

$generatedAt = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss zzz")

$out = New-Object System.Collections.Generic.List[string]
$out.Add("# AGENTS Instructions")
$out.Add("")
$out.Add("> AUTO-GENERATED FILE. DO NOT EDIT DIRECTLY.")
$out.Add(('> Source of truth: `' + $RulesDir + '`'))
$out.Add("> Generated at: $generatedAt")
$out.Add("")
$out.Add(('This file is generated from all markdown files in `' + $RulesDir + '`, sorted by filename.'))
$out.Add("")

foreach ($file in $ruleFiles) {
    $cwd = (Get-Location).Path.TrimEnd('\')
    if ($file.FullName.StartsWith($cwd, [System.StringComparison]::OrdinalIgnoreCase)) {
        $relativePath = $file.FullName.Substring($cwd.Length).TrimStart('\')
    } else {
        $relativePath = $file.FullName
    }
    $out.Add("---")
    $out.Add("")
    $out.Add(('## Source: `' + $relativePath + '`'))
    $out.Add("")
    $content = Get-Content -LiteralPath $file.FullName -Raw
    $out.Add($content.TrimEnd("`r", "`n"))
    $out.Add("")
}

$outText = ($out -join [Environment]::NewLine).TrimEnd() + [Environment]::NewLine
[System.IO.File]::WriteAllText((Resolve-Path -LiteralPath ".").Path + [System.IO.Path]::DirectorySeparatorChar + $OutputFile, $outText)

Write-Output "Generated $OutputFile from $($ruleFiles.Count) rule files."
