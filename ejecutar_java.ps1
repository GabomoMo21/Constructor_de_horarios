param(
    [string]$Resultados = "datos/salida/resultados.json",
    [string]$Catalogo = "datos/salida/catalogo_procesado.csv"
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

try {
    foreach ($programa in @("javac", "jar", "java")) {
        if (-not (Get-Command $programa -ErrorAction SilentlyContinue)) {
            throw "No se encontro $programa. Se necesita el JDK de Java."
        }
    }

    if (-not (Test-Path $Resultados)) {
        throw "No existe $Resultados. Ejecute primero .\ejecutar.ps1"
    }
    if (-not (Test-Path $Catalogo)) {
        throw "No existe $Catalogo. Ejecute primero .\ejecutar.ps1"
    }

    $carpeta = Join-Path $PSScriptRoot "etapa4_java"
    $lib = Join-Path $carpeta "lib"
    $gson = Join-Path $lib "gson-2.10.1.jar"
    $build = Join-Path $carpeta "build"
    $archivoJar = Join-Path $carpeta "CEmestre.jar"

    if (-not (Test-Path $gson)) {
        New-Item -ItemType Directory -Path $lib -Force | Out-Null
        Write-Host "Descargando Gson (solo la primera vez)..."
        $url = "https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
        try {
            Invoke-WebRequest -Uri $url -OutFile $gson -UseBasicParsing
        } catch {
            Remove-Item $gson -ErrorAction SilentlyContinue
            throw "No se pudo descargar Gson. Guarde gson-2.10.1.jar en etapa4_java/lib con conexion a Internet."
        }
    }

    & jar tf $gson | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "El archivo de Gson no es un JAR valido: $gson" }

    if (Test-Path $build) {
        Remove-Item $build -Recurse -Force
    }
    New-Item -ItemType Directory -Path $build -Force | Out-Null

    $archivos = @(
        Get-ChildItem $carpeta -Filter "*.java" -Recurse -File |
            Where-Object { $_.FullName -notmatch '[\\/](pruebas|tests)[\\/]' -and $_.Name -ne 'PruebaInterfaz.java' } |
            ForEach-Object { $_.FullName }
    )
    if ($archivos.Count -eq 0) { throw "No se encontraron archivos Java." }

    Write-Host "Compilando Java..."
    & javac -encoding UTF-8 -cp $gson -d $build @archivos
    if ($LASTEXITCODE -ne 0) { throw "Fallo la compilacion de Java." }

    # Incluye Gson dentro del JAR para que funcione sin bibliotecas externas.
    Push-Location $build
    try {
        & jar xf $gson
        if ($LASTEXITCODE -ne 0) { throw "No se pudo agregar Gson al JAR." }
    } finally {
        Pop-Location
    }

    $meta = Join-Path $build "META-INF"
    if (Test-Path $meta) {
        Get-ChildItem $meta -File | Where-Object {
            $_.Name -eq 'MANIFEST.MF' -or $_.Extension -in @('.SF', '.RSA', '.DSA')
        } | Remove-Item -Force
    }

    Write-Host "Creando CEmestre.jar..."
    & jar cfe $archivoJar aplicacion.Main -C $build .
    if ($LASTEXITCODE -ne 0) { throw "No se pudo crear el JAR." }

    Write-Host "Abriendo la aplicacion..."
    & java -jar $archivoJar $Resultados $Catalogo
    if ($LASTEXITCODE -ne 0) { throw "La aplicacion termino con un error." }
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
