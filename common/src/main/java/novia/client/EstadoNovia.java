package novia.client;

import java.util.List;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.FormattedCharSequence;
import novia.core.Animo;

public class EstadoNovia extends EntityRenderState { public Animo.Datos d = new Animo.Datos(); public float cuerpo, globo, alto; public int ropa, ancho; public List<FormattedCharSequence> frase = List.of(); }
