package net.colezy.create_drugs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class CrackheadEntity extends TamableAnimal implements RangedAttackMob, Enemy {
    static final float SOUND_VOLUME_SCALE = 0.5F;
    private static final int TAME_CHANCE_DENOMINATOR = 500;
    private static final double WILD_ATTACK_DAMAGE = 2.0;
    private static final double TAMED_ATTACK_DAMAGE = 1.0;
    private static final EntityDataAccessor<Integer> THROW_ANIMATION_TICKS =
            SynchedEntityData.defineId(CrackheadEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> INJECTION_ANIMATION_TICKS =
            SynchedEntityData.defineId(CrackheadEntity.class, EntityDataSerializers.INT);
    private static final int THROW_ANIMATION_LENGTH = 12;
    private static final int INJECTION_ANIMATION_LENGTH = 8;
    private final List<ItemStack> stolenDrugs = new ArrayList<>();
    private int nextAggroSoundTick;
    private int nextIdleSoundTick;
    private int nextSelfInjectionTick;

    public CrackheadEntity(EntityType<? extends CrackheadEntity> type, Level level) {
        super(type, level);
        xpReward = 5;
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(CrackheadContent.SYRINGE.get()));
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ATTACK_DAMAGE, WILD_ATTACK_DAMAGE)
                .add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreedGoal(this, 1.0));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(4, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.1, 10.0F, 2.0F, false));
        goalSelector.addGoal(3, new RangedAttackGoal(this, 1.05, 30, 14.0F) {
            @Override
            public boolean canUse() {
                return !CrackheadEntity.this.isTame()
                        && CrackheadEntity.this.getTarget() instanceof Player && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !CrackheadEntity.this.isTame()
                        && CrackheadEntity.this.getTarget() instanceof Player && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Warden.class, true) {
            @Override
            public boolean canUse() {
                return !CrackheadEntity.this.isTame() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !CrackheadEntity.this.isTame() && super.canContinueToUse();
            }
        });
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !CrackheadEntity.this.isTame() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !CrackheadEntity.this.isTame() && super.canContinueToUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(THROW_ANIMATION_TICKS, 0);
        builder.define(INJECTION_ANIMATION_TICKS, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (level().getDifficulty() == Difficulty.PEACEFUL) {
            discard();
            return;
        }
        if (getThrowAnimationTicks() > 0)
            entityData.set(THROW_ANIMATION_TICKS, getThrowAnimationTicks() - 1);
        if (getInjectionAnimationTicks() > 0)
            entityData.set(INJECTION_ANIMATION_TICKS, getInjectionAnimationTicks() - 1);

        LivingEntity target = getTarget();
        boolean attacking = target != null && target.isAlive();
        boolean sprintingAtPlayer = target instanceof Player && distanceToSqr(target) > 6.25;
        setSprinting(sprintingAtPlayer);
        if (target instanceof Player && target.isAlive()) {
            if (nextSelfInjectionTick == 0) {
                nextSelfInjectionTick = tickCount + 300 + random.nextInt(301);
            } else if (tickCount >= nextSelfInjectionTick) {
                applyRandomInjectedDrug(this);
                playInjectionSound();
                startInjectionAnimation();
                nextSelfInjectionTick = tickCount + 300 + random.nextInt(301);
            }
        } else {
            nextSelfInjectionTick = 0;
        }

        if (tickCount % 40 == 0) {
            for (Warden warden : level().getEntitiesOfClass(Warden.class, getBoundingBox().inflate(20.0),
                    Warden::isAlive)) {
                if (warden.getTarget() == null) warden.setTarget(this);
            }
        }

        if (target instanceof Player && tickCount >= nextAggroSoundTick) {
            playSound(CrackheadSounds.AGGRO.get(), 1.2F * SOUND_VOLUME_SCALE,
                    0.8F + random.nextFloat() * 0.25F);
            nextAggroSoundTick = tickCount + 80 + random.nextInt(61);
        } else if (!attacking && tickCount >= nextIdleSoundTick && level().getNearestPlayer(this, 14.0) != null) {
            playSound(CrackheadSounds.IDLE.get(), 0.8F * SOUND_VOLUME_SCALE,
                    0.85F + random.nextFloat() * 0.25F);
            nextIdleSoundTick = tickCount + 120 + random.nextInt(81);
        }
    }

    public int getThrowAnimationTicks() {
        return entityData.get(THROW_ANIMATION_TICKS);
    }

    public int getInjectionAnimationTicks() {
        return entityData.get(INJECTION_ANIMATION_TICKS);
    }

    @Override
    public float getSoundVolume() {
        return SOUND_VOLUME_SCALE;
    }

    @Override
    public void tame(Player player) {
        super.tame(player);
        updateAttackDamage();
    }

    @Override
    public void setTame(boolean tame, boolean applyAttributeModifiers) {
        super.setTame(tame, applyAttributeModifiers);
        updateAttackDamage();
    }

    private void updateAttackDamage() {
        var attackDamage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null)
            attackDamage.setBaseValue(isTame() ? TAMED_ATTACK_DAMAGE : WILD_ATTACK_DAMAGE);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!isTame() && isFood(held)) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            if (level().isClientSide) return InteractionResult.SUCCESS;

            if (random.nextInt(TAME_CHANCE_DENOMINATOR) == 0) {
                tame(player);
                setOrderedToSit(false);
                setTarget(null);
                level().broadcastEntityEvent(this, (byte) 7);
            } else {
                level().broadcastEntityEvent(this, (byte) 6);
            }
            return InteractionResult.SUCCESS;
        }

        if (isTame() && isOwnedBy(player) && held.isEmpty()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                setTarget(null);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canMate(Animal other) {
        return other instanceof CrackheadEntity partner && isTame() && partner.isTame() && super.canMate(other);
    }

    public void startInjectionAnimation() {
        entityData.set(INJECTION_ANIMATION_TICKS, INJECTION_ANIMATION_LENGTH);
    }

    public void playInjectionSound() {
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH,
                SoundSource.HOSTILE, SOUND_VOLUME_SCALE, 0.9F + random.nextFloat() * 0.2F);
    }

    public static void applyRandomInjectedDrug(LivingEntity target) {
        List<Item> injectableDrugs = List.of(
                Create_drugs.JOINT.get(),
                Create_drugs.COCAINE.get(),
                Create_drugs.METHAMPHETAMINE.get(),
                Create_drugs.LSD.get(),
                NicotineContent.BEER.get(),
                NicotineContent.CIGAR.get(),
                NicotineContent.VAPE.get(),
                NicotineContent.PATCH.get());
        int selection = target.getRandom().nextInt(injectableDrugs.size() + 1);
        if (selection == injectableDrugs.size()) {
            int tier = target.getRandom().nextInt(NicotineContent.POTION_TIERS);
            if (target instanceof Player player) {
                NicotineSystem.doseFromCrackhead(player,
                        NicotineContent.POTION_BASE_DEPENDENCE + NicotineContent.POTION_STEP * tier);
            } else {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, tier));
            }
            return;
        }
        applyInjectedDrug(target, injectableDrugs.get(selection));
    }

    static void applyInjectedDrug(LivingEntity target, Item drug) {
        if (drug instanceof DrugItem drugItem) {
            drugItem.applyDrugEffects(target);
        } else if (drug == NicotineContent.CIGAR.get()
                || drug == NicotineContent.VAPE.get()
                || drug == NicotineContent.PATCH.get()) {
            if (target instanceof Player player) {
                NicotineSystem.doseFromCrackhead(player, Config.DEPENDENCE_PER_USE.get());
            } else if (drug == NicotineContent.PATCH.get()) {
                target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            } else {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0));
                if (drug == NicotineContent.VAPE.get())
                    target.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 0));
            }
        }
    }

    @Override
    public void setTarget(LivingEntity target) {
        LivingEntity previousTarget = getTarget();
        super.setTarget(target);
        if (!level().isClientSide && target instanceof Player && previousTarget != target) {
            playSound(CrackheadSounds.SPOTTED.get(), SOUND_VOLUME_SCALE, 0.8F);
            nextAggroSoundTick = tickCount + 60;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.getEntity() instanceof Warden ? false : super.hurt(source, amount);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CrackheadSounds.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CrackheadSounds.DEATH.get();
    }

    public void storeStolenDrugs(List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) stolenDrugs.add(stack.copy());
        }
    }

    public List<ItemStack> takeStolenDrugs() {
        List<ItemStack> drops = stolenDrugs.stream().map(ItemStack::copy).toList();
        stolenDrugs.clear();
        return drops;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (isTame() || !(target instanceof Player player)) return;
        entityData.set(THROW_ANIMATION_TICKS, THROW_ANIMATION_LENGTH);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE,
                0.8F * SOUND_VOLUME_SCALE, 0.7F + random.nextFloat() * 0.2F);

        if (NicotineSystem.hasCrackheadDependence(player) && random.nextFloat() < 0.2F) {
            throwBeerBottle(target);
        } else {
            throwNicotineBottle(target, chooseNicotineTier());
        }
    }

    private void throwBeerBottle(LivingEntity target) {
        ThrownBeerBottle bottle = new ThrownBeerBottle(level(), this);
        bottle.shoot(target.getX() - getX(), target.getEyeY() - bottle.getY(), target.getZ() - getZ(),
                1.45F, AlcoholContent.inaccuracy(this));
        level().addFreshEntity(bottle);
    }

    private void throwNicotineBottle(LivingEntity target, int tier) {
        ThrownNicotineBottle bottle = new ThrownNicotineBottle(level(), this, tier);
        ItemStack potion = PotionContents.createItemStack(Items.SPLASH_POTION, NicotineContent.POTIONS.get(tier));
        bottle.setItem(potion);
        bottle.shoot(target.getX() - getX(), target.getEyeY() - bottle.getY(), target.getZ() - getZ(), 1.35F, 4.0F);
        level().addFreshEntity(bottle);
    }

    private int chooseNicotineTier() {
        int totalWeight = NicotineContent.POTIONS.size() * (NicotineContent.POTIONS.size() + 1) / 2;
        int choice = random.nextInt(totalWeight);
        for (int tier = 0; tier < NicotineContent.POTIONS.size(); tier++) {
            int weight = NicotineContent.POTIONS.size() - tier;
            if (choice < weight) return tier;
            choice -= weight;
        }
        return 0;
    }

    public static boolean checkNaturalSpawn(EntityType<CrackheadEntity> type, ServerLevelAccessor level,
                                            MobSpawnType reason, BlockPos pos, RandomSource random) {
        BlockState floor = level.getBlockState(pos.below());
        return level.getDifficulty() != Difficulty.PEACEFUL
                && !level.canSeeSky(pos)
                && level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && floor.isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        if (stack.getItem() instanceof DrugItem
                || stack.getItem() instanceof NicotineItem
                || stack.getItem() instanceof NicotinePatchItem) return true;

        if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION)
                && !stack.is(Items.LINGERING_POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && NicotineContent.POTIONS.stream().anyMatch(contents::is);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        CrackheadEntity offspring = new CrackheadEntity(CrackheadContent.CRACKHEAD.get(), level);
        if (isTame()) {
            offspring.setOwnerUUID(getOwnerUUID());
            offspring.setTame(true, true);
        }
        return offspring;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ThrowAnimationTicks", getThrowAnimationTicks());
        tag.putInt("InjectionAnimationTicks", getInjectionAnimationTicks());
        ListTag stolen = new ListTag();
        for (ItemStack stack : stolenDrugs) stolen.add(stack.save(registryAccess()));
        tag.put("StolenDrugs", stolen);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        updateAttackDamage();
        entityData.set(THROW_ANIMATION_TICKS, tag.getInt("ThrowAnimationTicks"));
        entityData.set(INJECTION_ANIMATION_TICKS, tag.getInt("InjectionAnimationTicks"));
        stolenDrugs.clear();
        ListTag stolen = tag.getList("StolenDrugs", Tag.TAG_COMPOUND);
        for (int index = 0; index < stolen.size(); index++)
            ItemStack.parse(registryAccess(), stolen.getCompound(index)).ifPresent(stolenDrugs::add);
    }
}
