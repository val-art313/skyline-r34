#!/bin/sh
# Pinta las texturas y dibuja la figura fuera del juego (/tmp/v_*.png)
cd "$(dirname "$0")/.." && python3 herramientas/piel.py && mkdir -p /tmp/vista && javac -d /tmp/vista common/src/main/java/novia/core/*.java herramientas/Vista.java 2>&1 | grep -v 'Picked up' ; java -Djava.awt.headless=true -cp /tmp/vista Vista 2>&1 | grep -v 'Picked up'
