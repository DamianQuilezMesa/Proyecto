Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = 'Stop'

# Paleta corporativa (Styles.css)
$AZUL       = [System.Drawing.ColorTranslator]::FromHtml('#1565C0')
$AZUL_OSC   = [System.Drawing.ColorTranslator]::FromHtml('#0D47A1')
$AZUL_CLARO = [System.Drawing.ColorTranslator]::FromHtml('#E3F2FD')
$AMARILLO   = [System.Drawing.ColorTranslator]::FromHtml('#FFE082')
$VERDE      = [System.Drawing.ColorTranslator]::FromHtml('#2E7D32')
$ROJO       = [System.Drawing.ColorTranslator]::FromHtml('#C62828')
$NARANJA    = [System.Drawing.ColorTranslator]::FromHtml('#FB8C00')
$GRIS_F     = [System.Drawing.ColorTranslator]::FromHtml('#FAFAFA')
$TXT        = [System.Drawing.ColorTranslator]::FromHtml('#212121')
$GRIS_TX    = [System.Drawing.ColorTranslator]::FromHtml('#555555')

$OUT = Split-Path -Parent $MyInvocation.MyCommand.Definition

function New-Canvas([int]$w, [int]$h) {
    $bmp = New-Object System.Drawing.Bitmap($w, $h)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear([System.Drawing.Color]::White)
    return @{ Bmp = $bmp; G = $g; W = $w; H = $h }
}

function Save-Canvas($c, $path) {
    $c.Bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $c.G.Dispose()
    $c.Bmp.Dispose()
    "OK $path"
}

function Get-RoundedPath([int]$x, [int]$y, [int]$w, [int]$h, [int]$r) {
    $p = New-Object System.Drawing.Drawing2D.GraphicsPath
    $p.AddArc($x, $y, $r*2, $r*2, 180, 90)
    $p.AddArc($x+$w-$r*2, $y, $r*2, $r*2, 270, 90)
    $p.AddArc($x+$w-$r*2, $y+$h-$r*2, $r*2, $r*2, 0, 90)
    $p.AddArc($x, $y+$h-$r*2, $r*2, $r*2, 90, 90)
    $p.CloseFigure()
    return $p
}

function Draw-Box($g, [int]$x, [int]$y, [int]$w, [int]$h, [string]$title, [string[]]$lines,
                   $borderColor, $titleColor, $fillColor = [System.Drawing.Color]::White,
                   [bool]$italicTitle = $false, [int]$titleSize = 14, [int]$lineSize = 11) {
    $p = Get-RoundedPath $x $y $w $h 10
    $fillBrush = New-Object System.Drawing.SolidBrush($fillColor)
    $g.FillPath($fillBrush, $p)
    $pen = New-Object System.Drawing.Pen($borderColor, 2)
    $g.DrawPath($pen, $p)

    # franja del titulo
    $bandH = 36
    $bandPath = Get-RoundedPath $x $y $w $bandH 10
    $clip = $g.Clip
    $g.SetClip($p)
    $titleBrush = New-Object System.Drawing.SolidBrush($titleColor)
    $g.FillRectangle($titleBrush, $x, $y, $w, $bandH)
    $g.Clip = $clip

    $style = if ($italicTitle) { [System.Drawing.FontStyle]::Bold -bor [System.Drawing.FontStyle]::Italic } else { [System.Drawing.FontStyle]::Bold }
    $fontTitle = New-Object System.Drawing.Font('Segoe UI', $titleSize, $style, [System.Drawing.GraphicsUnit]::Pixel)
    $sf = New-Object System.Drawing.StringFormat
    $sf.Alignment = [System.Drawing.StringAlignment]::Center
    $sf.LineAlignment = [System.Drawing.StringAlignment]::Center
    $rectTitle = New-Object System.Drawing.RectangleF([single]$x, [single]$y, [single]$w, [single]$bandH)
    $whiteBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
    $g.DrawString($title, $fontTitle, $whiteBrush, $rectTitle, $sf)

    $fontLine = New-Object System.Drawing.Font('Segoe UI', $lineSize, [System.Drawing.FontStyle]::Regular, [System.Drawing.GraphicsUnit]::Pixel)
    $txtBrush = New-Object System.Drawing.SolidBrush($script:TXT)
    $lineY = $y + $bandH + 8
    foreach ($ln in $lines) {
        $g.DrawString($ln, $fontLine, $txtBrush, [single]($x + 12), [single]$lineY)
        $lineY += $lineSize + 6
    }
    $fillBrush.Dispose(); $pen.Dispose(); $titleBrush.Dispose(); $whiteBrush.Dispose(); $txtBrush.Dispose()
    $fontTitle.Dispose(); $fontLine.Dispose()
}

function Draw-Arrow($g, [int]$x1, [int]$y1, [int]$x2, [int]$y2, $color = $script:GRIS_TX,
                    [float]$width = 1.6, [bool]$dashed = $false, [string]$endCap = 'arrow') {
    $pen = New-Object System.Drawing.Pen($color, $width)
    if ($dashed) { $pen.DashStyle = [System.Drawing.Drawing2D.DashStyle]::Dash }
    if ($endCap -eq 'arrow') {
        $pen.CustomEndCap = New-Object System.Drawing.Drawing2D.AdjustableArrowCap(5, 6, $true)
    } elseif ($endCap -eq 'triangle') {
        $pen.CustomEndCap = New-Object System.Drawing.Drawing2D.AdjustableArrowCap(7, 9, $false)
    }
    $g.DrawLine($pen, $x1, $y1, $x2, $y2)
    $pen.Dispose()
}

