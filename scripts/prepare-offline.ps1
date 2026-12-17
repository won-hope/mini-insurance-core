$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location $projectRoot

try {
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
        throw 'JDK 21 is required. Install it and configure JAVA_HOME before preparing offline use.'
    }

    $javaVersion = (& java -version 2>&1 | Out-String)
    if ($LASTEXITCODE -ne 0 -or $javaVersion -notmatch 'version "21(?:\.|")') {
        throw "JDK 21 is required. Detected: $javaVersion"
    }

    if (-not (Get-Command code -ErrorAction SilentlyContinue)) {
        throw 'VS Code CLI "code" is required. Add it to PATH or install the recommended extensions manually.'
    }

    $extensions = @(
        'vscjava.vscode-java-pack',
        'vscjava.vscode-java-test',
        'vscjava.vscode-gradle',
        'vmware.vscode-spring-boot',
        'humao.rest-client',
        'redhat.vscode-xml',
        'redhat.vscode-yaml'
    )

    foreach ($extension in $extensions) {
        & code --install-extension $extension
        if ($LASTEXITCODE -ne 0) {
            throw "Failed to install VS Code extension: $extension"
        }
    }

    & .\gradlew.bat build
    if ($LASTEXITCODE -ne 0) {
        throw 'Online Gradle build failed; offline preparation stopped.'
    }

    & .\gradlew.bat --offline build
    if ($LASTEXITCODE -ne 0) {
        throw 'Offline Gradle build failed; one or more dependencies are not cached.'
    }

    Write-Host 'Offline preparation succeeded. Keep this notebook online only until all required dependencies and extensions are installed.'
}
finally {
    Pop-Location
}
