package net.colezy.create_drugs;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CrackheadContent {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Create_drugs.MODID);

    public static final DeferredItem<SyringeItem> SYRINGE =
            Create_drugs.ITEMS.register("crackhead_syringe", SyringeItem::new);
    public static final DeferredHolder<EntityType<?>, EntityType<CrackheadEntity>> CRACKHEAD = ENTITIES.register("crackhead",
            () -> EntityType.Builder.<CrackheadEntity>of(CrackheadEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build(id("crackhead").toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownNicotineBottle>> THROWN_NICOTINE_BOTTLE =
            ENTITIES.register("thrown_nicotine_bottle",
                    () -> EntityType.Builder.<ThrownNicotineBottle>of(ThrownNicotineBottle::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                            .build(id("thrown_nicotine_bottle").toString()));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(Create_drugs.MODID, name);
    }

    private CrackheadContent() {}
}