function Draw-Text($g, [string]$text, [int]$x, [int]$y, [int]$size = 12, $color = $null,
                   [bool]$bold = $false, [bool]$italic = $false, [string]$align = 'left') {
    if ($null -eq $color) { $color = $script:TXT }
    $style = [System.Drawing.FontStyle]::Regular
    if ($bold)   { $style = $style -bor [System.Drawing.FontStyle]::Bold }
    if ($italic) { $style = $style -bor [System.Drawing.FontStyle]::Italic }
    $font = New-Object System.Drawing.Font('Segoe UI', $size, $style, [System.Drawing.GraphicsUnit]::Pixel)
    $brush = New-Object System.Drawing.SolidBrush($color)
    $sf = New-Object System.Drawing.StringFormat
    $rectX = [single]$x
    switch ($align) {
        'center' { $sf.Alignment = [System.Drawing.StringAlignment]::Center; $rectX = [single]($x - 400) }
        'right'  { $sf.Alignment = [System.Drawing.StringAlignment]::Far;    $rectX = [single]($x - 800) }
        default  { $sf.Alignment = [System.Drawing.StringAlignment]::Near }
    }
    $rect = New-Object System.Drawing.RectangleF $rectX, ([single]$y), ([single]800), ([single]($size+10))
    $g.DrawString($text, $font, $brush, $rect, $sf)
    $font.Dispose(); $brush.Dispose()
}

function Draw-Title($g, [string]$title, [string]$subtitle, [int]$w) {
    Draw-Text $g $title ($w/2) 18 28 $script:AZUL_OSC $true $false 'center'
    if ($subtitle) { Draw-Text $g $subtitle ($w/2) 58 14 $script:GRIS_TX $false $true 'center' }
}

function Draw-Ellipse($g, [int]$cx, [int]$cy, [int]$rx, [int]$ry, $borderColor, $fillColor = [System.Drawing.Color]::White,
                       [string]$text = '', [int]$textSize = 11) {
    $rx2 = $rx * 2
    $ry2 = $ry * 2
    $left = $cx - $rx
    $top  = $cy - $ry
    $rect = New-Object System.Drawing.Rectangle $left, $top, $rx2, $ry2
    $brush = New-Object System.Drawing.SolidBrush($fillColor)
    $g.FillEllipse($brush, $rect)
    $pen = New-Object System.Drawing.Pen($borderColor, 1.8)
    $g.DrawEllipse($pen, $rect)
    if ($text) {
        $font = New-Object System.Drawing.Font('Segoe UI', $textSize, [System.Drawing.FontStyle]::Regular, [System.Drawing.GraphicsUnit]::Pixel)
        $sf = New-Object System.Drawing.StringFormat
        $sf.Alignment = [System.Drawing.StringAlignment]::Center
        $sf.LineAlignment = [System.Drawing.StringAlignment]::Center
        $txtBrush = New-Object System.Drawing.SolidBrush($script:TXT)
        $rectEll = New-Object System.Drawing.RectangleF ([single]$left), ([single]$top), ([single]$rx2), ([single]$ry2)
        $g.DrawString($text, $font, $txtBrush, $rectEll, $sf)
        $font.Dispose(); $txtBrush.Dispose()
    }
    $brush.Dispose(); $pen.Dispose()
}

function Draw-Actor($g, [int]$x, [int]$y, [string]$name, $color = $null) {
    if ($null -eq $color) { $color = $script:AZUL_OSC }
    $pen = New-Object System.Drawing.Pen($color, 2.2)
    # cabeza
    $g.DrawEllipse($pen, $x-14, $y-50, 28, 28)
    # cuerpo
    $g.DrawLine($pen, $x, $y-22, $x, $y+12)
    # brazos
    $g.DrawLine($pen, $x-22, $y-8, $x+22, $y-8)
    # piernas
    $g.DrawLine($pen, $x, $y+12, $x-16, $y+38)
    $g.DrawLine($pen, $x, $y+12, $x+16, $y+38)
    $pen.Dispose()
    Draw-Text $g $name $x ($y+45) 12 $color $true $false 'center'
}

