package net.colezy.create_drugs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = Create_drugs.MODID)
public final class CrackheadLootEvents {
    @SubscribeEvent
    public static void stealDrugInventory(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) return;
        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof CrackheadEntity crackhead)) return;

        List<ItemStack> stolen = new ArrayList<>();
        player.getInventory().items.forEach(stack -> stealIfDrug(stack, stolen));
        player.getInventory().armor.forEach(stack -> stealIfDrug(stack, stolen));
        player.getInventory().offhand.forEach(stack -> stealIfDrug(stack, stolen));
        crackhead.storeStolenDrugs(stolen);
    }

    private static void stealIfDrug(ItemStack stack, List<ItemStack> stolen) {
        if (!isUsableDrug(stack)) return;
        stolen.add(stack.copy());
        stack.setCount(0);
    }

    private static boolean isUsableDrug(ItemStack stack) {
        return stack.is(Create_drugs.JOINT.get())
                || stack.is(Create_drugs.COCAINE.get())
                || stack.is(Create_drugs.METHAMPHETAMINE.get())
                || stack.is(Create_drugs.LSD.get())
                || stack.is(NicotineContent.BEER.get())
                || stack.is(NicotineContent.CIGAR.get())
                || stack.is(NicotineContent.VAPE.get())
                || stack.is(NicotineContent.PATCH.get())
                || stack.is(BeerFluids.BEER_BUCKET.get());
    }

    @SubscribeEvent
    public static void dropCrackheadLoot(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof CrackheadEntity crackhead)
                || !(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level)) return;

        int dropCount = 1;
        float extraDropRoll = crackhead.getRandom().nextFloat();
        if (extraDropRoll < 0.12F) dropCount = 2;
        if (extraDropRoll < 0.025F) dropCount = 3;

        ItemStack[] drugs = {
                Create_drugs.JOINT.get().getDefaultInstance(),
                Create_drugs.COCAINE.get().getDefaultInstance(),
                Create_drugs.METHAMPHETAMINE.get().getDefaultInstance(),
                Create_drugs.LSD.get().getDefaultInstance(),
                NicotineContent.BEER.get().getDefaultInstance(),
                NicotineContent.CIGAR.get().getDefaultInstance(),
                NicotineContent.VAPE.get().getDefaultInstance(),
                NicotineContent.PATCH.get().getDefaultInstance(),
                BeerFluids.BEER_BUCKET.get().getDefaultInstance()
        };
        for (int index = 0; index < dropCount; index++) {
            ItemStack drop = drugs[crackhead.getRandom().nextInt(drugs.length)].copy();
            drop.setCount(1 + crackhead.getRandom().nextInt(Math.min(4, drop.getMaxStackSize())));
            ItemEntity item = new ItemEntity(level, crackhead.getX(), crackhead.getY(), crackhead.getZ(), drop);
            item.setDefaultPickUpDelay();
            event.getDrops().add(item);
        }
        for (ItemStack stolen : crackhead.takeStolenDrugs()) {
            ItemEntity item = new ItemEntity(level, crackhead.getX(), crackhead.getY(), crackhead.getZ(), stolen);
            item.setDefaultPickUpDelay();
            event.getDrops().add(item);
        }
    }

    private CrackheadLootEvents() {}
}
