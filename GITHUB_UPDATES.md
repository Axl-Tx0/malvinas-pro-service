# Actualizaciones automáticas desde GitHub

Este proyecto ya está configurado para publicarse en **GitHub** y permitir que **Malvinas Pro Service** detecte y abra las nuevas versiones directamente desde **GitHub Releases**.

## 1. Subir el proyecto a GitHub
1. Creá un repositorio **público** en GitHub (por ejemplo: `tu-usuario/malvinas-pro-service`).
2. Desde el menú de AI Studio, usá **Push to GitHub** (o descargá el ZIP y hacé `git push`) hacia ese repositorio.

## 2. Publicar una nueva actualización (APK automático al hacer Push)
Cada vez que tocás **Push to GitHub** (o hacés `git push` a `main`/`master`):
- **Automático con Push:** GitHub Actions detecta el push, incrementa automáticamente la versión (ej. `v1.0.1`, `v1.0.2`, etc.), compila el `.apk` firmado con `debug.keystore.base64` y lo publica como **Latest Release** en GitHub (~2–3 minutos).
- **Manual con etiqueta personalizada (opcional):** desde **Actions → Build & Publish Android Release → Run workflow**, o creando un tag `git tag v1.1.0 && git push origin v1.1.0`.

GitHub Actions adjunta automáticamente el archivo `MalvinasProService-<version>.apk` al Release para que la app lo detecte y abra su descarga directa.

> **Firma de producción (opcional):** Si querés firmar con tu propia keystore de producción, cargá en **Settings → Secrets and variables → Actions** los secretos `KEYSTORE_BASE64`, `STORE_PASSWORD` y `KEY_PASSWORD`. Si no los cargás, el flujo usa `debug.keystore.base64` para mantener compatibilidad con instalaciones previas y Google Sign-In.

## 3. Conectar tu repositorio en la app
1. Abrí **Malvinas Pro Service** con tu cuenta Admin (`axeldelvalle737@gmail.com`).
2. Entrá a **Ajustes → Actualizaciones desde GitHub**.
3. Pegá tu repositorio (`tu-usuario/malvinas-pro-service` o la URL de GitHub) y tocá **Guardar repositorio**.
4. A partir de ese momento, tanto vos como todos los usuarios habilitados verán automáticamente cuando haya una nueva versión disponible en GitHub y podrán abrir la descarga desde la app.

## 4. Actualizaciones sin desinstalar la versión anterior
Para que Android instale cada actualización encima de la anterior conservando todos los datos y la sesión:
- Se mantiene siempre el mismo `applicationId` (`com.aistudio.malvinaspro.kmpqrz`).
- GitHub Actions usa siempre **`debug.keystore.base64`** (la misma firma de AI Studio registrada en `app/google-services.json`, SHA-1 `A0:28:46:68:CC:FB:EE:B5:A6:6E:B9:6B:60:68:DB:65:25:23:48:2C`) y verifica automáticamente la firma del APK antes de publicarlo.
- Cada publicación incrementa automáticamente el `versionCode` por encima del último tag y del último Release en GitHub (y la compilación local pasó a `v1.0.1` / `versionCode 2`).

> **Importante:** Si en algún teléfono quedó instalada una versión muy vieja firmada con *otra* clave distinta (por ejemplo, antes de usar `debug.keystore.base64` o con un `KEYSTORE_BASE64` distinto), Android exigirá desinstalar **una sola vez**. A partir de ahí, todas las actualizaciones se instalarán encima sin volver a desinstalar.

