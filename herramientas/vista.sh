#!/bin/bash
cd "$(dirname "$0")/.."; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; mkdir -p /tmp/nuc && javac -nowarn -d /tmp/nuc common/src/main/java/cuerpovivo/nucleo/*.java herramientas/Vista.java && java -Djava.awt.headless=true -cp /tmp/nuc Vista "$@"
