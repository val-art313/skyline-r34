package bufona;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Bufona {
    public static final String ID = "amiga_bufona";
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("cascabel"));
    public static final SoundEvent CASCABEL = SoundEvent.createVariableRangeEvent(id("cascabel")), BRINCO = SoundEvent.createVariableRangeEvent(id("brinco"));
    public static Supplier<Item> item;
    public static Supplier<EntityType<Companera>> companera;
    private Bufona() { }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static Item crearItem() { return new CascabelItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.RARE)); }
    /** No se guarda con el mundo: el cascabel la vuelve a traer, asi nunca queda repetida ni perdida. */
    public static EntityType<Companera> crearCompanera() {
        return EntityType.Builder.<Companera>of(Companera::new, MobCategory.MISC).sized(.6F, 1.95F).eyeHeight(1.7F).clientTrackingRange(10).updateInterval(2)
            .noSave().noSummon().fireImmune().noLootTable().build(ResourceKey.create(Registries.ENTITY_TYPE, id("companera")));
    }
}
