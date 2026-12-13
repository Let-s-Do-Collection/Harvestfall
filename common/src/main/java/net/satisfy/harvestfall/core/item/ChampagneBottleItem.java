package net.satisfy.harvestfall.core.item;

import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.harvestfall.core.entity.BigCheese;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ChampagneBottleItem extends Item {
    public static final int SHAKE_TICKS = 40;
    private static final int MIN_SHAKE = 6;
    private static final int USE_TICKS = 72000;
    private static final int COOLDOWN = 10;
    private static final int COLOR = 0xFFF2C14E;
    private static final double MIN_RANGE = 3.0D;
    private static final double MAX_RANGE = 10.0D;
    private static final double CONE = 0.88D;
    private static final double MIN_KNOCKBACK = 0.4D;
    private static final double MAX_KNOCKBACK = 1.6D;
    private static final double RECOIL = 0.35D;
    private static final float MAX_DAMAGE = 4.0F;
    private static final int MAX_DAZE = 20 * 4;

    public ChampagneBottleItem(Properties properties) {
        super(properties);
    }

    public static float shake(LivingEntity entity, float partialTick) {
        return Mth.clamp((entity.getTicksUsingItem() + partialTick) / SHAKE_TICKS, 0.0F, 1.0F);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int remainingUseDuration) {
        int used = USE_TICKS - remainingUseDuration;
        if (level.isClientSide() || used % 4 != 0 || used > SHAKE_TICKS) {
            return;
        }
        float shake = (float) used / SHAKE_TICKS;
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.PLAYERS, 0.6F + 0.4F * shake, 0.9F + 1.1F * shake);
        if (used == SHAKE_TICKS) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.6F);
        }
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int remainingUseDuration) {
        int used = USE_TICKS - remainingUseDuration;
        if (used < MIN_SHAKE || !(entity instanceof Player player)) {
            return;
        }
        float shake = Mth.clamp((float) used / SHAKE_TICKS, 0.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            spray(serverLevel, player, shake);
        }
        Vec3 look = player.getLookAngle();
        player.push(-look.x * RECOIL * shake, 0.0D, -look.z * RECOIL * shake);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            ItemStack empty = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(empty)) {
                player.drop(empty, false);
            }
        }
    }

    private static void spray(ServerLevel level, Player player, float shake) {
        double range = Mth.lerp(shake, MIN_RANGE, MAX_RANGE);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 from = eye.add(look.scale(0.6D)).subtract(0.0D, 0.25D, 0.0D);
        Vec3 end = level.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        double reach = end.distanceTo(eye);

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0F + 0.5F * shake, 1.8F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.6F + 0.4F * shake, 1.4F);

        ColorParticleOption gold = ColorParticleOption.create(FoundationParticles.DYE_SPLASH.get(), COLOR);
        int particles = 12 + Mth.floor(36 * shake);
        for (int i = 0; i < particles; i++) {
            double distance = level.random.nextDouble() * reach;
            Vec3 at = from.add(look.scale(distance));
            double spread = 0.08D + distance * 0.06D;
            level.sendParticles(gold, at.x + (level.random.nextDouble() - 0.5D) * spread, at.y + (level.random.nextDouble() - 0.5D) * spread, at.z + (level.random.nextDouble() - 0.5D) * spread, 0, look.x, look.y * 0.4D, look.z, 0.2D + 0.3D * shake);
        }
        for (int i = 0; i < 6; i++) {
            level.sendParticles(gold, from.x, from.y, from.z, 0, look.x + (level.random.nextDouble() - 0.5D) * 0.4D, 0.2D, look.z + (level.random.nextDouble() - 0.5D) * 0.4D, 0.6D);
        }

        douse(level, player, eye, look, reach);

        double knockback = Mth.lerp(shake, MIN_KNOCKBACK, MAX_KNOCKBACK);
        DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BigCheese.CHAMPAGNE_DAMAGE), player);
        ColorParticleOption drip = ColorParticleOption.create(FoundationParticles.COLORED_DRIP.get(), COLOR);
        AABB area = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.5D);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, target -> target != player && target.isAlive() && !target.isSpectator());
        for (LivingEntity target : targets) {
            Vec3 center = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            Vec3 offset = center.subtract(eye);
            double distance = offset.length();
            if (distance > reach + target.getBbWidth() || offset.normalize().dot(look) < CONE || !player.hasLineOfSight(target)) {
                continue;
            }
            target.clearFire();
            target.hurt(source, MAX_DAMAGE * shake);
            target.knockback(knockback, -look.x, -look.z);
            target.hurtMarked = true;
            if (HarvestBrawlStars.isRaidingParty(target)) {
                int daze = Math.max(20, Mth.floor(MAX_DAZE * shake));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, daze, 1), player);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, daze, 0), player);
            }
            level.sendParticles(drip, target.getX(), target.getY() + target.getBbHeight() * 0.8D, target.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.0D);
        }
    }

    private static void douse(ServerLevel level, Player player, Vec3 eye, Vec3 look, double reach) {
        BlockPos last = null;
        for (double distance = 0.5D; distance <= reach + 0.5D; distance += 0.5D) {
            BlockPos pos = BlockPos.containing(eye.add(look.scale(distance)));
            if (pos.equals(last)) {
                continue;
            }
            last = pos;
            douseAt(level, player, pos);
            douseAt(level, player, pos.below());
        }
    }

    private static void douseAt(ServerLevel level, Player player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BaseFireBlock) {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.4F);
        } else if (CampfireBlock.isLitCampfire(state)) {
            CampfireBlock.dowse(player, level, pos, state);
            level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), 11);
            level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return USE_TICKS;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.harvestfall.champagne_bottle").withStyle(ChatFormatting.GRAY));
    }
}
