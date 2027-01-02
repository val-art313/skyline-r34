# Cuerpo Vivo 2 (Minecraft 26.4.1)

Movimiento nuevo para Fabric (con Fabric API), NeoForge y Forge, hecho desde cero.

- **Caminar, correr, de costado, agachado, saltar, escalera y agua:** el torso gira contra las piernas, el cuerpo rebota y se vuelca en las curvas, el brazo de atras se abre y el de adelante cruza el pecho. Formulas propias, con el estilo de Fresh Animations Player Extension como inspiracion (no se uso ningun archivo suyo).
- **Usa Fresh Animations: Player Extension (de FreshLX):** si el .zip esta en la carpeta `resourcepacks`, prendido o no, el mod lee sus formulas y mueve el cuerpo con ellas (quieto, caminar, correr, de costado, agachado, saltar, caer, escalera, agua, volar, sentado, pegar y picar). No hacen falta EMF ni ETF. El mod no incluye ni reparte nada del paquete: hay que bajarlo de su pagina oficial, https://modrinth.com/resourcepack/fa-player-extension. Sin el paquete usa los movimientos propios. Se apaga con `usar_paquete_de_animaciones=false`.
- **Quieto:** la animacion de los modelos del autor, pasada con `herramientas/clips.py`.
- **Animaciones fluidas:** parado, caminar, correr, agacharse, saltar, caer, pegar, romper y poner bloques, lanzar, comer, escudo, escaleras, agua, volar y sentarse. Brazos y piernas siempre rectos. Se pega y se pica con una sola mano.
- **Agachado:** el torso baja, se inclina y se achica, con una pierna adelante.
- **Cuerpo en primera persona:** mirando para abajo se ven el torso, las piernas y los brazos pegados al cuerpo, con la armadura y lo que lleven en las manos; ahi no queda ninguna mano suelta en la pantalla. **Y** lo prende y lo apaga.
- **Cubrirse:** mantener **V**. Frena la mitad del golpe y del empuje si viene de adelante. Se camina mas lento y no se puede pegar.
- **Trepar bordes:** saltar contra una pared con **W + Espacio**. Espacio sube, A y D mueven de costado, Shift suelta. Se queda colgado hasta que se vuelve a tocar Espacio, y arriba se queda parado en el bloque; con W apretada sale caminando enseguida.
- Las teclas se cambian en Opciones > Controles. En `config/cuerpo_vivo.properties` se puede apagar cada parte.
- En un servidor sin el mod se ven las animaciones y el cuerpo y se puede trepar, pero cubrirse no frena el dano.
