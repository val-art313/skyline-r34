package alas.neoforge;

import alas.client.AlasClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/** Todo el mod pasa del lado del jugador: el servidor no lo necesita. */
@Mod(value = AlasClient.ID, dist = Dist.CLIENT)
public final class AlasNeoForge {
    public AlasNeoForge() {
        // PRUEBA
    }
}
