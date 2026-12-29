package net.colezy.create_drugs;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = Create_drugs.MODID)
public final class CrackheadCombatEvents {
    @net.neoforged.bus.api.SubscribeEvent
    public static void injectPlayer(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)
                || event.getNewDamage() <= 0
                || !(event.getSource().getDirectEntity() instanceof CrackheadEntity crackhead)) return;

        CrackheadEntity.applyRandomInjectedDrug(player);
        crackhead.playInjectionSound();
        crackhead.startInjectionAnimation();
    }

    private CrackheadCombatEvents() {}
}
