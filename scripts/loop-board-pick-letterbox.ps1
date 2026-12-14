# Throwaway Loop wrapper: run the red BoardView.pickFromWindow letterbox test and print the
# human symptom when Gradle's console summary omits the exception text.
$ErrorActionPreference = 'Continue'
$env:WORLDSMITHS_ENGINE_ROOT = 'C:\Users\assaf\Documents\code\worldsmiths\worldsmiths'
Set-Location $PSScriptRoot\..
& .\gradlew.bat :game:test --tests 'io.github.worldsmiths.prismatrix.puzzle.BoardViewPickFromWindowLetterboxTest' --no-daemon
$code = $LASTEXITCODE
$xml = Join-Path $PWD 'game\build\test-results\test\TEST-io.github.worldsmiths.prismatrix.puzzle.BoardViewPickFromWindowLetterboxTest.xml'
if (Test-Path $xml) {
    Select-String -Path $xml -Pattern 'pick outside present rect' | ForEach-Object { $_.Line }
}
exit $code
