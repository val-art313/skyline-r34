package movi.client;

import movi.core.Pose;

/** El estado de dibujo del jugador, con la pose del mod adentro. */
public interface Postura { Pose movi$pose(); boolean movi$activa(); void movi$activa(boolean b); }
