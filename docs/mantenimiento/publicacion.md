# Publicación y actualizaciones en Google Play

La APK de descarga directa (`docs/descargas/PsicoRuta.apk`) está firmada con la clave de distribución directa del proyecto. Para distribuir en Google Play se genera el Android App Bundle (`.aab`) con `keystore.properties` (ignorado por Git; ver `keystore.properties.example`).

## 1. Preparar la versión
1. Incrementar `versionCode` y actualizar `versionName` en `app/build.gradle.kts`.
2. Ejecutar verificación completa:
   ```bash
   ./gradlew :core:academico:test :core:diseno:testDebugUnitTest :app:lintDebug :app:bundleRelease
   ```
3. Verificar el paquete en `app/build/outputs/bundle/release/app-release.aab`.

## 2. Política de privacidad y Play Console
- URL de la política: `https://nehreah.github.io/PsicoRuta/privacidad.html`.
- Publicar primero `docs/privacidad.html` en GitHub Pages y comprobar que responde con `200 OK` en móvil sin autenticación ni JavaScript.
- Actualizar la URL en **Play Console → Contenido de la aplicación → Política de privacidad** antes de activar cambios en la portada.
