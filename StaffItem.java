package net.arcanesurvival;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class StaffItem extends Item {
    public enum Kind { FIRE, ICE, LIGHTNING, WIND, HEAL }

    private final Kind kind;
    private final int cooldown;

    public StaffItem(Settings settings, Kind kind, int cooldown) {
        super(settings);
        this.kind = kind;
        this.cooldown = cooldown;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!(world instanceof ServerWorld sw)) {
            return ActionResult.SUCCESS;
        }
        boolean ok = switch (kind) {
            case FIRE -> fire(sw, user);
            case ICE -> ice(sw, user);
            case LIGHTNING -> lightning(sw, user);
            case WIND -> wind(sw, user);
            case HEAL -> heal(sw, user);
        };
        if (!ok) {
            return ActionResult.FAIL;
        }
        user.getItemCooldownManager().set(stack, cooldown);
        stack.damage(1, user, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        return ActionResult.SUCCESS;
    }

    private boolean fire(ServerWorld w, PlayerEntity p) {
        Vec3d look = p.getRotationVec(1.0f);
        SmallFireballEntity ball = new SmallFireballEntity(w, p, look.multiply(1.5));
        ball.setVelocity(look.multiply(1.6));
        ball.setPosition(p.getX() + look.x, p.getEyeY() - 0.1 + look.y, p.getZ() + look.z);
        w.spawnEntity(ball);
        w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0f, 1.0f);
        return true;
    }

    private boolean ice(ServerWorld w, PlayerEntity p) {
        LivingEntity target = findTarget(w, p, 20);
        if (target == null) {
            return false;
        }
        target.damage(w, w.getDamageSources().freeze(), 5.0f);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 3));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 140, 0));
        Vec3d from = p.getEyePos();
        Vec3d to = target.getBoundingBox().getCenter();
        for (int i = 0; i <= 20; i++) {
            Vec3d pt = from.lerp(to, i / 20.0);
            w.spawnParticles(ParticleTypes.SNOWFLAKE, pt.x, pt.y, pt.z, 2, 0.05, 0.05, 0.05, 0.0);
        }
        w.spawnParticles(ParticleTypes.SNOWFLAKE, to.x, to.y, to.z, 30, 0.4, 0.6, 0.4, 0.05);
        w.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.0f, 1.2f);
        return true;
    }

    private boolean lightning(ServerWorld w, PlayerEntity p) {
        Vec3d pos;
        LivingEntity target = findTarget(w, p, 40);
        if (target != null) {
            pos = target.getPos();
        } else {
            HitResult hit = p.raycast(40.0, 1.0f, false);
            if (hit.getType() == HitResult.Type.MISS) {
                return false;
            }
            pos = hit.getPos();
        }
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w, SpawnReason.TRIGGERED);
        if (bolt == null) {
            return false;
        }
        bolt.setPosition(pos.x, pos.y, pos.z);
        if (p instanceof ServerPlayerEntity sp) {
            bolt.setChanneler(sp);
        }
        w.spawnEntity(bolt);
        return true;
    }

    private boolean wind(ServerWorld w, PlayerEntity p) {
        Vec3d look = p.getRotationVec(1.0f);
        p.setVelocity(look.multiply(1.8).add(0.0, 0.3, 0.0));
        p.velocityModified = true;
        p.fallDistance = 0;
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 100, 0));
        w.spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.5, p.getZ(), 25, 0.4, 0.4, 0.4, 0.05);
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_BREEZE_JUMP, SoundCategory.PLAYERS, 1.0f, 1.0f);
        return true;
    }

    private boolean heal(ServerWorld w, PlayerEntity p) {
        p.heal(6.0f);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
        w.spawnParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.4, 0.5, 0.4, 0.02);
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6f, 1.5f);
        return true;
    }

    private static LivingEntity findTarget(ServerWorld w, PlayerEntity p, double range) {
        Vec3d eye = p.getEyePos();
        Vec3d look = p.getRotationVec(1.0f);
        Box box = p.getBoundingBox().stretch(look.multiply(range)).expand(1.5);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
            Vec3d to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > range || to.normalize().dotProduct(look) < 0.97) {
                continue;
            }
            if (d < bestDist) {
                bestDist = d;
                best = (LivingEntity) e;
            }
        }
        return best;
    }
}
