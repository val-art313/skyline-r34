# Parlante Portatil para Minecraft 26.4.1 (Fabric, NeoForge y Forge)

Un parlante que reproduce lo que haya en un link: YouTube, Kick, Twitch, SoundCloud, archivos, radios, imagenes y casi cualquier pagina.
Los .jar ya hechos y las capturas estan en la rama `parlante-descargas`.

## Usarlo
Fabric necesita ademas Fabric API. Receta: hierro en las esquinas, redstone arriba, bloque musical en el centro, lana azul a los costados y lapislazuli abajo.

| Que | Como |
|---|---|
| Apoyarlo | clic derecho en un bloque |
| Interfaz | clic derecho al aire con el parlante, o clic derecho al parlante apoyado |
| Pantalla | te sigue, te mira o queda fija: se elige en la interfaz |
| Agarrarlo | agachado y clic derecho, o un golpe |

La primera vez la interfaz pide permiso para bajar yt-dlp, FFmpeg y Deno (unos 100 MB) de sus paginas oficiales de GitHub a la carpeta `parlante_portatil`. Se comprueba la suma SHA-256 de cada uno.

## Como esta hecho
- `common/`: todo el mod. `parlante/core` no depende de Minecraft: busca el link, decodifica y lleva el tiempo.
- `fabric/`, `neoforge/`, `forge/`: solo registro y red.
- `pruebas/`: el reproductor sin el juego, con links de verdad, en Windows y Linux.