# =====================================================
# 1) DIAGRAMA DE PAQUETES
# =====================================================
function Diagrama-Paquetes {
    $c = New-Canvas 1800 1300
    $g = $c.G
    Draw-Title $g 'Diagrama de Paquetes' 'com.damianquilezmesa.proyectointermodular' $c.W

    # marco general
    $framePen = New-Object System.Drawing.Pen([System.Drawing.ColorTranslator]::FromHtml('#CCCCCC'), 1.5)
    $g.FillRectangle((New-Object System.Drawing.SolidBrush($GRIS_F)), 30, 100, 1740, 1160)
    $g.DrawRectangle($framePen, 30, 100, 1740, 1160)

    # Capa de presentacion
    Draw-Text $g 'Capa de presentacion (JavaFX)' 50 120 14 $AZUL_OSC $true
    Draw-Box $g 50 150 380 280 'config' @(
        'AdminProperties','AppJavaConfig','DataInitializer',
        'SpringFXMLLoader','StageManager') $AZUL $AZUL
    Draw-Box $g 450 150 320 280 'view' @(
        'FxmlView (enum)','',
        'Enumera las vistas FXML','y sus titulos y claves',
        'de Bundle.properties') $AZUL $AZUL
    Draw-Box $g 790 150 960 280 'controller (15 clases)' @(
        'LoginController',
        'PanelAdminController, PanelTutorController',
        'PanelTutorEmpresaController, PanelEstudianteController',
        'GestionUsuariosController, GestionEstudiantesController',
        'GestionEmpresasController, GestionTutoresEmpresaController',
        'GestionFormacionesController, RegistroFaltasController',
        'CalificacionController, ValoracionController',
        'InformesController, MiPerfilController') $AZUL $AZUL

    # Capa de negocio
    Draw-Text $g 'Capa de negocio' 50 460 14 $AZUL_OSC $true
    Draw-Box $g 50 490 540 320 'services' @(
        'UsuarioService','EstudianteService','TutorDocenteService',
        'TutorEmpresaService','EmpresaService','FormacionEmpresaService',
        'FaltaAsistenciaService','ValoracionEmpresaService','PdfService') $VERDE $VERDE
    Draw-Box $g 610 490 560 320 'exception' @(
        'AutenticacionException','DuplicadoException',
        'EntidadNoEncontradaException','ValidacionException',
        '','(excepciones de negocio personalizadas)') $ROJO $ROJO
    Draw-Box $g 1190 490 560 320 'util' @(
        'AlertaUtil','HelpManager','SesionActual',
        '','(helpers compartidos y','sesion global de usuario)') $NARANJA $NARANJA

    # Capa de persistencia
    Draw-Text $g 'Capa de persistencia' 50 840 14 $AZUL_OSC $true
    Draw-Box $g 50 870 820 320 'repositorios (Spring Data JPA)' @(
        'UsuarioRepository, EstudianteRepository',
        'TutorDocenteRepository, TutorEmpresaRepository',
        'EmpresaRepository, FormacionEmpresaRepository',
        'FaltaAsistenciaRepository, ValoracionEmpresaRepository',
        'CicloRepository, GrupoRepository, CursoAcademicoRepository') $AZUL_OSC $AZUL_OSC
    Draw-Box $g 890 870 860 320 'modelo (entidades JPA)' @(
        'Usuario (@Inheritance JOINED)',
        '   - Estudiante, TutorDocente, TutorEmpresa',
        'Empresa, FormacionEmpresa, ValoracionEmpresa',
        'FaltaAsistencia, Ciclo, Grupo, CursoAcademico') $AZUL_OSC $AZUL_OSC

    # flechas de dependencia
    Draw-Arrow $g 1270 430 1270 490   # controllers -> services
    Draw-Arrow $g 1100 430 900 490    # controllers -> exception
    Draw-Arrow $g 900 430 1400 490    # controllers -> util
    Draw-Arrow $g 320 810 460 870     # services -> repos
    Draw-Arrow $g 870 1030 890 1030   # repos -> modelo

    Draw-Text $g 'Flujo de dependencias:  controller -> services -> repositorios -> modelo' ($c.W/2) 1230 12 $GRIS_TX $false $true 'center'

    Save-Canvas $c (Join-Path $OUT 'diagrama_paquetes.png')
}

