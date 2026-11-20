# Proyecto Intermodular DAM 2º — Damián Quílez Mesa

Aplicación Spring Boot + JavaFX para la gestión de Formaciones en Empresa
del departamento de Informática y Comunicaciones del CIFP La Laboral.

## Tecnologías

- Java 21
- Spring Boot 3.4.0 (Data JPA)
- JavaFX 21 (controls, fxml, web)
- MySQL 8
- Maven

## Estructura del proyecto

```
src/main/java/com/damianquilezmesa/proyectointermodular/
├── ProyectoIntermodularDamianApplication.java   ← punto de entrada
├── config/         (Spring + JavaFX: AppJavaConfig, SpringFXMLLoader, StageManager)
├── controller/     (controladores JavaFX)
├── exception/      (excepciones de negocio personalizadas)
├── modelo/         (entidades JPA: Usuario, Estudiante, Empresa, etc.)
├── repositorios/   (Spring Data JPA)
├── services/       (lógica de negocio)
├── util/           (AlertaUtil, SesionActual, HelpManager)
└── view/           (FxmlView: enum de vistas)

src/main/resources/
├── Bundle.properties      (textos de UI)
├── application.properties (config Spring + BD)
├── scriptbbdd.sql         (datos iniciales para pruebas)
├── fxml/                  (vistas JavaFX)
├── help/                  (páginas HTML del sistema de ayuda F1)
├── images/                (recursos gráficos)
└── styles/Styles.css      (guía de estilos del aplicativo)
```

## Puesta en marcha

### 1. Crear la base de datos

```sql
CREATE DATABASE bdProyectoDamian CHARACTER SET utf8mb4;
```

### 2. Ajustar credenciales en `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bdProyectoDamian?...
spring.datasource.username=root
spring.datasource.password=tu_password
```

### 3. Arrancar la aplicación una primera vez

```
mvn javafx:run
```

Hibernate creará automáticamente todas las tablas. Cierra la aplicación.

### 4. Cargar datos iniciales

Ejecuta en MySQL el script `src/main/resources/scriptbbdd.sql`.

### 5. Volver a arrancar

```
mvn javafx:run
```

## Credenciales de prueba

| Usuario      | Contraseña | Rol           |
| ------------ | ---------- | ------------- |
| admin        | admin123   | ADMIN         |
| profe.luis   | profe123   | TUTOR docente |
| profe.ana    | profe123   | TUTOR docente |
| tempresa.1   | emp123     | TUTOR_EMPRESA |
| tempresa.2   | emp123     | TUTOR_EMPRESA |
| alumno.1     | alum123    | ESTUDIANTE    |

## Sistema de Ayuda (F1)

Pulsa **F1** en cualquier pantalla para ver la ayuda contextual de esa
vista. Las páginas están en `src/main/resources/help/` (HTML simple).
El registro de F1 es **automático** desde el `StageManager`: no hay que
añadirlo controlador por controlador.

## Generar JavaDoc

```
mvn javadoc:javadoc
```

El resultado queda en `target/site/apidocs/index.html`. Para subir al
GitHub del proyecto, copia esa carpeta a `docu/javadoc/`.

## Hito 1 DESIN (23/04/2026)

Esta versión cumple con los apartados exigidos por el calendario:

- Guía de estilos (Word + `Styles.css`)
- Documentación técnica (Word con objetivos, alcance y diagramas)
- JavaDoc completa (clases, servicios, util, exception, view, config)
- Sistema de Ayuda F1 funcional (HelpManager + páginas HTML)
- Diseño del Plan de Pruebas (en el documento Word)

Documento principal: `docu/DocumentacionDesin_Hito1.docx`
