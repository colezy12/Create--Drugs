package net.colezy.create_drugs;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Create_drugs.MODID)
public final class AncientCityCrackheadSpawner {
    private static final int ATTEMPT_INTERVAL_TICKS = 5 * 20;
    private static final int SPAWN_CHANCE_PERCENT = 5;
    private static final int MAX_CRACKHEADS_PER_CITY = 2;
    private static int ticksUntilAttempt = ATTEMPT_INTERVAL_TICKS;

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (--ticksUntilAttempt > 0) return;
        ticksUntilAttempt = ATTEMPT_INTERVAL_TICKS;

        Set<String> processedCities = new HashSet<>();
        for (ServerLevel level : event.getServer().getAllLevels()) {
            Holder<Structure> ancientCity = level.registryAccess()
                    .registryOrThrow(Registries.STRUCTURE)
                    .getHolderOrThrow(BuiltinStructures.ANCIENT_CITY);
            HolderSet<Structure> ancientCities = HolderSet.direct(ancientCity);

            for (ServerPlayer player : level.players()) {
                StructureStart city = level.structureManager()
                        .getStructureWithPieceAt(player.blockPosition(), ancientCities);
                if (!city.isValid()) continue;

                BoundingBox bounds = city.getBoundingBox();
                String cityKey = level.dimension().location() + ":"
                        + bounds.minX() + ":" + bounds.minY() + ":" + bounds.minZ();
                if (!processedCities.add(cityKey)) continue;

                trySpawnInCity(level, player, bounds);
            }
        }
    }

    private static void trySpawnInCity(ServerLevel level, ServerPlayer player, BoundingBox cityBounds) {
        List<CrackheadEntity> existing = level.getEntitiesOfClass(CrackheadEntity.class,
                new AABB(cityBounds.minX(), cityBounds.minY(), cityBounds.minZ(),
                        cityBounds.maxX() + 1.0, cityBounds.maxY() + 1.0, cityBounds.maxZ() + 1.0),
                entity -> cityBounds.isInside(entity.blockPosition()));
        if (existing.size() >= MAX_CRACKHEADS_PER_CITY) return;
        if (level.getRandom().nextInt(100) >= SPAWN_CHANCE_PERCENT) return;

        BlockPos anchor = existing.isEmpty()
                ? player.blockPosition()
                : existing.get(level.getRandom().nextInt(existing.size())).blockPosition();
        int horizontalRange = existing.isEmpty() ? 12 : 5;

        for (int attempt = 0; attempt < 32; attempt++) {
            BlockPos spawnPos = anchor.offset(
                    level.getRandom().nextInt(horizontalRange * 2 + 1) - horizontalRange,
                    level.getRandom().nextInt(5) - 2,
                    level.getRandom().nextInt(horizontalRange * 2 + 1) - horizontalRange);
            if (!cityBounds.isInside(spawnPos)
                    || !CrackheadEntity.checkNaturalSpawn(CrackheadContent.CRACKHEAD.get(), level,
                    MobSpawnType.EVENT, spawnPos, level.getRandom())) continue;

            if (CrackheadContent.CRACKHEAD.get().spawn(level, spawnPos, MobSpawnType.EVENT) != null) return;
        }
    }

    private AncientCityCrackheadSpawner() {}
}
