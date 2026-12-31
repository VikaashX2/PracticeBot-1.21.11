package com.practicebot;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PracticeBotMod implements ClientModInitializer {
    public static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("practicebot", "general"));
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicebot.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PracticeBotScreen(null));
                }
            }
            PracticeBotManager.tick(client);
        });

        ClientCommandRegistrationCallback.EVENT.register(PracticeBotMod::registerCommands);
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandRegistryAccess registryAccess) {
        dispatcher.register(ClientCommandManager.literal("pbot")
                .executes(context -> {
                    MinecraftClient client = context.getSource().getClient();
                    client.send(() -> client.setScreen(new PracticeBotScreen(null)));
                    return 1;
                })
                .then(ClientCommandManager.literal("spawn")
                        .executes(context -> {
                            PracticeBotManager.spawnBot(context.getSource().getClient());
                            return 1;
                        }))
                .then(ClientCommandManager.literal("remove")
                        .executes(context -> {
                            PracticeBotManager.removeBot(context.getSource().getClient());
                            return 1;
                        }))
        );
    }
}
