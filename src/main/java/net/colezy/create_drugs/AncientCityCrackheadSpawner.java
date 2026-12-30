package net.colezy.create_drugs;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Create_drugs.MODID)
public final class AncientCityCrackheadSpawner {
    private static long ticksSinceAttempt;

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("createdrugs")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.translatable("command.create_drugs.crackhead.help"), false);
                    return 1;
                })
                .then(Commands.literal("crackhead")
                        .then(setting("spawnChance", Config.CRACKHEAD_SPAWN_CHANCE, 0, 100,
                                "command.create_drugs.crackhead.spawn_chance"))
                        .then(setting("spawnTime", Config.CRACKHEAD_SPAWN_INTERVAL, 1, Integer.MAX_VALUE,
                                "command.create_drugs.crackhead.spawn_time"))
                        .then(setting("maxPerCity", Config.CRACKHEAD_CITY_LIMIT, 0, Integer.MAX_VALUE,
                                "command.create_drugs.crackhead.max_per_city"))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> setting(
            String name, ModConfigSpec.IntValue setting, int min, int max, String message) {
        return Commands.literal(name)
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.translatable(message, setting.get()), false);
                    return 1;
                })
                .then(Commands.argument("value", IntegerArgumentType.integer(min, max))
                        .executes(context -> {
                            int value = IntegerArgumentType.getInteger(context, "value");
                            setting.set(value);
                            Config.SPEC.save();
                            context.getSource().sendSuccess(() -> Component.translatable(message, value), true);
                            return 1;
                        }));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ticksSinceAttempt = 0;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++ticksSinceAttempt < Config.CRACKHEAD_SPAWN_INTERVAL.get() * 20L) return;
        ticksSinceAttempt = 0;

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
        if (existing.size() >= Config.CRACKHEAD_CITY_LIMIT.get()) return;
        if (level.getRandom().nextInt(100) >= Config.CRACKHEAD_SPAWN_CHANCE.get()) return;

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
