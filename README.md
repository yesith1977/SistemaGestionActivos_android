# MOV Android

**Sistema de Gestión y Trazabilidad de Activos | Aplicación móvil Android**

MOV Android es el cliente móvil del sistema MOV, desarrollado para consultar y gestionar información de activos y sus movimientos desde un dispositivo Android. Forma parte de una solución multiplataforma que incluye una aplicación web y otra de escritorio.

## Descargar e instalar

**Versión disponible:** `v1.0.0` (compilación de prueba `debug`).

**[📥 Descargar app-debug.apk](https://github.com/yesith1977/SistemaGestionActivos_android/releases/download/v1.0.0/app-debug.apk)**

**[Ver la publicación y sus archivos adjuntos](https://github.com/yesith1977/SistemaGestionActivos_android/releases/tag/v1.0.0)**

El APK publicado tiene un tamaño aproximado de **7,33 MB** y fue probado por el autor en un dispositivo Android. La disponibilidad del enlace directo debe comprobarse tras guardar este README.

### Instalación en un dispositivo Android

1. Descarga `app-debug.apk` desde el enlace anterior.
2. Abre el archivo descargado en el dispositivo Android.
3. Si Android lo solicita, autoriza la instalación desde esa fuente únicamente si confías en el archivo.
4. Completa la instalación y abre MOV Android.
5. Inicia sesión con una cuenta autorizada y con conexión al servidor MOV.

> **Importante:** Este APK es una compilación de depuración para demostración académica. No equivale a una versión de producción firmada para distribución comercial.

## Funcionalidades

- Autenticación de usuarios y control de acceso.
- Consulta del listado de activos.
- Búsqueda de activos por identificador o código RPM.
- Visualización de detalles, estado y ubicación de los activos.
- Registro de movimientos de activos.
- Consulta del historial de movimientos.
- Comunicación con los servicios centrales mediante API REST.

## Arquitectura e integración

MOV Android actúa como cliente de la arquitectura **cliente-servidor** de MOV:

1. La interfaz Android recibe la interacción del usuario.
2. El cliente utiliza **Retrofit** para comunicarse mediante solicitudes HTTP con la **API REST**.
3. El backend **Laravel** procesa las operaciones y aplica las reglas de negocio y los controles de acceso.
4. **PostgreSQL** almacena los datos compartidos por las aplicaciones web, escritorio y móvil.
5. La API devuelve las respuestas para que la aplicación actualice las vistas.

Esta organización mantiene la lógica principal de negocio en el servidor y evita mantener bases de datos de activos independientes en cada cliente.

## Tecnologías utilizadas

- **Lenguaje:** Java.
- **Entorno de desarrollo:** Android Studio.
- **Comunicación:** Retrofit y API REST sobre HTTP(S).
- **Backend compartido:** Laravel.
- **Base de datos central:** PostgreSQL.

## Código fuente

El código de la aplicación se encuentra en este repositorio:

[**SistemaGestionActivos_android en GitHub**](https://github.com/yesith1977/SistemaGestionActivos_android)

Para abrirlo en Android Studio:

1. Descarga o clona el repositorio.
2. Abre la carpeta raíz del proyecto en Android Studio.
3. Espera a que finalice la sincronización de Gradle.
4. Comprueba la configuración de conexión a la API según el entorno donde se ejecutará.
5. Compila y ejecuta el módulo de aplicación en un dispositivo o emulador compatible.

No se incluyen en este documento credenciales, claves ni direcciones privadas de servidores.

## Requisitos de funcionamiento

- Dispositivo Android compatible con la configuración del proyecto.
- Acceso de red al backend MOV.
- Servidor Laravel y base de datos PostgreSQL disponibles.
- Credenciales válidas de un usuario autorizado.

> La versión mínima exacta de Android y la URL pública de la API deben verificarse en la configuración del proyecto antes de especificarlas en esta guía.

## Pruebas funcionales

El autor confirmó resultados satisfactorios en las pruebas de autenticación válida e inválida, consulta de activos, búsqueda por RPM, registro de movimientos, consulta del historial y control de permisos en la aplicación Android. Estos resultados corresponden a pruebas funcionales y no sustituyen evaluaciones de rendimiento, compatibilidad o seguridad.

## Uso académico

Este repositorio forma parte del proyecto académico **MOV: Sistema de Gestión y Trazabilidad de Activos mediante Aplicaciones Web, Escritorio y Móvil**, presentado para la asignatura Arquitectura de Software de la Corporación Unificada Nacional de Educación Superior (CUN).

**Autor:** Yesith Mondol Valdez.

## Observaciones

- La aplicación depende de la disponibilidad de los servicios del backend MOV.
- El APK de depuración se ofrece para evaluación y demostración académica.
- Para una distribución de producción se recomienda generar, firmar y validar una compilación `release`.
- No publiques archivos `.env`, tokens, contraseñas ni claves privadas en el repositorio.