# =====================================================
# 2) DIAGRAMA DE CLASES
# =====================================================
function Diagrama-Clases {
    $c = New-Canvas 2000 1500
    $g = $c.G
    Draw-Title $g 'Diagrama de Clases' 'Modelo de dominio (entidades JPA)' $c.W

    # USUARIO (centro arriba)
    Draw-Box $g 760 110 480 290 'Usuario' @(
        '- id: Long',
        '- nombreUsuario: String (UK)',
        '- password: String',
        '- nombre, apellidos: String',
        '- email: String (UK), telefono: String',
        '- rol: Rol (ADMIN/TUTOR/TUTOR_EMPRESA/ESTUDIANTE)',
        '- activo: boolean',
        '- fechaCreacion: LocalDateTime',
        '+ getNombreCompleto(): String',
        '+ getRol(): Rol') $AZUL_OSC $AZUL_OSC ([System.Drawing.Color]::White) $true

    # ESTUDIANTE
    Draw-Box $g 50 460 430 270 'Estudiante' @(
        '- dni: String (UK)',
        '- fechaNacimiento: LocalDate',
        '- grupo: Grupo',
        '- cursoAcademico: CursoAcademico',
        '',
        '+ getDni(): String') $AZUL $AZUL

    # TUTOR DOCENTE
    Draw-Box $g 780 460 440 270 'TutorDocente' @(
        '- especialidad: String',
        '- grupo: Grupo',
        '- cursoAcademico: CursoAcademico',
        '',
        '+ getEspecialidad(): String') $AZUL $AZUL

    # TUTOR EMPRESA
    Draw-Box $g 1520 460 430 270 'TutorEmpresa' @(
        '- cargo: String',
        '- empresa: Empresa',
        '',
        '+ getEmpresa(): Empresa') $AZUL $AZUL

    # EMPRESA
    Draw-Box $g 1520 810 430 290 'Empresa' @(
        '- id: Long',
        '- nombre, sector: String',
        '- cif: String (UK)',
        '- direccion: String',
        '- telefono, email: String',
        '- activa: boolean') $VERDE $VERDE

    # FORMACION EMPRESA (centro)
    Draw-Box $g 780 810 440 380 'FormacionEmpresa' @(
        '- id: Long',
        '- estudiante: Estudiante',
        '- empresa: Empresa',
        '- tutorEmpresa: TutorEmpresa',
        '- tutorDocente: TutorDocente',
        '- fechaInicio, fechaFin: LocalDate',
        '- periodo: Periodo (ORD/EXTRA)',
        '- calificacion: BigDecimal',
        '- observaciones: String',
        '- activa: boolean') $NARANJA $NARANJA

    # FALTA ASISTENCIA
    Draw-Box $g 50 810 430 290 'FaltaAsistencia' @(
        '- id: Long',
        '- formacion: FormacionEmpresa',
        '- fecha: LocalDate',
        '- tipoFalta: TipoFalta',
        '- justificada: boolean',
        '- rutaJustificante: String') $ROJO $ROJO

    # VALORACION EMPRESA (debajo a la derecha)
    Draw-Box $g 1300 1240 650 220 'ValoracionEmpresa' @(
        '- id: Long       - formacion: FormacionEmpresa (1:1)',
        '- fechaValoracion: LocalDate',
        '- notaOrganizacion, notaAprendizaje: int',
        '- notaTrato, notaSatisfaccion: int',
        '- comentario: String') $NARANJA $NARANJA

    # CICLO + GRUPO + CURSO_ACADEMICO (parte academica abajo izq)
    Draw-Box $g 50 1190 240 220 'Ciclo' @(
        '- id: Long',
        '- codigo: String (UK)',
        '- nombre: String',
        '- modalidad: String') $AZUL $AZUL
    Draw-Box $g 320 1190 240 220 'Grupo' @(
        '- id: Long',
        '- codigo: String (UK)',
        '- numCurso: int',
        '- ciclo: Ciclo') $AZUL $AZUL
    Draw-Box $g 590 1190 280 220 'CursoAcademico' @(
        '- id: Long',
        '- anioInicio: int',
        '- anioFin: int',
        '- activo: boolean') $AZUL $AZUL

    # herencia hacia Usuario (triangulo blanco)
    Draw-Arrow $g 265 460 1000 400 $GRIS_TX 2.0 $false 'triangle'   # Estudiante -> Usuario
    Draw-Arrow $g 1000 460 1000 400 $GRIS_TX 2.0 $false 'triangle'  # TutorDocente -> Usuario
    Draw-Arrow $g 1735 460 1000 400 $GRIS_TX 2.0 $false 'triangle'  # TutorEmpresa -> Usuario

    # asociaciones
    Draw-Arrow $g 1735 730 1735 810                 # TutorEmpresa -> Empresa
    Draw-Text $g '*..1' 1745 760 11 $ROJO $true
    Draw-Arrow $g 1220 950 1520 950                 # FormacionEmpresa -> Empresa
    Draw-Text $g '*..1' 1350 925 11 $ROJO $true
    Draw-Arrow $g 1000 730 1000 810                 # FormacionEmpresa -> TutorDocente
    Draw-Text $g '*..1' 1010 760 11 $ROJO $true
    Draw-Arrow $g 1520 700 1220 870                 # TutorEmpresa -> FormacionEmpresa
    Draw-Text $g '*..1' 1350 770 11 $ROJO $true
    Draw-Arrow $g 265 730 900 810                   # Estudiante -> FormacionEmpresa (formacion tiene estudiante)
    Draw-Text $g '*..1' 520 760 11 $ROJO $true
    Draw-Arrow $g 480 950 780 950                   # FaltaAsistencia -> FormacionEmpresa
    Draw-Text $g '*..1' 600 925 11 $ROJO $true
    Draw-Arrow $g 1450 1240 1100 1190               # ValoracionEmpresa -> FormacionEmpresa
    Draw-Text $g '1..1' 1280 1200 11 $ROJO $true

    # Grupo - Ciclo / Estudiante - Grupo
    Draw-Arrow $g 320 1300 290 1300                 # Grupo -> Ciclo
    Draw-Text $g 'N..1' 295 1310 11 $ROJO $true
    Draw-Arrow $g 440 1190 265 730 $GRIS_TX 1.4 $true # Grupo -> Estudiante (dashed)
    Draw-Text $g 'N..1' 330 900 11 $ROJO $true
    Draw-Arrow $g 730 1190 265 730 $GRIS_TX 1.4 $true # CursoAcademico -> Estudiante
    Draw-Text $g 'N..1' 480 950 11 $ROJO $true

    Save-Canvas $c (Join-Path $OUT 'diagrama_clases.png')
}

