# Agujero Negro

Mod para Minecraft 26.4.1 (Fabric, NeoForge y Forge), de val_313.

Un día la luna tapa al sol y, en vez de un eclipse, se abre un agujero negro. Dura unos 6 minutos y después te despertás en la cama: todo queda como estaba. A los pocos segundos cae un cofre del cielo con un mapa que lleva a una lluvia de meteoritos.

- El primero llega entre el día 3 y el 7. Después pasan 67 días y de 1 a 5 más.
- Cada meteorito tiene mineral (singularita) y un núcleo que da 2 plantillas.
- En la mesa de herrería: plantilla + pieza de netherita + singularita.

Para probarlo, con los trucos prendidos: `/agujero empezar`, `/agujero abrir`, `/agujero despertar`, `/agujero cofre`, `/agujero cuando`.

El código común está en `common`.

- La tecla X prende y apaga las habilidades de la armadura.
- Durante el evento aparecen Devorados, Aulladores, Cuchillas y Tejedoras.

Las texturas y los sonidos se generan con `herramientas/recursos.py`, después `herramientas/objetos.py` (objetos, bloques e íconos) y `herramientas/sonidos.py`.

Las formas de Aullador, Cuchillas y Tejedora salen de modelos que aportó val_313 (`air-screamer`, `blade-monster`, `spider-monster`); sus derechos son de sus autores. Se convierten con `herramientas/criaturas.py`.
