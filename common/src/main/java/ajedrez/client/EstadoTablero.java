package ajedrez.client;

import ajedrez.core.*;
import java.util.List;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.FormattedCharSequence;

public class EstadoTablero extends EntityRenderState { public Escena escena; public Gata.Animo animo; public float giro, aplasta = 1, globo; public boolean negras, lejos; public List<FormattedCharSequence> frase = List.of(); public int anchoFrase; }