# =====================================================
# 3) DIAGRAMA ENTIDAD-RELACION
# =====================================================
function Diagrama-ER {
    $c = New-Canvas 2000 1500
    $g = $c.G
    Draw-Title $g 'Diagrama Entidad-Relacion' 'Esquema relacional de la base de datos (MySQL)' $c.W

    $fondoER = [System.Drawing.ColorTranslator]::FromHtml('#FFF7EB')

    # USUARIO
    Draw-Box $g 760 110 480 230 'USUARIO' @(
        'id (PK)',
        'nombre_usuario (UK), password',
        'nombre, apellidos, email (UK)',
        'telefono, rol (ENUM)',
        'activo, fecha_creacion') $NARANJA $NARANJA $fondoER

    # triangulo ISA
    $isaPath = New-Object System.Drawing.Drawing2D.GraphicsPath
    $isaPath.AddPolygon(@(
        (New-Object System.Drawing.Point(960, 400)),
        (New-Object System.Drawing.Point(1040, 400)),
        (New-Object System.Drawing.Point(1000, 460))
    ))
    $g.FillPath((New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)), $isaPath)
    $g.DrawPath((New-Object System.Drawing.Pen($GRIS_TX, 2)), $isaPath)
    Draw-Text $g 'ISA' 1000 416 11 $TXT $true $false 'center'
    Draw-Arrow $g 1000 340 1000 400 $GRIS_TX 1.6 $false 'none'
    Draw-Arrow $g 980 460 270 540 $GRIS_TX 1.6 $false 'none'
    Draw-Arrow $g 1000 460 1000 540 $GRIS_TX 1.6 $false 'none'
    Draw-Arrow $g 1020 460 1735 540 $GRIS_TX 1.6 $false 'none'

    # subclases JPA
    Draw-Box $g 50 540 430 230 'ESTUDIANTE' @(
        'id (PK, FK -> USUARIO)',
        'dni (UK)',
        'fecha_nacimiento',
        'grupo_id (FK)',
        'curso_academico_id (FK)') $NARANJA $NARANJA $fondoER
    Draw-Box $g 780 540 440 230 'TUTOR_DOCENTE' @(
        'id (PK, FK -> USUARIO)',
        'especialidad',
        'grupo_id (FK)',
        'curso_academico_id (FK)') $NARANJA $NARANJA $fondoER
    Draw-Box $g 1520 540 430 230 'TUTOR_EMPRESA' @(
        'id (PK, FK -> USUARIO)',
        'cargo',
        'empresa_id (FK)') $NARANJA $NARANJA $fondoER

    # EMPRESA
    Draw-Box $g 1520 860 430 250 'EMPRESA' @(
        'id (PK)',
        'cif (UK), nombre',
        'sector, direccion',
        'telefono, email',
        'activa') $NARANJA $NARANJA $fondoER

    # FORMACION_EMPRESA
    Draw-Box $g 780 860 440 320 'FORMACION_EMPRESA' @(
        'id (PK)',
        'estudiante_id (FK)',
        'empresa_id (FK)',
        'tutor_empresa_id (FK)',
        'tutor_docente_id (FK)',
        'fecha_inicio, fecha_fin',
        'periodo (ORD/EXTRA)',
        'calificacion, observaciones, activa') $NARANJA $NARANJA $fondoER

    # FALTA_ASISTENCIA
    Draw-Box $g 50 860 430 250 'FALTA_ASISTENCIA' @(
        'id (PK)',
        'formacion_id (FK)',
        'fecha, tipo_falta',
        'justificada, ruta_justificante',
        'observaciones') $NARANJA $NARANJA $fondoER

    # VALORACION_EMPRESA
    Draw-Box $g 50 1180 730 220 'VALORACION_EMPRESA' @(
        'id (PK)     formacion_id (FK, UK)  [1:1 con FORMACION_EMPRESA]',
        'fecha_valoracion',
        'nota_organizacion, nota_aprendizaje, nota_trato, nota_satisfaccion',
        'comentario') $NARANJA $NARANJA $fondoER

    # CICLO y GRUPO y CURSO_ACADEMICO
    Draw-Box $g 1280 1180 200 220 'CICLO' @(
        'id (PK)',
        'codigo (UK)',
        'nombre',
        'modalidad') $NARANJA $NARANJA $fondoER
    Draw-Box $g 1500 1180 200 220 'GRUPO' @(
        'id (PK)',
        'codigo (UK)',
        'num_curso',
        'ciclo_id (FK)') $NARANJA $NARANJA $fondoER
    Draw-Box $g 1720 1180 230 220 'CURSO_ACADEMICO' @(
        'id (PK)',
        'anio_inicio',
        'anio_fin',
        'activo') $NARANJA $NARANJA $fondoER

    # rombo "trabaja_en"
    $rombo = New-Object System.Drawing.Drawing2D.GraphicsPath
    $rombo.AddPolygon(@(
        (New-Object System.Drawing.Point(1735, 790)),
        (New-Object System.Drawing.Point(1800, 825)),
        (New-Object System.Drawing.Point(1735, 860)),
        (New-Object System.Drawing.Point(1670, 825))
    ))
    $g.FillPath((New-Object System.Drawing.SolidBrush([System.Drawing.ColorTranslator]::FromHtml('#E8F5E9'))), $rombo)
    $g.DrawPath((New-Object System.Drawing.Pen($VERDE, 1.6)), $rombo)
    Draw-Text $g 'trabaja_en' 1735 818 10 $VERDE $true $false 'center'
    Draw-Text $g 'N' 1745 770 12 $ROJO $true
    Draw-Text $g '1' 1745 855 12 $ROJO $true

    # Relaciones N:1
    Draw-Arrow $g 480 660 780 950 $VERDE 1.6 $false 'none'             # Estudiante -> Formacion
    Draw-Text $g '1' 500 700 12 $ROJO $true
    Draw-Text $g 'N' 760 920 12 $ROJO $true
    Draw-Arrow $g 1220 1000 1520 950 $VERDE 1.6 $false 'none'          # Formacion -> Empresa
    Draw-Text $g 'N' 1230 1010 12 $ROJO $true
    Draw-Text $g '1' 1495 960 12 $ROJO $true
    Draw-Arrow $g 1000 770 1000 860 $VERDE 1.6 $false 'none'           # TutorDocente -> Formacion
    Draw-Text $g '1' 1010 780 12 $ROJO $true
    Draw-Text $g 'N' 1010 840 12 $ROJO $true
    Draw-Arrow $g 480 980 780 1000 $VERDE 1.6 $false 'none'            # Falta -> Formacion
    Draw-Text $g 'N' 510 990 12 $ROJO $true
    Draw-Text $g '1' 760 1010 12 $ROJO $true
    Draw-Arrow $g 780 1250 780 1180 $VERDE 1.6 $false 'none'           # Valoracion -> Formacion
    Draw-Text $g '1' 790 1200 12 $ROJO $true
    Draw-Text $g '1' 790 1255 12 $ROJO $true
    Draw-Arrow $g 1500 1290 1480 1290 $VERDE 1.6 $false 'none'         # Grupo -> Ciclo
    Draw-Text $g 'N' 1480 1260 12 $ROJO $true
    Draw-Text $g '1' 1455 1260 12 $ROJO $true
    # Nota informativa (sin líneas que crucen el diagrama)
    Draw-Text $g 'Nota: ESTUDIANTE -> GRUPO (N:1) y ESTUDIANTE -> CURSO_ACADEMICO (N:1)' 1000 1430 11 $VERDE $false $true 'center'

    Save-Canvas $c (Join-Path $OUT 'diagrama_er.png')
}

