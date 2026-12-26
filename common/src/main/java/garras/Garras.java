package garras;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los Supplier. */
public final class Garras {
    public static final String ID = "garras_mecanicas";
    public static final String[] SONIDOS = {"clavar", "motor", "desplegar", "guardar"};
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("garras"));
    public static final ResourceKey<EntityType<?>> BRAZOS_KEY = ResourceKey.create(Registries.ENTITY_TYPE, id("brazos"));
    public static Supplier<Item> item; public static Supplier<EntityType<BrazosEntity>> brazos;
    public static final Map<String, Supplier<SoundEvent>> SONIDO = new HashMap<>();
    public static Consumer<CustomPacketPayload> alServidor = m -> { };

    private Garras() { }
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    /** Se ponen como una pechera y protegen un poco, asi trepar no deja al jugador indefenso. */
    public static Item crearItem() {
        return new GarrasItem(new Item.Properties().setId(ITEM_KEY).stacksTo(1).rarity(Rarity.RARE)
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST).setEquipSound(SoundEvents.ARMOR_EQUIP_IRON).setDamageOnHurt(false).build())
            .attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR, new AttributeModifier(id("armadura"), 5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST).build()));
    }
    public static EntityType<BrazosEntity> crearBrazos() { return EntityType.Builder.<BrazosEntity>of(BrazosEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(0).noSave().noSummon().fireImmune().noLootTable().build(BRAZOS_KEY); }
    public static boolean puestas(LivingEntity e) { return e.getItemBySlot(EquipmentSlot.CHEST).is(item.get()); }
}
