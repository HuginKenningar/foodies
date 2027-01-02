# Publicar una versión

## La clave de firma (solo la primera vez)

Android solo deja actualizar una aplicación si la versión nueva lleva la misma firma. **Si pierdes la clave o su contraseña, nadie podrá actualizar Foodies** sin desinstalarla antes.

La clave y la contraseña no se escriben nunca en el repositorio, en un chat ni en una incidencia.

### 1. Crea la clave

En tu ordenador, con Java instalado (JDK 21, el mismo que para compilar). Abre una terminal y ejecuta, en una sola línea:

```
keytool -genkeypair -storetype PKCS12 -keystore foodies.jks -alias foodies -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Foodies"
```

Pide una contraseña dos veces. Usa una larga, de un gestor de contraseñas. El archivo `foodies.jks` queda en la carpeta donde estés.

El texto `CN=Foodies` es público, porque va dentro de cada APK: no pongas ahí tu nombre ni tu correo.

### 2. Guarda dos copias

Guarda `foodies.jks` y su contraseña en dos sitios seguros, por ejemplo el gestor de contraseñas y un disco externo. GitHub no te dejará recuperar la clave.

### 3. Cópiala como texto

Esta orden deja la clave en el portapapeles. Usa la de tu sistema:

| Sistema | Orden |
|---|---|
| Windows (PowerShell) | `[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\foodies.jks")) \| Set-Clipboard` |
| macOS | `base64 -i foodies.jks \| pbcopy` |
| Linux | `base64 -w0 foodies.jks`, y copia el resultado |

### 4. Crea los cuatro secretos

Abre [los secretos del repositorio](https://github.com/HuginKenningar/foodies/settings/secrets/actions) («Settings», «Secrets and variables», «Actions») y pulsa «New repository secret» una vez por cada fila:

| Nombre | Valor |
|---|---|
| `FOODIES_KEYSTORE_BASE64` | El texto del paso 3 |
| `FOODIES_KEYSTORE_PASSWORD` | La contraseña |
| `FOODIES_KEY_ALIAS` | `foodies` |
| `FOODIES_KEY_PASSWORD` | La misma contraseña |

Después copia cualquier otra cosa, para que la clave no se quede en el portapapeles.

## Cada versión

1. En una pull request, sube `versionCode` y cambia `versionName` en `app/build.gradle.kts`, y escribe `novedades/vX.Y.Z.md`. La primera, `v0.1.0`, ya está preparada.
2. Fusiónala con todo en verde.
3. Crea la etiqueta desde `main`:

```
git switch main
git pull
git tag v0.1.0
git push origin v0.1.0
```

GitHub repite las comprobaciones, firma el APK y lo publica en [Releases](https://github.com/HuginKenningar/foodies/releases) con su suma SHA-256. No crees la versión a mano desde la web: la crea el proceso.

## Si tenías un APK de prueba

Los de prueba llevan otra firma y Android no deja instalar la versión publicada encima. Antes de cambiar:

1. En «Perfil», pulsa «Guardar una copia» y comprueba que el archivo está fuera de la aplicación.
2. Desinstala la de prueba. Esto borra sus datos.
3. Instala la publicada y pulsa «Restaurar una copia» en «Perfil».
4. Vuelve a unir los móviles de la familia si no siguen conectados.
