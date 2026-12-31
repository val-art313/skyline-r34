# Pergamino Constructor

Mod de Minecraft 26.4.1 para Fabric, NeoForge y Forge. Un pergamino que muestra construcciones en morado y ayuda a armarlas.

- `common`: el codigo del mod, igual para los tres.
- `fabric`, `neoforge`, `forge`: lo propio de cada modloader.
- `herramientas`: arma el modelo, los iconos, los textos y las construcciones de ejemplo (`python3 herramientas/recursos.py`, `textos.py`, `construcciones.py`).
- `modelo`: el pergamino original.

Compilar: `./gradlew -p fabric build` (o `neoforge`, o `forge`). El .jar queda en `build/libs`.
