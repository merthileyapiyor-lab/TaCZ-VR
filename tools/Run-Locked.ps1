<#
Runs one game (or server) test through ..\tools\Run-McTest.ps1, holding the lock other sessions on this PC use too, so
only one Minecraft runs at a time.

  .\tools\Run-Locked.ps1 -Name full -Arguments runClient,-Pselftest

Output goes to test-<Name>.log (and .err, .bg) in the project folder.
#>
param(
    [Parameter(Mandatory = $true)] [string] $Name,
    [Parameter(Mandatory = $true)] [string[]] $Arguments,
    [int] $TimeoutSec = 2400,
    [int] $WaitForLockSec = 6000
)
# from powershell -File a list arrives as one string
$Arguments = @($Arguments | ForEach-Object { $_ -split ',(?=-|run)' })
$project = Split-Path $PSScriptRoot
$shared = Join-Path (Split-Path $project) 'tools'
$lock = Join-Path $shared 'mc-test.lock'
$deadline = (Get-Date).AddSeconds($WaitForLockSec)
$mine = $false
while (-not $mine) {
    try {
        New-Item -ItemType Directory -Path $lock -ErrorAction Stop | Out-Null
        $mine = $true
    } catch {
        $held = Get-Item $lock -ErrorAction SilentlyContinue
        if ($held -and $held.CreationTime -lt (Get-Date).AddMinutes(-45)) {
            Write-Output "stale lock from $($held.CreationTime), taking it over"
            Remove-Item $lock -Recurse -Force -Confirm:$false
            continue
        }
        if ((Get-Date) -gt $deadline) { Write-Output 'no lock'; exit 2 }
        Start-Sleep -Seconds 10
    }
}
try {
    "lock taken $(Get-Date -Format HH:mm:ss)"
    & (Join-Path $shared 'Run-McTest.ps1') -Project $project -Arguments $Arguments -Log (Join-Path $project "test-$Name.log") -TimeoutSec $TimeoutSec
} finally {
    Remove-Item $lock -Recurse -Force -Confirm:$false -ErrorAction SilentlyContinue
    "lock released $(Get-Date -Format HH:mm:ss)"
}
