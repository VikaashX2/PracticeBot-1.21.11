package com.practicebot;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;

public class PracticeBotKits {

    public static void equipPlayerKit(MinecraftClient client) {
        if (client.player == null) return;
        IntegratedServer server = client.getServer();
        if (server != null) {
            server.execute(() -> {
                ServerPlayerEntity serverPlayer = server.getPlayerManager().getPlayer(client.player.getUuid());
                if (serverPlayer != null) {
                    applyKitToPlayer(serverPlayer);
                    serverPlayer.currentScreenHandler.sendContentUpdates();
                }
            });
        } else {
            applyKitToPlayer(client.player);
        }
    }

    public static void equipBotKit(PlayerEntity bot) {
        RegistryWrapper.WrapperLookup registries = bot.getEntityWorld().getRegistryManager();

        ItemStack helmet = enchant(new ItemStack(Items.NETHERITE_HELMET), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3);
        ItemStack chest = enchant(new ItemStack(Items.NETHERITE_CHESTPLATE), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3);
        ItemStack legs = enchant(new ItemStack(Items.NETHERITE_LEGGINGS), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3);
        ItemStack boots = enchant(new ItemStack(Items.NETHERITE_BOOTS), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3);
        ItemStack sword = enchant(new ItemStack(Items.NETHERITE_SWORD), registries, Enchantments.SHARPNESS, 5, Enchantments.UNBREAKING, 3);

        bot.equipStack(EquipmentSlot.HEAD, helmet);
        bot.equipStack(EquipmentSlot.CHEST, chest);
        bot.equipStack(EquipmentSlot.LEGS, legs);
        bot.equipStack(EquipmentSlot.FEET, boots);
        bot.equipStack(EquipmentSlot.MAINHAND, sword);
        bot.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
    }

    private static void applyKitToPlayer(PlayerEntity player) {
        RegistryWrapper.WrapperLookup registries = player.getEntityWorld().getRegistryManager();
        player.getInventory().clear();

        // Armor
        player.equipStack(EquipmentSlot.HEAD, enchant(new ItemStack(Items.NETHERITE_HELMET), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3));
        player.equipStack(EquipmentSlot.CHEST, enchant(new ItemStack(Items.NETHERITE_CHESTPLATE), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3));
        player.equipStack(EquipmentSlot.LEGS, enchant(new ItemStack(Items.NETHERITE_LEGGINGS), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3));
        player.equipStack(EquipmentSlot.FEET, enchant(new ItemStack(Items.NETHERITE_BOOTS), registries, Enchantments.PROTECTION, 4, Enchantments.UNBREAKING, 3, Enchantments.FEATHER_FALLING, 4));

        // Offhand
        player.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));

        // Hotbar 1-9 (slots 0-8)
        player.getInventory().setStack(0, enchant(new ItemStack(Items.NETHERITE_SWORD), registries, Enchantments.SHARPNESS, 5, Enchantments.UNBREAKING, 3));
        player.getInventory().setStack(1, enchant(new ItemStack(Items.SHIELD), registries, Enchantments.UNBREAKING, 3));
        player.getInventory().setStack(2, new ItemStack(Items.GOLDEN_APPLE, 64));
        player.getInventory().setStack(3, new ItemStack(Items.WIND_CHARGE, 64));
        player.getInventory().setStack(4, enchant(new ItemStack(Items.ELYTRA), registries, Enchantments.UNBREAKING, 3));
        player.getInventory().setStack(5, enchant(new ItemStack(Items.NETHERITE_SPEAR), registries, Enchantments.LUNGE, 3, Enchantments.UNBREAKING, 3));
        player.getInventory().setStack(6, new ItemStack(Items.ENDER_PEARL, 16));
        player.getInventory().setStack(7, enchant(new ItemStack(Items.MACE), registries, Enchantments.DENSITY, 5, Enchantments.BREACH, 4, Enchantments.WIND_BURST, 1, Enchantments.UNBREAKING, 3));
        player.getInventory().setStack(8, enchant(new ItemStack(Items.NETHERITE_AXE), registries, Enchantments.SHARPNESS, 5, Enchantments.EFFICIENCY, 5, Enchantments.UNBREAKING, 3));
    }

    private static ItemStack enchant(ItemStack stack, RegistryWrapper.WrapperLookup registries, Object... pairs) {
        RegistryWrapper.Impl<Enchantment> enchantmentRegistry = registries.getOrThrow(RegistryKeys.ENCHANTMENT);
        for (int i = 0; i < pairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            RegistryKey<Enchantment> key = (RegistryKey<Enchantment>) pairs[i];
            int level = (Integer) pairs[i + 1];
            enchantmentRegistry.getOptional(key).ifPresent(entry -> stack.addEnchantment(entry, level));
        }
        return stack;
    }
}
