# Taladradora (Minecraft 26.4.1)

Mod para Fabric, NeoForge y Forge. Una maquina que se maneja y abre tuneles del tamano que elijas.

- **R** prende y apaga la broca, **N** elige el modo (14x14, 5x5, 4x4, 3x3, 2x2, 1x1, 1x2, 2x1, 1x3, 3x1, 1x5, 5x1, 3x5, 5x3; ancho x alto).
- Con la broca prendida: **W** avanza, **S** retrocede, **A/D** gira 90 grados, **Espacio** apunta para arriba, **Control** para abajo.
- Modo **Poner** (en el menu de la N): con un bloque en la mano, **R** empieza y la maquina va cambiando el piso por ese bloque en una franja de 10 de ancho. Con la mano vacia pone cesped. Los bloques valiosos (etiqueta `taladradora:valiosos`) se gastan de a uno.
- Modo **10x10**: rompe el tunel y a la vez hace el piso con el bloque de la mano.
- Modo **1x20**: pone una linea de 1 de ancho y la rellena 20 bloques para abajo (cesped arriba y tierra abajo, o el bloque de la mano).
- Los bloques marcados en naranja son los que se van a romper; en rojo, los irrompibles.

`common` tiene el codigo compartido. Compilar: `./gradlew -p fabric build` (o `neoforge`, `forge`). Al subir a esta rama se compila, se prueba dentro del juego y los .jar quedan en `taladradora-descargas`.
