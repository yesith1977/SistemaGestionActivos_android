# MOV Android | Sistema de Gestión de Activos

Aplicación móvil del proyecto **MOV**, orientada a la consulta y gestión de activos desde dispositivos Android. Se comunica con el backend de MOV mediante una API REST desarrollada en Laravel y utiliza PostgreSQL a través del servidor, sin acceso directo desde el móvil.

> **Estado:** Proyecto en desarrollo. Las funciones disponibles dependen de la versión de la aplicación y los permisos del usuario.

## Funcionalidades

- Inicio de sesión mediante la API de MOV.
- Consulta y búsqueda de activos.
- Visualización de detalles y estado de cada activo.
- Consulta del historial de movimientos.
- Registro de movimientos autorizados, cuando esté habilitado para el usuario.
- Validación de operaciones desde el backend.

## Tecnologías e integración

- **Plataforma:** Android.
- **Entorno de desarrollo:** Android Studio.
- **Comunicación:** API REST y respuestas JSON.
- **Backend:** Laravel.
- **Autenticación del backend:** Laravel Sanctum.
- **Base de datos del backend:** PostgreSQL.

La aplicación Android no se conecta directamente a PostgreSQL. El backend gestiona autenticación, permisos, reglas de negocio y persistencia.

## Arquitectura general

1. El usuario inicia una operación en MOV Android.
2. La aplicación envía una solicitud al backend Laravel.
3. La API valida la identidad, los permisos y los datos.
4. Laravel consulta o actualiza PostgreSQL.
5. Android presenta la respuesta al usuario.

## Requisitos

- Android Studio y Android SDK compatibles con el proyecto.
- JDK y Gradle compatibles con los archivos de compilación incluidos.
- Emulador Android o dispositivo físico.
- Acceso de red autorizado a la API de MOV.

> Consultar `build.gradle` o `build.gradle.kts` para conocer las versiones exactas del SDK, plugins y dependencias. No se especifican aquí porque deben verificarse en el código del proyecto.

## Instalación y ejecución

1. Obtener el código fuente de MOV Android.
2. Abrir **Android Studio** y seleccionar **Open**.
3. Seleccionar la carpeta raíz del proyecto Android.
4. Esperar a que termine la sincronización de Gradle.
5. Configurar la URL base de la API según el entorno de desarrollo.
6. Seleccionar un emulador o dispositivo físico.
7. Pulsar **Run** para compilar y ejecutar.

La ruta exacta de configuración de la API depende de cómo esté implementado el cliente Android.

## Estructura orientativa

```text
app/
  src/
    main/
      AndroidManifest.xml
      res/
gradle/
settings.gradle(.kts)
build.gradle(.kts)
README.md
```

Esta es una estructura habitual de proyectos Android; los directorios y archivos reales deben confirmarse en el repositorio.

## Seguridad

- Usar HTTPS para las comunicaciones con la API.
- No incluir contraseñas, tokens reales ni claves privadas en Git.
- Proteger el almacenamiento de tokens de autenticación.
- Validar permisos y operaciones en Laravel, no solo en la aplicación móvil.
- No configurar credenciales de PostgreSQL dentro del cliente Android.

## Pruebas recomendadas

- Inicio y cierre de sesión.
- Consulta y búsqueda de activos.
- Detalle e historial de un activo.
- Validación y registro de movimientos autorizados.
- Tratamiento de errores de conexión y respuestas no autorizadas.
- Funcionamiento en emulador y dispositivo físico.

## Proyecto relacionado

**Backend MOV Laravel:** [Repositorio gestion_activos](https://github.com/yesith1977/gestion_activos)

## Autor

**Yesith Mondol**  
Proyecto MOV, Sistema de Gestión de Activos.

## Fuentes y documentación

- [Android Developers: compilar y ejecutar aplicaciones](https://developer.android.com/studio/run)
- [GitHub Docs: archivos README](https://docs.github.com/articles/about-readmes)
