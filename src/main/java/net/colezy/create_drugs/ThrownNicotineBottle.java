package net.colezy.create_drugs;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownNicotineBottle extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Integer> DEPENDENCE =
            SynchedEntityData.defineId(ThrownNicotineBottle.class, EntityDataSerializers.INT);

    public ThrownNicotineBottle(EntityType<? extends ThrownNicotineBottle> type, Level level) {
        super(type, level);
    }

    public ThrownNicotineBottle(Level level, LivingEntity owner, int tier) {
        super(CrackheadContent.THROWN_NICOTINE_BOTTLE.get(), owner, level);
        entityData.set(DEPENDENCE, NicotineContent.POTION_BASE_DEPENDENCE + NicotineContent.POTION_STEP * tier);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DEPENDENCE, NicotineContent.POTION_BASE_DEPENDENCE);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SPLASH_POTION;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide && result.getEntity() instanceof Player player)
            NicotineSystem.doseFromCrackhead(player, entityData.get(DEPENDENCE));
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.8F, 1.1F);
            discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Dependence", entityData.get(DEPENDENCE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DEPENDENCE, tag.getInt("Dependence"));
    }
}
