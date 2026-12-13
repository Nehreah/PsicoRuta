# Publicar PsicoRuta UV en Google Play

La [APK de descarga directa](docs/PsicoRuta.apk) está firmada con la clave de release del proyecto. Para distribuir una versión en Google Play, se genera y firma el paquete de publicación con la clave de carga configurada para `com.renea.psicologiauv`.

## Preparar la versión

1. Consulta en Play Console el mayor `versionCode` ya publicado y asigna uno superior en [`app/build.gradle.kts`](app/build.gradle.kts). Actualiza `versionName` si corresponde.
2. Usa [`keystore.properties.example`](keystore.properties.example) como plantilla para el `keystore.properties` de la raíz del proyecto. Indica la ruta de tu almacén de claves, el alias y las contraseñas. Guarda el almacén y el archivo de propiedades fuera del historial de Git.
3. Con Java 25 y la plataforma SDK 37 instaladas, genera el Android App Bundle:

   ```bash
   ./gradlew :app:bundleRelease
   ```

   El paquete queda en `app/build/outputs/bundle/release/app-release.aab`. Antes de subirlo, verifica que esté firmado con la clave de carga registrada. Un bundle generado sin la configuración de firma no está listo para publicar.

## Validar la actualización flexible

1. Instala una versión anterior desde una pista de prueba de Google Play y publícale una versión con un `versionCode` mayor en esa misma pista. Usa una cuenta con acceso a la pista.
2. Abre la app instalada desde Play y acepta el flujo de actualización flexible. El usuario puede continuar usando la app durante la descarga.
3. Cuando aparezca **Actualización lista para instalar**, pulsa **Reiniciar**. Comprueba que la versión instalada cambió y que se conservaron el perfil, las tareas y las preferencias.

`ActualizacionesPlay` consulta el estado al reanudar la app y detecta si hay una descarga lista. El APK local no sirve para validar una actualización firmada por Play. La [política de privacidad](docs/index.html) está en la página de descarga.