# =====================================================
# 4) DIAGRAMA DE CASOS DE USO
# =====================================================
function Diagrama-CasosUso {
    $c = New-Canvas 1900 1480
    $g = $c.G
    Draw-Title $g 'Diagrama de Casos de Uso' 'Sistema de Gestion de Formaciones en Empresa' $c.W

    # marco del sistema
    $marcoBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(80, 187, 222, 251))
    $marcoPath = Get-RoundedPath 640 110 620 1340 20
    $g.FillPath($marcoBrush, $marcoPath)
    $g.DrawPath((New-Object System.Drawing.Pen($AZUL, 2)), $marcoPath)
    Draw-Text $g 'Sistema de Gestion de Formaciones en Empresa' 950 122 14 $AZUL_OSC $true $true 'center'

    $GRIS_ACT = [System.Drawing.ColorTranslator]::FromHtml('#777777')
    $actores = @{
        'INV' = @{ N='Invitado';       X=230;  Y=230;  C=$GRIS_ACT; R=$false }
        'ADM' = @{ N='Administrador';  X=230;  Y=640;  C=$AZUL_OSC; R=$false }
        'TD'  = @{ N='Tutor Docente';  X=230;  Y=1080; C=$VERDE;    R=$false }
        'TE'  = @{ N='Tutor Empresa';  X=1670; Y=640;  C=$NARANJA;  R=$true  }
        'EST' = @{ N='Estudiante';     X=1670; Y=1080; C=$ROJO;     R=$true  }
    }
    $todos = @('ADM','TD','TE','EST')
    $casos = @(
        @{ T='CU01 Iniciar sesion';                   A=@('INV') },
        @{ T='CU02 Cerrar sesion';                    A=$todos },
        @{ T='CU03 Gestionar usuarios';               A=@('ADM') },
        @{ T='CU04 Gestionar estudiantes';            A=@('ADM','TD') },
        @{ T='CU05 Gestionar empresas';               A=@('ADM','TD') },
        @{ T='CU06 Gestionar tutores de empresa';     A=@('ADM','TD') },
        @{ T='CU07 Gestionar formaciones en empresa'; A=@('ADM','TD','TE') },
        @{ T='CU08 Registrar faltas de asistencia';   A=@('TE','EST') },
        @{ T='CU09 Calificar formacion';              A=@('TE') },
        @{ T='CU10 Valorar empresa';                  A=@('EST') },
        @{ T='CU11 Consultar mi formacion';           A=@('EST') },
        @{ T='CU12 Generar informes PDF';             A=@('ADM','TD','TE') },
        @{ T='CU13 Gestionar documentacion';          A=$todos },
        @{ T='CU14 Editar mi perfil';                 A=@('TD','TE','EST') },
        @{ T='CU15 Consultar ayuda contextual (F1)';  A=$todos }
    )
    $cx = 950; $rx = 250; $ry = 32; $y0 = 200; $step = 82

    # primero las lineas (quedan por debajo de las elipses)
    for ($i = 0; $i -lt $casos.Count; $i++) {
        $cy = $y0 + $i * $step
        foreach ($k in $casos[$i].A) {
            $ac = $actores[$k]
            $sx = if ($ac.R) { $ac.X - 30 } else { $ac.X + 30 }
            $ex = if ($ac.R) { $cx + $rx } else { $cx - $rx }
            $pen = New-Object System.Drawing.Pen($ac.C, 1.5)
            $g.DrawLine($pen, [int]$sx, [int]($ac.Y - 10), [int]$ex, [int]$cy)
            $pen.Dispose()
        }
    }
    for ($i = 0; $i -lt $casos.Count; $i++) {
        Draw-Ellipse -g $g -cx $cx -cy ($y0 + $i * $step) -rx $rx -ry $ry -borderColor $AZUL -fillColor ([System.Drawing.Color]::White) -text $casos[$i].T -textSize 13
    }
    foreach ($k in $actores.Keys) { $ac = $actores[$k]; Draw-Actor $g $ac.X $ac.Y $ac.N $ac.C }

    Draw-Text $g 'Cada color de linea corresponde a un actor. CU13 corresponde a los requisitos RF-03, RF-13 y RF-14.' ($c.W/2) 1455 12 $GRIS_TX $false $true 'center'
    Save-Canvas $c (Join-Path $OUT 'diagrama_casos_uso.png')
}

