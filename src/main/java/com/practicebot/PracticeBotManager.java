package com.practicebot;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public class PracticeBotManager {
    public static final int BOT_ENTITY_ID = -9999;
    private static OtherClientPlayerEntity botEntity;
    private static Vec3d botVelocity = Vec3d.ZERO;
    private static boolean shielding = false;
    private static int shieldDisableTicks = 0;
    private static int hurtCooldown = 0;
    private static int windChargeCooldown = 0;
    private static int enderPearlCooldown = 0;

    public static OtherClientPlayerEntity getBot() {
        return botEntity;
    }

    public static void spawnBot(MinecraftClient client) {
        if (client.world == null || client.player == null) return;
        removeBot(client);

        ClientWorld world = client.world;
        GameProfile profile = new GameProfile(UUID.randomUUID(), "PracticeBot");
        botEntity = new OtherClientPlayerEntity(world, profile);
        botEntity.setId(BOT_ENTITY_ID);

        Vec3d look = client.player.getRotationVec(1.0F);
        double spawnX = client.player.getX() + look.x * 3.0;
        double spawnY = client.player.getY();
        double spawnZ = client.player.getZ() + look.z * 3.0;

        botEntity.refreshPositionAndAngles(spawnX, spawnY, spawnZ, client.player.getYaw() + 180.0F, 0.0F);
        botEntity.setHeadYaw(botEntity.getYaw());
        botEntity.setHealth(20.0F);
        botEntity.setAbsorptionAmount(4.0F);

        PracticeBotKits.equipBotKit(botEntity);
        world.addEntity(botEntity);

        botVelocity = Vec3d.ZERO;
        shielding = false;
        shieldDisableTicks = 0;
        hurtCooldown = 0;

        client.player.sendMessage(Text.literal("§a[PracticeBot] §fSpawned bot!"), true);
    }

    public static void removeBot(MinecraftClient client) {
        if (botEntity != null && client.world != null) {
            client.world.removeEntity(botEntity.getId(), Entity.RemovalReason.DISCARDED);
            botEntity = null;
        }
    }

    public static void toggleShield() {
        shielding = !shielding;
        updateBotHands();
    }

    public static void setShielding(boolean active) {
        shielding = active;
        updateBotHands();
    }

    public static boolean isShielding() {
        return shielding && shieldDisableTicks <= 0;
    }

    private static void updateBotHands() {
        if (botEntity == null) return;
        botEntity.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        if (isShielding()) {
            botEntity.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.SHIELD));
            botEntity.setCurrentHand(Hand.MAIN_HAND);
        } else {
            botEntity.clearActiveItem();
            botEntity.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        }
    }

    public static boolean tryUseCooldownItem(MinecraftClient client, ItemStack stack) {
        if (stack.isOf(Items.WIND_CHARGE)) {
            if (windChargeCooldown > 0) return false;
            windChargeCooldown = 10;
            return true;
        }
        if (stack.isOf(Items.ENDER_PEARL)) {
            if (enderPearlCooldown > 0) return false;
            enderPearlCooldown = 20;
            return true;
        }
        return true;
    }
    public static void handlePlayerAttack(MinecraftClient client, Entity target) {
        if (botEntity == null || target != botEntity || client.player == null || client.world == null) return;
        if (hurtCooldown > 0) return;

        ItemStack weapon = client.player.getMainHandStack();
        boolean isCrit = client.player.fallDistance > 0.0F && !client.player.isOnGround() && !client.player.isClimbing() && !client.player.isTouchingWater();
        boolean isMaceSmash = weapon.getItem() instanceof MaceItem && client.player.fallDistance > 1.5F;

        Vec3d toPlayer = client.player.getEntityPos().subtract(botEntity.getEntityPos()).normalize();
        Vec3d botLook = Vec3d.fromPolar(0.0F, botEntity.getYaw()).normalize();
        boolean facingAttacker = toPlayer.dotProduct(botLook) > 0.2;

        if (isShielding() && facingAttacker) {
            if (weapon.getItem() instanceof AxeItem) {
                shieldDisableTicks = 100;
                botEntity.clearActiveItem();
                botEntity.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
                client.world.playSound(client.player, botEntity.getX(), botEntity.getY(), botEntity.getZ(), SoundEvents.ITEM_SHIELD_BREAK, botEntity.getSoundCategory(), 1.0F, 1.0F);
            } else {
                client.world.playSound(client.player, botEntity.getX(), botEntity.getY(), botEntity.getZ(), SoundEvents.ITEM_SHIELD_BLOCK, botEntity.getSoundCategory(), 1.0F, 1.0F);
                double kb = 0.25;
                botVelocity = botVelocity.add(toPlayer.x * -kb, 0.1, toPlayer.z * -kb);
                hurtCooldown = 5;
                return;
            }
        }

        float damage = 8.0F;
        if (isMaceSmash) {
            float fall = (float) client.player.fallDistance;

            damage = 6.0F + Math.min(fall, 8.0F) * 4.0F;
            client.player.fallDistance = 0.0F;
            client.player.setVelocity(client.player.getVelocity().x, 0.65, client.player.getVelocity().z);
            client.world.playSound(client.player, botEntity.getX(), botEntity.getY(), botEntity.getZ(), SoundEvents.ITEM_MACE_SMASH_GROUND_HEAVY, botEntity.getSoundCategory(), 1.0F, 1.0F);
        } else if (isCrit) {
            damage *= 1.5F;
            client.world.playSound(client.player, botEntity.getX(), botEntity.getY(), botEntity.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, botEntity.getSoundCategory(), 1.0F, 1.0F);
        } else {
            client.world.playSound(client.player, botEntity.getX(), botEntity.getY(), botEntity.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, botEntity.getSoundCategory(), 1.0F, 1.0F);
        }

        float remaining = damage;
        float abs = botEntity.getAbsorptionAmount();
        if (abs > 0.0F) {
            float absorbed = Math.min(abs, remaining);
            botEntity.setAbsorptionAmount(abs - absorbed);
            remaining -= absorbed;
        }

        float newHealth = botEntity.getHealth() - remaining;
        if (newHealth <= 0.0F && botEntity.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            botEntity.setHealth(1.0F);
            botEntity.setAbsorptionAmount(8.0F);
            botEntity.getOffHandStack().decrement(1);
            botEntity.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            client.world.playSound(client.player, botEntity.getX(), botEntity.getY(), botEntity.getZ(), SoundEvents.ITEM_TOTEM_USE, botEntity.getSoundCategory(), 1.0F, 1.0F);
            client.particleManager.addEmitter(botEntity, ParticleTypes.TOTEM_OF_UNDYING, 30);
        } else {
            botEntity.setHealth(Math.max(1.0F, newHealth));
        }

        botEntity.hurtTime = 10;
        botEntity.maxHurtTime = 10;
        hurtCooldown = 10;

        double kbStrength = client.player.isSprinting() ? 0.55 : 0.4;
        botVelocity = new Vec3d(toPlayer.x * -kbStrength, 0.36, toPlayer.z * -kbStrength);
    }

    public static void tick(MinecraftClient client) {
        if (windChargeCooldown > 0) windChargeCooldown--;
        if (enderPearlCooldown > 0) enderPearlCooldown--;

        if (botEntity == null || client.world == null || client.player == null) return;
        if (botEntity.isRemoved()) {
            botEntity = null;
            return;
        }

        if (hurtCooldown > 0) hurtCooldown--;
        if (shieldDisableTicks > 0) {
            shieldDisableTicks--;
            if (shieldDisableTicks == 0) updateBotHands();
        }

        double dx = client.player.getX() - botEntity.getX();
        double dz = client.player.getZ() - botEntity.getZ();
        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        botEntity.setYaw(targetYaw);
        botEntity.setHeadYaw(targetYaw);
        botEntity.setBodyYaw(targetYaw);

        double vx = botVelocity.x;
        double vy = botVelocity.y - 0.08;
        double vz = botVelocity.z;

        double nextX = botEntity.getX() + vx;
        double nextY = botEntity.getY() + vy;
        double nextZ = botEntity.getZ() + vz;

        double groundY = client.player.getY();
        if (nextY <= groundY) {
            nextY = groundY;
            vy = 0.0;
            vx *= 0.6;
            vz *= 0.6;
        } else {
            vx *= 0.91;
            vz *= 0.91;
        }

        if (Math.abs(vx) < 0.005) vx = 0.0;
        if (Math.abs(vz) < 0.005) vz = 0.0;

        botVelocity = new Vec3d(vx, vy, vz);
        botEntity.setPosition(nextX, nextY, nextZ);

        if (botEntity.getPose() == EntityPose.GLIDING) {
            double w = 0.3;
            double h = 0.6;
            botEntity.setBoundingBox(new Box(nextX - w, nextY, nextZ - w, nextX + w, nextY + h, nextZ + w));
        }
    }
}
