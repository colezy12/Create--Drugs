package net.colezy.create_drugs;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class CrackheadSounds {
    public static final DeferredHolder<SoundEvent, SoundEvent> DETECTED = register("crackhead_detected");
    public static final DeferredHolder<SoundEvent, SoundEvent> IDLE = register("crackhead_idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPOTTED = register("crackhead_spotted");
    public static final DeferredHolder<SoundEvent, SoundEvent> AGGRO = register("crackhead_aggro");
    public static final DeferredHolder<SoundEvent, SoundEvent> HURT = register("crackhead_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH = register("crackhead_death");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Create_drugs.MODID, name);
        return Create_drugs.SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void init() {}

    private CrackheadSounds() {}
}