# =====================================================
# 5) DIAGRAMA DE REQUISITOS
# =====================================================
function Diagrama-Requisitos {
    $c = New-Canvas 1900 1500
    $g = $c.G
    Draw-Title $g 'Diagrama de Requisitos' 'Requisitos funcionales (RF) y no funcionales (RNF)' $c.W

    # Fila 1: Azul (negocio basico)
    Draw-Box $g 50 120 600 280 'Autenticacion y Seguridad' @(
        'RF-01  Autenticacion con usuario y contrasena',
        'RF-02  Sesion mantenida segun el rol',
        'RF-03  Cierre de sesion / cambio de usuario',
        'RNF-01 Contrasenas validadas (>= 3, sin espacios)') $AZUL $AZUL
    Draw-Box $g 670 120 600 280 'Gestion de Usuarios' @(
        'RF-04  Alta / baja / modificacion de usuarios',
        'RF-05  Asignacion de rol',
        '            (ADMIN, TUTOR, TUTOR_EMPRESA, ESTUDIANTE)',
        'RF-06  Edicion del propio perfil',
        'RF-07  Restablecimiento de contrasena') $AZUL $AZUL
    Draw-Box $g 1290 120 560 280 'Empresas y Tutores' @(
        'RF-08  Alta y edicion de empresas',
        'RF-09  Activacion / desactivacion de empresas',
        'RF-10  Alta de tutores de empresa',
        'RF-11  Asignacion tutor - empresa') $AZUL $AZUL

    # Fila 2: Verde (modulo de negocio FCT)
    Draw-Box $g 50 420 600 280 'Formaciones en Empresa (FCT)' @(
        'RF-12  Alta de formaciones',
        'RF-13  Asignacion estudiante / tutores',
        'RF-14  Calificacion final numerica',
        'RF-15  Cierre y archivo de formacion') $VERDE $VERDE
    Draw-Box $g 670 420 600 280 'Faltas y Seguimiento' @(
        'RF-16  Registro de faltas de asistencia',
        'RF-17  Justificacion con fichero adjunto',
        'RF-18  Listado por estudiante o periodo',
        'RF-19  Estado JUSTIFICADA / PENDIENTE') $VERDE $VERDE
    Draw-Box $g 1290 420 560 280 'Documentacion' @(
        'RF-20  Generacion de informes en PDF',
        'RF-21  Exportable e imprimible',
        'RF-22  Plantillas por tipo de informe',
        'RF-23  Firma con datos de la sesion actual') $VERDE $VERDE

    # Fila 3: Naranja (extras)
    Draw-Box $g 50 720 900 280 'Funcionalidades Extra' @(
        'RF-24  Sistema de ayuda contextual con F1 (HelpManager + HTML)',
        'RF-25  Valoracion de la empresa por parte del estudiante',
        'RF-26  Componente reutilizable CampoPassword empaquetado como JAR',
        'RF-27  Icono de aplicacion en barra de titulo y barra de tareas') $NARANJA $NARANJA
    Draw-Box $g 970 720 880 280 'Arquitectura y Calidad' @(
        'RNF-02  Arquitectura MVC en capas (controller / services / repos)',
        'RNF-03  Integracion Spring Boot 3.4 + JavaFX 21',
        'RNF-04  Persistencia con JPA / Hibernate sobre MySQL',
        'RNF-05  Guia de estilos centralizada en Styles.css',
        'RNF-06  JavaDoc completa publicada en docs/') $AZUL_OSC $AZUL_OSC

    # Fila 4: Rojo (calidad de datos)
    Draw-Box $g 50 1020 1800 280 'Calidad de Datos' @(
        'RNF-07  Unicidad de nombre de usuario, email, CIF de empresa, codigo de ciclo y codigo de grupo (constraints en BD)',
        'RNF-08  Integridad referencial con claves foraneas en formacion_empresa, falta_asistencia y valoracion_empresa',
        'RNF-09  Validacion en formulario antes del guardado (mensajes claros con ValidacionException y DuplicadoException)',
        'RNF-10  Codificacion UTF-8 en BD y en recursos (Bundle.properties, FXML, Styles.css) para soporte completo del castellano') $ROJO $ROJO

    # Leyenda
    $legY = 1370
    function Leg($x, $color, $text) {
        $g.FillRectangle((New-Object System.Drawing.SolidBrush($color)), [int]$x, [int]$legY, 22, 22)
        Draw-Text $g $text ([int]($x+34)) ([int]$legY) 13 $TXT $true
    }
    Leg 50 $AZUL 'Negocio basico (RF)'
    Leg 380 $VERDE 'Modulo de negocio (RF)'
    Leg 720 $NARANJA 'Extra y mejoras (RF)'
    Leg 1050 $AZUL_OSC 'Arquitectura (RNF)'
    Leg 1380 $ROJO 'Calidad de datos (RNF)'

    Save-Canvas $c (Join-Path $OUT 'diagrama_requisitos.png')
}

