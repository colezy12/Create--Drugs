package net.colezy.create_drugs;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = Create_drugs.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class CrackheadEvents {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CrackheadContent.CRACKHEAD.get(), CrackheadEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacement(RegisterSpawnPlacementsEvent event) {
        event.register(CrackheadContent.CRACKHEAD.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CrackheadEntity::checkNaturalSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private CrackheadEvents() {}
}
