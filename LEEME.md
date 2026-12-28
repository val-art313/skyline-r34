# Skyline GT-R R34, Acura NSX y tractor Lamborghini para Minecraft 26.4.1 (Fabric y NeoForge)

ESTADO: compila en Fabric y NeoForge 26.4.1. Cada subida abre el juego de verdad con los dos cargadores, maneja los autos y saca fotos.

Los .jar ya hechos estan en la rama `descargas`.

## Sacar los .jar

### Opcion A: GitHub (no instalas nada)
1. Crea una cuenta en github.com y un repositorio nuevo (puede ser privado).
2. "uploading an existing file" y arrastra TODO el contenido de esta carpeta, incluida `.github` (si no la ves, activa los archivos ocultos).
3. Pestana **Actions** > "compilar" > espera a que termine > abajo, en **Artifacts**:
   - `skyline-r34-fabric` y `skyline-r34-neoforge`: los mods.
   - `capturas-del-juego`: fotos sacadas dentro de Minecraft con el auto andando.
   - si algo falla, `error-fabric` o `error-neoforge`: mandame ese archivo.

### Opcion B: en tu PC
Instala Java 25 (JDK) y abri `compilar.bat`. Los .jar quedan en la carpeta `listo`.

## Usarlo
Fabric necesita ademas Fabric API. Pestana creativa "Herramientas y utilidades" > Llave del Skyline R34, y se usa sobre el piso.
Receta (casillas de la mesa, 1 a 9): 3 lingotes de hierro en 4, 5 y 8; cristal opaco (tinted glass) en 6; lana negra en 7 y 9. Aparece en el libro de recetas al conseguir hierro.
Receta del Acura NSX: la misma, con una lana negra mas en la casilla 1.

Receta del tractor Lamborghini R6.125: la del Skyline, con una pala de hierro en la casilla 1 y una azada de hierro en la 3.

Novedades de la 1.5.2: se arreglo el parpadeo al moverse. La sombra se apoya bloque por bloque (antes una punta se hundia en el piso al inclinarse), el vehiculo no deja de dibujarse al entrar en terreno recien cargado, las texturas tienen niveles de detalle, la luz cambia de a poco y el movimiento de los autos de otros jugadores es continuo.

Novedades de la 1.5.0: tractor con un apero de 10 bloques. Con la tecla B se abre y baja: la fila de palas hace lo mismo que el clic derecho con la pala (pasto a camino de tierra) y la de azadas lo mismo que la azada (camino a tierra de cultivo). Corta pasto alto y flores, no toca cultivos ya sembrados ni piedra. Marcha atras no labra. Como con la azada, la tierra se seca si no hay agua a 4 bloques.

Novedades de la 1.4.0: Acura NSX con kit Aimgain GT (dos asientos, volante a la izquierda, motor central, traccion en las cuatro). El servidor ya no rechaza la posicion del auto en cada tick. Sombra y luces sin bordes duros. La llave busca un lugar libre y no se gasta si no entra. NeoForge ya no muestra una advertencia al abrir.

Novedades de la 1.2.0: sube y baja escalones de un bloque sin frenarse (dos bloques o una valla lo paran), control de estabilidad y de traccion (con el freno de mano se apagan y derrapa), lluvia oida desde la cabina, y suciedad de arena y nieve que se junta al andar y se lava con lluvia o agua.

| Tecla | Que hace |
|---|---|
| Clic derecho | subir (Skyline: 4 asientos, volante a la derecha; NSX: 2 asientos, volante a la izquierda) |
| B | tractor: bajar o levantar las palas y azadas |
| W / S | acelerar / frenar y marcha atras |
| A / D | doblar |
| Espacio | freno de mano |
| R | luces: baja, alta, apagadas |
| Z / X | guinos |
| H | bocina |
| Shift | bajar |

Para levantarlo hay que pegarle (en creativo, un golpe).

## Como esta hecho
- `common/`: todo el mod. `r34/core` no depende de Minecraft (fisica, dibujo, faros sobre bloques) y es lo que se probo.
- `fabric/`, `neoforge/`: solo registro, teclas y red.
- El auto se dibuja con los tipos de render del juego, sin shaders propios: por eso no depende de OpenGL o Vulkan.
- `extras.zip`: herramientas del modelo y pruebas (un Minecraft simulado con las firmas de la API para chequear tipos y manejar la entidad).

## Falta
Forge (su repositorio publico esta en la 26.4, no en la 26.4.1), estela y salpicadura propias.

## Antes de publicar en CurseForge
Hace falta permiso del autor del modelo 3D para redistribuirlo; el auto lleva ademas marcas reales (Nissan y los calcos).