# =====================================================
# 6) MAPA DE NAVEGABILIDAD (segun StageManager.switchScene en los controladores)
# =====================================================
function Diagrama-Navegabilidad {
    $c = New-Canvas 1900 1320
    $g = $c.G
    Draw-Title $g 'Mapa de Navegabilidad' 'Pantallas JavaFX (FXML) y transiciones segun el rol autenticado' $c.W

    # Pantallas destino (columna derecha)
    $pant = [ordered]@{
        'USU' = 'Gestion de Usuarios';      'EST' = 'Gestion de Estudiantes'
        'EMP' = 'Gestion de Empresas';      'TUT' = 'Gestion de Tutores de Empresa'
        'FOR' = 'Gestion de Formaciones';   'INF' = 'Informes (PDF)'
        'PER' = 'Mi Perfil';                'FAL' = 'Registro de Faltas'
        'CAL' = 'Calificacion';             'VAL' = 'Valoracion de Empresa'
    }
    $sx = 1240; $sw = 420; $sh = 60; $y0 = 120; $step = 108
    $sy = @{}
    $i = 0
    foreach ($k in $pant.Keys) {
        $y = $y0 + $i * $step
        Draw-Box $g $sx $y $sw $sh $pant[$k] @() $AZUL $AZUL_OSC $AZUL_CLARO $false 14 11
        $sy[$k] = $y + $sh / 2 + 8
        $i++
    }

    # Paneles por rol (columna central)
    $roles = @(
        @{ N='Panel Administrador';   R='ADMIN';         C=$AZUL_OSC; Y=150;  D=@('USU','EST','EMP','TUT','FOR','INF') },
        @{ N='Panel Tutor Docente';   R='TUTOR';         C=$VERDE;    Y=420;  D=@('EST','EMP','TUT','FOR','INF','PER') },
        @{ N='Panel Tutor Empresa';   R='TUTOR_EMPRESA'; C=$NARANJA;  Y=690;  D=@('FAL','CAL','FOR','INF','PER') },
        @{ N='Panel Estudiante';      R='ESTUDIANTE';    C=$ROJO;     Y=960;  D=@('FAL','VAL','PER') }
    )
    $px = 640; $pw = 340; $ph = 120

    # Login (izquierda)
    $lx = 60; $ly = 590; $lw = 300; $lh = 140
    Draw-Box $g $lx $ly $lw $lh 'Login' @('Usuario + contrasena','Error -> mensaje en pantalla','Exito -> panel segun rol') $AZUL_OSC $AZUL_OSC
    Draw-Text $g 'Inicio de la aplicacion' ($lx + $lw/2) ($ly - 34) 13 $GRIS_TX $false $true 'center'

    $off = -18
    foreach ($r in $roles) {
        Draw-Box $g $px $r.Y $pw $ph $r.N @("rol $($r.R)") $r.C $r.C
        $pcy = $r.Y + $ph / 2
        # login -> panel
        Draw-Arrow $g ($lx + $lw) ($ly + $lh/2) $px $pcy $r.C 2.0
        # panel -> pantallas
        foreach ($d in $r.D) {
            Draw-Arrow $g ($px + $pw) ($pcy + $off/3) $sx ($sy[$d] + $off/2) $r.C 1.4
        }
        $off += 12
    }

    # Notas
    $nb = New-Object System.Drawing.SolidBrush($GRIS_F)
    $np = New-Object System.Drawing.Pen([System.Drawing.ColorTranslator]::FromHtml('#CCCCCC'), 1.2)
    $g.FillRectangle($nb, 60, 1180, 1780, 110); $g.DrawRectangle($np, 60, 1180, 1780, 110)
    Draw-Text $g 'Desde cualquier pantalla de gestion el boton Volver regresa al panel del rol autenticado (SesionActual).' 80 1192 14 $TXT
    Draw-Text $g 'Cerrar sesion en cualquier pantalla limpia la sesion y vuelve al Login.   F1 abre la ayuda contextual de la pantalla actual.' 80 1222 14 $TXT
    Draw-Text $g 'Colores de las flechas: azul = Administrador, verde = Tutor docente, naranja = Tutor de empresa, rojo = Estudiante.' 80 1252 14 $GRIS_TX $false $true

    Save-Canvas $c (Join-Path $OUT 'diagrama_navegabilidad.png')
}

Diagrama-Paquetes
Diagrama-Clases
Diagrama-ER
Diagrama-CasosUso
Diagrama-Requisitos
Diagrama-Navegabilidad
"Todos los diagramas regenerados en $OUT"
