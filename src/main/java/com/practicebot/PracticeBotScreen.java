package com.practicebot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PracticeBotScreen extends Screen {
    private final Screen parent;

    public PracticeBotScreen(Screen parent) {
        super(Text.literal("PracticeBot Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2 - 100;
        int startY = this.height / 4;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Spawn Bot"), button -> {
            if (this.client != null) {
                PracticeBotManager.spawnBot(this.client);
                this.close();
            }
        }).dimensions(centerX, startY, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Toggle Bot Shield: " + (PracticeBotManager.isShielding() ? "ON" : "OFF")), button -> {
            PracticeBotManager.toggleShield();
            button.setMessage(Text.literal("Toggle Bot Shield: " + (PracticeBotManager.isShielding() ? "ON" : "OFF")));
        }).dimensions(centerX, startY + 26, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Equip PvP Kit"), button -> {
            if (this.client != null) {
                PracticeBotKits.equipPlayerKit(this.client);
                this.close();
            }
        }).dimensions(centerX, startY + 52, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Remove Bot"), button -> {
            if (this.client != null) {
                PracticeBotManager.removeBot(this.client);
                this.close();
            }
        }).dimensions(centerX, startY + 78, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Go to World"), button -> {
            if (this.client != null) {
                CreateWorldScreen.show(this.client, () -> this.client.setScreen(this));
                
            }
        }).dimensions(centerX, startY + 104, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> this.close())
                .dimensions(centerX, startY + 136, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
