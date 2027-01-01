package agujero;

import agujero.nucleo.Fases;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

/** /agujero: para no esperar 67 dias. Hace falta tener los trucos prendidos. */
public final class Comandos {
    private Comandos() { }
    private static int dice(CommandSourceStack s, String k, Object... a) { s.sendSuccess(() -> Component.translatable("agujero_negro.comando." + k, a), false); return 1; }
    public static void registrar(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("agujero").requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
            .then(Commands.literal("empezar").executes(c -> dice(c.getSource(), Sueno.empezar(c.getSource().getServer()) ? "empezar" : "ya")))
            .then(Commands.literal("abrir").executes(c -> { Sueno.saltar(c.getSource().getServer(), Fases.LLEGA - 80); return dice(c.getSource(), "abrir"); }))
            .then(Commands.literal("despertar").executes(c -> { if (!Estado.de(c.getSource().getServer()).sueno()) return dice(c.getSource(), "nada"); Sueno.saltar(c.getSource().getServer(), Fases.TRAGA); return dice(c.getSource(), "despertar"); }))
            .then(Commands.literal("cofre").executes(c -> { var n = c.getSource().getServer().overworld(); Estado e = Estado.de(c.getSource().getServer()); if (e.sueno()) return dice(c.getSource(), "ya"); Premios.repartir(n, e); return 1; }))
            .then(Commands.literal("cuando").executes(c -> { var n = c.getSource().getServer().overworld(); Estado e = Estado.de(c.getSource().getServer()); return dice(c.getSource(), "cuando", String.valueOf(Math.max(0, e.proximo - Math.floorDiv(n.getOverworldClockTime(), 24000L)))); })));
    }
}
