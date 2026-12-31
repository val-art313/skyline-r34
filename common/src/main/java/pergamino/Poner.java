package pergamino;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import pergamino.core.Reglas;

/** El jugador pide poner bloques del plano. El servidor revisa que se pueda y saca los materiales del inventario. */
public record Poner(long[] donde, int[] que, boolean pegar) implements CustomPacketPayload {
    /** Bloques por mensaje: a mano, y pegando todo en creativo. */
    public static final int MANO = 125, PEGA = 2048;
    /** Cuanto mas lejos que la mano se deja poner, para el pincel. */
    public static final double MARGEN = 2;
    public static final Type<Poner> TYPE = new Type<>(Pergamino.id("poner"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Poner> CODEC = StreamCodec.of((b, p) -> {
        b.writeBoolean(p.pegar); b.writeVarInt(p.donde.length);
        for (int i = 0; i < p.donde.length; i++) { b.writeLong(p.donde[i]); b.writeVarInt(p.que[i]); }
    }, b -> {
        boolean g = b.readBoolean(); int n = b.readVarInt();
        if (n < 0 || n > PEGA) throw new IllegalArgumentException("demasiados bloques");
        long[] d = new long[n]; int[] q = new int[n];
        for (int i = 0; i < n; i++) { d[i] = b.readLong(); q[i] = b.readVarInt(); }
        return new Poner(d, q, g);
    });
    @Override public Type<Poner> type() { return TYPE; }

    /** Por que no se pudo, y que falta. */
    private record No(String clave, Item item) { }
    private static final No BIEN = new No("", null), YA = new No("", null);

    public static void recibir(Poner m, ServerPlayer p) {
        if (p == null || p.isSpectator() || !p.isAlive()) return;
        ServerLevel n = p.level();
        if (m.pegar) { pegar(m, p, n); return; }
        if (!p.mayBuild()) { aviso(p, "permiso", null); return; }
        if (!Pergamino.lleva(p)) { aviso(p, "pergamino", null); return; }
        No mal = null; boolean puso = false;
        for (int i = 0; i < Math.min(MANO, m.donde.length); i++) {
            No r = poner(n, p, BlockPos.of(m.donde[i]), Block.stateById(m.que[i]), !puso);
            if (r == BIEN) puso = true; else if (r != YA && mal == null) mal = r;
        }
        if (puso) p.inventoryMenu.broadcastChanges(); else if (mal != null) aviso(p, mal.clave, mal.item);
    }
    private static void aviso(ServerPlayer p, String c, Item i) { p.sendOverlayMessage(i == null ? Component.translatable(Pergamino.ID + ".no." + c) : Component.translatable(Pergamino.ID + ".no." + c, new ItemStack(i).getHoverName())); }

    /** Pone el plano entero de una: solo en creativo y con permiso de comandos (o jugando solo). */
    private static void pegar(Poner m, ServerPlayer p, ServerLevel n) {
        if (!p.isCreative() || !p.canUseGameMasterBlocks() && !n.getServer().isSingleplayer()) { aviso(p, "pegar", null); return; }
        for (int i = 0; i < m.donde.length; i++) {
            BlockPos b = BlockPos.of(m.donde[i]); BlockState s = Block.stateById(m.que[i]);
            if (!n.isInWorldBounds(b) || !n.isLoaded(b) || s.getBlock() instanceof GameMasterBlock && !p.canUseGameMasterBlocks()) continue;
            // sin avisarle a los vecinos: asi no se caen las antorchas ni se rompen las camas a medio poner
            n.setBlock(b, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static No poner(ServerLevel n, ServerPlayer p, BlockPos b, BlockState s, boolean suena) {
        s = Reglas.normal(s); if (Reglas.secundaria(s)) { b = Reglas.donde(b, s); s = Reglas.otraMitad(s); }
        Reglas.Costo c = Reglas.costo(s); if (c == null || s.getBlock() instanceof GameMasterBlock) return new No("no_se_puede", null);
        if (!n.isInWorldBounds(b) || !n.isLoaded(b) || !p.isWithinBlockInteractionRange(b, MARGEN)) return new No("lejos", null);
        if (!n.mayInteract(p, b)) return new No("permiso", null);
        BlockState hay = n.getBlockState(b); if (Reglas.iguales(s, hay)) return YA;
        boolean liquido = s.getBlock() instanceof LiquidBlock, arregla = !liquido && hay.getBlock() == s.getBlock(); BlockPos b2 = Reglas.donde(b, s); boolean doble = !b2.equals(b);
        int cuesta = c.n(); if (arregla) { Reglas.Costo t = Reglas.costo(hay); cuesta = Math.max(0, cuesta - (t == null ? 0 : t.n())); }
        else if (!hay.canBeReplaced() || doble && !n.getBlockState(b2).canBeReplaced()) return new No("ocupado", null);
        if (doble && !n.isInWorldBounds(b2)) return new No("lejos", null);
        s = Reglas.sano(s); boolean gratis = p.hasInfiniteMaterials(), seca = n.dimension() == Level.NETHER; Inventory inv = p.getInventory();
        if (liquido && s.getFluidState().getType() == Fluids.WATER && seca) return new No("agua", null);
        if (s.getOptionalValue(BlockStateProperties.WATERLOGGED).orElse(false) && n.getFluidState(b).getType() != Fluids.WATER && (seca || !gratis && contar(inv, Items.WATER_BUCKET) == 0)) s = s.setValue(BlockStateProperties.WATERLOGGED, false);
        if (!liquido && !arregla) {
            if (!s.canSurvive(n, b)) return new No("apoyo", null);
            if (!doble) { s = Block.updateFromNeighbourShapes(s, n, b); if (s.isAir()) return new No("apoyo", null); }
            CollisionContext q = CollisionContext.placementContext(p); if (!n.isUnobstructed(s, b, q) || doble && !n.isUnobstructed(Reglas.otraMitad(s), b2, q)) return new No("estorba", null);
        }
        // los materiales: primero se ve que esten todos, despues se sacan
        ItemStack pila = new ItemStack(c.item());
        if (!gratis) {
            if (cuesta > 0 && contar(inv, c.item()) < cuesta) return new No("falta", c.item());
            if (c.extra() != null && !arregla && contar(inv, c.extra()) < 1) return new No("falta", c.extra());
            if (cuesta > 0 && !Reglas.noSeGasta(c.item())) pila = sacar(inv, c.item(), cuesta);
            if (c.extra() != null && !arregla) sacar(inv, c.extra(), 1);
            if (c.item() == Items.LAVA_BUCKET) inv.add(new ItemStack(Items.BUCKET)); // el balde de lava dejo su lugar libre
        }
        if (liquido && !hay.isAir() && !hay.liquid()) n.destroyBlock(b, true);
        n.setBlock(b, s, Block.UPDATE_ALL);
        if (!arregla) {
            if (!liquido) {
                BlockItem.updateCustomBlockEntityTag(n, p, b, pila); BlockEntity e = n.getBlockEntity(b);
                if (e != null) { e.applyComponentsFromItemStack(pila); e.setChanged(); }
                s.getBlock().setPlacedBy(n, b, s, p, pila);
            }
            CriteriaTriggers.PLACED_BLOCK.trigger(p, b, pila); n.gameEvent(GameEvent.BLOCK_PLACE, b, GameEvent.Context.of(p, s));
        } else if (doble) n.setBlock(b2, Reglas.otraMitad(s), Block.UPDATE_ALL);
        if (suena) { BlockSoundSet t = s.getSounds(n); BlockPos f = b; t.placeSound().ifPresent(x -> n.playSound(null, f, x, SoundSource.BLOCKS, (t.volume() + 1) / 2, t.pitch() * .8F)); }
        return BIEN;
    }
    public static int contar(Inventory v, Item i) { int n = 0; for (int k = 0; k < v.getContainerSize(); k++) { ItemStack s = v.getItem(k); if (!s.isEmpty() && s.getItem() == i) n += s.getCount(); } return n; }
    /** Saca n de un item; devuelve una copia de la pila de donde salio, por si guarda algo adentro. Usa primero las pilas comunes. */
    private static ItemStack sacar(Inventory v, Item i, int n) {
        ItemStack r = null;
        for (int paso = 0; paso < 2 && n > 0; paso++) for (int k = 0; k < v.getContainerSize() && n > 0; k++) {
            ItemStack s = v.getItem(k); if (s.isEmpty() || s.getItem() != i || paso == 0 && !s.getComponentsPatch().isEmpty()) continue;
            if (r == null) { r = s.copy(); r.setCount(1); }
            int m = Math.min(n, s.getCount()); s.shrink(m); n -= m;
        }
        v.setChanged(); return r == null ? new ItemStack(i) : r;
    }
}
