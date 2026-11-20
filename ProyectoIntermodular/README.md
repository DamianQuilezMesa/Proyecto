# Proyecto Intermodular DAM 2º — Gestión Formaciones en Empresa

Aplicación de escritorio para la gestión integral de las **Formaciones en Centros de Trabajo (FCT)** del departamento de Informática y Comunicaciones del **CIFP La Laboral** (Gijón).

Permite administrar usuarios, estudiantes, tutores docentes, tutores de empresa, empresas colaboradoras, formaciones, calificaciones, valoraciones, registros de faltas e informes en PDF.

Desarrollada por **Damián Quílez Mesa** como Proyecto Intermodular del ciclo **DAM 2º** (curso 2025–2026).

---

## Tabla de contenidos

- [Tecnologías](#tecnologías)
- [Características](#características)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Requisitos](#requisitos)
- [Puesta en marcha](#puesta-en-marcha)
- [Credenciales de prueba](#credenciales-de-prueba)
- [Componente reutilizable: `CampoPassword`](#componente-reutilizable-campopassword)
- [Sistema de Ayuda F1](#sistema-de-ayuda-f1)
- [Generar Javadoc](#generar-javadoc)
- [Empaquetado y distribución](#empaquetado-y-distribución)
- [Autor](#autor)

---

## Tecnologías

| Capa            | Tecnología                       |
| --------------- | -------------------------------- |
| Lenguaje        | Java 21                          |
| Framework       | Spring Boot 3.4.0 (Data JPA)     |
| Interfaz        | JavaFX 21 (controls, fxml, web)  |
| Base de datos   | MySQL 8                          |
| Persistencia    | Hibernate ORM 6.6                |
| Build           | Maven                            |
| PDF             | OpenPDF 1.3                      |
| Componente UI   | `campo-password` 1.0.0 (propio)  |

---

## Características

- **Autenticación** por rol: `ADMIN`, `TUTOR`, `TUTOR_EMPRESA`, `ESTUDIANTE`.
- **Gestión** de usuarios, estudiantes, tutores, empresas y formaciones.
- **Calificaciones** y **valoraciones** por parte de tutores y estudiantes.
- **Registro de faltas** con motivos y fechas.
- **Generación de informes en PDF** (OpenPDF).
- **Sistema de Ayuda contextual** con pulsación de **F1** en cualquier pantalla.
- **Componente de contraseña reutilizable** con validación en tiempo real y mostrar/ocultar.
- **Icono de aplicación** integrado en la barra de título y barra de tareas.
- **Guía de estilos** corporativa centralizada en `Styles.css` (azul `#1565C0`).

---

## Estructura del proyecto

```
ProyectoIntermodular/
├── pom.xml
├── docs/                            # Javadoc generado
├── docu/                            # Documentación técnica DESIN
├── informes/                        # Plantillas de informes
├── src/
│   ├── main/
│   │   ├── java/com/damianquilezmesa/proyectointermodular/
│   │   │   ├── ProyectoIntermodularDamianApplication.java   ← punto de entrada
│   │   │   ├── config/         (Spring + JavaFX: SpringFXMLLoader, StageManager, …)
│   │   │   ├── controller/     (controladores JavaFX)
│   │   │   ├── exception/      (excepciones de negocio personalizadas)
│   │   │   ├── modelo/         (entidades JPA)
│   │   │   ├── repositorios/   (Spring Data JPA)
│   │   │   ├── services/       (lógica de negocio)
│   │   │   ├── util/           (AlertaUtil, SesionActual, HelpManager, …)
│   │   │   └── view/           (FxmlView: enum de vistas)
│   │   └── resources/
│   │       ├── application.properties   (config Spring + BD)
│   │       ├── Bundle.properties        (textos de UI)
│   │       ├── scriptbbdd.sql           (datos iniciales)
│   │       ├── fxml/                    (vistas JavaFX)
│   │       ├── help/                    (páginas HTML del sistema F1)
│   │       ├── images/                  (incluye app-icon.png)
│   │       └── styles/Styles.css        (guía de estilos)
│   └── test/                        (tests unitarios y de integración)
└── target/                          (artefactos generados por Maven)
```

---

## Requisitos

- **JDK 21** o superior
- **Maven 3.9+**
- **MySQL 8** en ejecución en `localhost:3306`

Comprueba que están instalados:

```powershell
java -version
mvn -version
mysql --version
```

---

## Puesta en marcha

### 1. Clonar el repositorio

```powershell
git clone <url-del-repo>
cd ProyectoIntermodular
```

### 2. Crear la base de datos

```sql
CREATE DATABASE bdProyectoDamian CHARACTER SET utf8mb4;
```

### 3. Configurar credenciales

Edita `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bdProyectoDamian?...
spring.datasource.username=root
spring.datasource.password=TU_PASSWORD
```

### 4. Instalar el componente `campo-password` en el repo local

Solo la primera vez (lo necesita el `pom.xml` como dependencia):

```powershell
cd ../CircoDamian-CampoPasswordLib
mvn clean install
cd ../ProyectoIntermodular
```

### 5. Primer arranque (crea las tablas)

```powershell
mvn javafx:run
```

Hibernate generará todas las tablas automáticamente. Cierra la aplicación.

### 6. Cargar datos iniciales

```powershell
mysql -u root -p bdProyectoDamian < src/main/resources/scriptbbdd.sql
```

### 7. Arrancar definitivamente

```powershell
mvn javafx:run
```

---

## Credenciales de prueba

| Usuario      | Contraseña | Rol           |
| ------------ | ---------- | ------------- |
| `admin`      | `admin123` | ADMIN         |
| `profe.luis` | `profe123` | TUTOR docente |
| `profe.ana`  | `profe123` | TUTOR docente |
| `tempresa.1` | `emp123`   | TUTOR_EMPRESA |
| `tempresa.2` | `emp123`   | TUTOR_EMPRESA |
| `alumno.1`   | `alum123`  | ESTUDIANTE    |

---

## Componente reutilizable: `CampoPassword`

Se usa en lugar del `PasswordField` estándar de JavaFX en todos los formularios donde se manipulan contraseñas:

- Pantalla de **Login**
- **Gestión de Usuarios** (alta y edición)
- **Gestión de Estudiantes**
- **Gestión de Tutores de Empresa**
- **Mi Perfil** (cambio de contraseña)

**Características:**

- `PasswordField` + `TextField` sincronizados con botón **mostrar/ocultar**.
- **Validación en tiempo real** con etiqueta de estado:
  - mínimo 3 caracteres
  - sin espacios
- API compatible con `PasswordField`: `getText()`, `setText()`, `clear()`, `setPromptText()`, `textProperty()`.

Empaquetado como JAR independiente (`com.damianquilezmesa:campo-password:1.0.0`) y declarado como dependencia Maven.

---

## Sistema de Ayuda F1

Pulsa **F1** en cualquier pantalla para abrir la ayuda contextual asociada a esa vista. Las páginas están en `src/main/resources/help/` como HTML estático.

El registro del atajo es **automático** desde el `StageManager`: no requiere código por controlador.

---

## Generar Javadoc

```powershell
mvn javadoc:javadoc
```

El resultado queda en `target/site/apidocs/index.html`.
Una copia publicable está en `docs/index.html`.

---

## Empaquetado y distribución

### Generar el JAR ejecutable

```powershell
mvn package -DskipTests
```

Genera un **fat JAR** de Spring Boot (~82 MB con todas las dependencias):

```
target/proyectoIntermodularDamianQuilezMesa-0.0.1-SNAPSHOT.jar
```

### Ejecutar el JAR

```powershell
java -jar target/proyectoIntermodularDamianQuilezMesa-0.0.1-SNAPSHOT.jar
```

### Crear un instalador `.exe` con `jpackage`

```powershell
jpackage `
  --name "GestionFormaciones" `
  --input target `
  --main-jar proyectoIntermodularDamianQuilezMesa-0.0.1-SNAPSHOT.jar `
  --type exe `
  --icon src/main/resources/images/app-icon.ico `
  --win-shortcut --win-menu
```

Salida: `GestionFormaciones-1.0.exe`.

---

## Autor

**Damián Quílez Mesa**
DAM 2º — CIFP La Laboral, Gijón
Curso 2025–2026

Proyecto Intermodular · Módulo DESIN
