# Cuerpo Vivo 2 (Minecraft 26.4.1)

Movimiento nuevo para Fabric (con Fabric API), NeoForge y Forge, hecho desde cero.

- **Quieto, caminar y correr con los modelos del autor:** con la mano vacia, quieto y caminar salen de "minecraft idle and walking animation"; correr, y todo lo de llevar algo en la mano, de "steve from minecraft". Al correr los brazos van uno y uno. Se pasan con `herramientas/clips.py`.
- **Animaciones fluidas:** parado, caminar, correr, agacharse, saltar, caer, pegar, romper y poner bloques, lanzar, comer, escudo, escaleras, agua, volar y sentarse. Brazos y piernas siempre rectos. Se pega y se pica con una sola mano.
- **Agachado:** el torso baja, se inclina y se achica, con una pierna adelante.
- **Cuerpo en primera persona:** mirando para abajo se ven el torso, las piernas y los brazos pegados al cuerpo, con la armadura y lo que lleven en las manos; ahi no queda ninguna mano suelta en la pantalla. **Y** lo prende y lo apaga.
- **Cubrirse:** mantener **V**. Frena la mitad del golpe y del empuje si viene de adelante. Se camina mas lento y no se puede pegar.
- **Trepar bordes:** saltar contra una pared con **W + Espacio**. Espacio sube, A y D mueven de costado, Shift suelta. Se queda colgado hasta que se vuelve a tocar Espacio, y arriba se queda parado en el bloque; con W apretada sale caminando enseguida.
- Las teclas se cambian en Opciones > Controles. En `config/cuerpo_vivo.properties` se puede apagar cada parte.
- En un servidor sin el mod se ven las animaciones y el cuerpo y se puede trepar, pero cubrirse no frena el dano.
