package agujero;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Punto comun de los modloaders: cada uno registra las cosas y completa los mapas. */
public final class Agujero {
    public static final String ID = "agujero_negro";
    public static final String[] BLOQUES = {"mena_singularita", "nucleo_meteorito", "piedra_meteorito", "cofre_estelar"};
    public static final String[] ITEMS = {"singularita", "plantilla_singularita", "casco_singularita", "pechera_singularita", "grebas_singularita", "botas_horizonte", "espada_singularita", "pico_singularita"};
    public static final String[] SONIDOS = {"zumbido", "apertura", "aviso", "pulso", "colapso", "despertar", "meteorito", "impacto", "cofre_cae", "cofre_llega", "devorado", "devorado_muere", "aullador", "chillido", "cuchillas", "tajo", "tejedora", "hebra", "armadura_prende", "armadura_apaga"};
    public static final String[] MONSTRUOS = {"aullador", "cuchillas", "tejedora"};

    public static final Map<String, Supplier<Block>> bloques = new LinkedHashMap<>();
    public static final Map<String, Supplier<Item>> items = new LinkedHashMap<>();
    public static final Map<String, Supplier<SoundEvent>> sonidos = new LinkedHashMap<>();
    public static Supplier<BlockEntityType<CofreBE>> cofre;
    public static Supplier<EntityType<Devorado>> devorado;
    public static final Map<String, Supplier<EntityType<? extends Monstruo>>> monstruos = new LinkedHashMap<>();
    public static Supplier<EntityType<Caida>> caida;
    public static BiConsumer<ServerPlayer, CustomPacketPayload> alCliente = (p, m) -> { };

