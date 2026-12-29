package net.colezy.create_drugs;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Create_drugs.MODID, value = Dist.CLIENT)
public final class CrackheadClientEvents {
    private static final Set<UUID> HIDDEN_CUES_PLAYED = new HashSet<>();
    private static Level trackedLevel;

    @SubscribeEvent
    public static void nearbySounds(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Level level = minecraft.level;
        if (player == null || level == null) return;
        if (trackedLevel != level) {
            trackedLevel = level;
            HIDDEN_CUES_PLAYED.clear();
        }

        for (CrackheadEntity crackhead : level.getEntitiesOfClass(CrackheadEntity.class,
                player.getBoundingBox().inflate(20.0))) {
            UUID id = crackhead.getUUID();
            double distance = player.distanceToSqr(crackhead);
            if (distance <= 20.0 * 20.0 && !player.hasLineOfSight(crackhead) && HIDDEN_CUES_PLAYED.add(id))
                play(level, crackhead.getX(), crackhead.getY(), crackhead.getZ(),
                        CrackheadSounds.DETECTED.get(), 1.0F, 0.85F);
        }
    }

    private static void play(Level level, double x, double y, double z,
                             net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level.playLocalSound(x, y, z, sound, SoundSource.HOSTILE,
                volume * CrackheadEntity.SOUND_VOLUME_SCALE, pitch, false);
    }

    private CrackheadClientEvents() {}
}
