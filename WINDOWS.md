# Ejecutar el proyecto en Docker desde Windows

JavaFX necesita una pantalla gráfica (un servidor X11) para dibujar sus
ventanas. Docker Desktop en Windows no trae uno, así que hay que instalar
uno pequeño en el propio Windows y decirle al contenedor cómo llegar a
él. Son 4 pasos.

## Paso 1 — Instalar Docker Desktop

Si aún no lo tienes: https://www.docker.com/products/docker-desktop/
Instálalo con el backend **WSL2** (es la opción por defecto hoy en día).
Reinicia si el instalador lo pide.

## Paso 2 — Instalar un servidor X11: VcXsrv

Descarga VcXsrv (gratuito, open source):
https://sourceforge.net/projects/vcxsrv/

Instálalo y luego abre **XLaunch** (se instala junto con VcXsrv) y
configura el asistente así:

1. **Display settings** → "Multiple windows" → Display number: `0`.
2. **Client startup** → "Start no client".
3. **Extra settings** → marca **"Disable access control"** (muy
   importante: sin esto, el contenedor no podrá conectarse a la
   pantalla). Deja "Native opengl" sin marcar si tienes problemas de
   renderizado.
4. Finalizar. Debería quedar un icono de VcXsrv corriendo en la bandeja
   del sistema (junto al reloj). Debe quedar abierto mientras uses el
   simulador.

Si Windows Firewall pregunta si permite el acceso a VcXsrv en redes
privadas, acepta.

## Paso 3 — Descomprimir el proyecto y ubicar una terminal ahí

Descomprime `os-simulator.zip` y abre una terminal (PowerShell o CMD)
dentro de la carpeta `os-simulator`.

## Paso 4 — Construir y ejecutar con el compose de Windows

El proyecto incluye `docker-compose.windows.yml`, que usa
`host.docker.internal` para que el contenedor encuentre a VcXsrv
corriendo en Windows (en Linux se usa un mecanismo distinto, por eso hay
dos archivos separados). Ejecuta:

```powershell
docker compose -f docker-compose.windows.yml up --build
```

La primera vez tardará varios minutos (descarga Maven, JDK y JavaFX). Al
terminar debería aparecer la ventana "Administración de Memoria" en tu
escritorio de Windows, dibujada por VcXsrv.

Para detener todo:

```powershell
docker compose -f docker-compose.windows.yml down
```

## Si la ventana no aparece

- Verifica que VcXsrv siga corriendo (icono en la bandeja del sistema).
- Verifica que marcaste "Disable access control" en XLaunch. Si no,
  cierra VcXsrv y vuelve a abrir XLaunch marcando esa opción.
- Revisa los logs del contenedor: si el error menciona
  `Could not initialize class ... X11` o `Connection refused`, casi
  siempre es que VcXsrv no está escuchando o el firewall lo está
  bloqueando — revisa que Windows Firewall permita VcXsrv en redes
  privadas.
- Si usas una VPN corporativa, a veces reescribe la resolución de
  `host.docker.internal`. Como alternativa, obtén la IP de tu adaptador
  vEthernet (WSL) con `ipconfig` en PowerShell (búscala como
  "vEthernet (WSL)") y reemplaza `host.docker.internal` por esa IP en
  `docker-compose.windows.yml`.

## Alternativa sin Docker (más simple si solo quieres probar rápido)

Si tienes Java 21 y Maven instalados en Windows, puedes saltarte Docker
y VcXsrv por completo:

```powershell
mvn clean javafx:run
```

Esto abre la ventana directamente en Windows, sin necesidad de un
servidor X11 (JavaFX ya sabe dibujar de forma nativa en Windows fuera de
un contenedor).