    private static final TagKey<Item> REPARA = TagKey.create(Registries.ITEM, id("repara_singularita"));
    /** Un escalon arriba de la netherita. */
    private static final ArmorMaterial ARMADURA = new ArmorMaterial(45, Map.of(ArmorType.HELMET, 4, ArmorType.CHESTPLATE, 9, ArmorType.LEGGINGS, 7, ArmorType.BOOTS, 4, ArmorType.BODY, 20), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 4, .12F, REPARA, ResourceKey.create(EquipmentAssets.ROOT_ID, id("singularita")));
    private static final ToolMaterial HERRAMIENTA = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2600, 11.5F, 5.5F, 18, REPARA);

    private Agujero() { }
    public static Identifier id(String r) { return Identifier.fromNamespaceAndPath(ID, r); }
    public static SoundEvent sonido(String n) { return sonidos.get(n).get(); }
    public static SoundEvent crearSonido(String n) { return SoundEvent.createVariableRangeEvent(id(n)); }
    public static Block bloque(String n) { return bloques.get(n).get(); }
    public static Item item(String n) { return items.get(n).get(); }

    public static Block crearBloque(String n) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).setId(ResourceKey.create(Registries.BLOCK, id(n))).requiresCorrectToolForDrops().strength(n.equals("piedra_meteorito") ? 3 : 6, 1200);
        return switch (n) {
            case "mena_singularita" -> new DropExperienceBlock(UniformInt.of(4, 9), p.lightLevel(s -> 7));
            case "nucleo_meteorito" -> new DropExperienceBlock(UniformInt.of(12, 20), p.lightLevel(s -> 12));
            case "cofre_estelar" -> new CofreBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(ResourceKey.create(Registries.BLOCK, id(n))).strength(1.5F, 1200).noOcclusion().lightLevel(s -> 9));
            default -> new Block(p);
        };
    }
    private static Component t(String k) { return Component.translatable("item.agujero_negro.plantilla_singularita." + k); }
    private static Identifier hueco(String n) { return Identifier.withDefaultNamespace("container/slot/" + n); }
    public static Item crearItem(String n) {
        Item.Properties p = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(n))).fireResistant();
        return switch (n) {
            case "singularita" -> new Item(p.rarity(Rarity.RARE));
            case "plantilla_singularita" -> new SmithingTemplateItem(t("para").copy().withStyle(net.minecraft.ChatFormatting.BLUE), t("con").copy().withStyle(net.minecraft.ChatFormatting.BLUE), t("base"), t("agregado"), List.of(hueco("helmet"), hueco("chestplate"), hueco("leggings"), hueco("boots"), hueco("sword"), hueco("pickaxe")), List.of(hueco("amethyst_shard")), p.rarity(Rarity.RARE));
            case "casco_singularita" -> new AyudaItem(p.humanoidArmor(ARMADURA, ArmorType.HELMET).rarity(Rarity.EPIC));
            case "pechera_singularita" -> new AyudaItem(p.humanoidArmor(ARMADURA, ArmorType.CHESTPLATE).rarity(Rarity.EPIC));
            case "grebas_singularita" -> new AyudaItem(p.humanoidArmor(ARMADURA, ArmorType.LEGGINGS).rarity(Rarity.EPIC));
            case "botas_horizonte" -> new AyudaItem(p.humanoidArmor(ARMADURA, ArmorType.BOOTS).rarity(Rarity.EPIC));
            case "espada_singularita" -> new Item(p.sword(HERRAMIENTA, 3, -2.4F).rarity(Rarity.RARE));
            case "pico_singularita" -> new Item(p.pickaxe(HERRAMIENTA, 1, -2.8F).rarity(Rarity.RARE));
            default -> new net.minecraft.world.item.BlockItem(bloque(n), p.useBlockDescriptionPrefix());
        };
    }
    public static BlockEntityType<CofreBE> crearCofre() { return new BlockEntityType<>(CofreBE::new, Set.of(bloque("cofre_estelar"))); }
    private static ResourceKey<EntityType<?>> llave(String n) { return ResourceKey.create(Registries.ENTITY_TYPE, id(n)); }
    public static EntityType<Devorado> crearDevorado() { return EntityType.Builder.<Devorado>of(Devorado::new, MobCategory.MONSTER).sized(.7F, 2.5F).eyeHeight(2.2F).clientTrackingRange(8).noSave().fireImmune().noLootTable().notInPeaceful().build(llave("devorado")); }
    public static EntityType<? extends Monstruo> crearMonstruo(String n) {
        return switch (n) {
            case "aullador" -> criatura(EntityType.Builder.<Aullador>of(Aullador::new, MobCategory.MONSTER).sized(1.3F, 1.1F).eyeHeight(.6F)).build(llave(n));
            case "cuchillas" -> criatura(EntityType.Builder.<Cuchillas>of(Cuchillas::new, MobCategory.MONSTER).sized(.75F, 2.3F).eyeHeight(2.1F)).build(llave(n));
            default -> criatura(EntityType.Builder.<Tejedora>of(Tejedora::new, MobCategory.MONSTER).sized(1.3F, 1.85F).eyeHeight(1.5F)).build(llave(n));
        };
    }
    @SuppressWarnings("unchecked") public static Monstruo nuevo(String n, net.minecraft.world.level.Level l) { EntityType<?> t = monstruos.get(n).get(); return switch (n) { case "aullador" -> new Aullador((EntityType<Aullador>) t, l); case "cuchillas" -> new Cuchillas((EntityType<Cuchillas>) t, l); default -> new Tejedora((EntityType<Tejedora>) t, l); }; }
    private static <T extends Monstruo> EntityType.Builder<T> criatura(EntityType.Builder<T> b) { return b.clientTrackingRange(8).noSave().fireImmune().noLootTable().notInPeaceful(); }
    public static AttributeSupplier.Builder atributos(String n) { return switch (n) { case "aullador" -> Aullador.atributos(); case "cuchillas" -> Cuchillas.atributos(); default -> Tejedora.atributos(); }; }
    public static EntityType<Caida> crearCaida() { return EntityType.Builder.<Caida>of(Caida::new, MobCategory.MISC).sized(.9F, .9F).clientTrackingRange(16).updateInterval(20).noSave().noSummon().fireImmune().noLootTable().build(llave("caida")); }
}
