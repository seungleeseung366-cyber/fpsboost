package com.fpsboost.ui;

import com.fpsboost.client.Optimizer;
import com.fpsboost.config.FpsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Lunar-style dark panel: header, preset sidebar, option list. Built only from buttons (stable API). */
public class FpsBoostScreen extends Screen {
    private static final int ACCENT = 0xFF4F8CFF;
    private static final int PANEL = 0xEE14161C;
    private static final int SIDEBAR = 0xFF0E1015;

    private final Screen parent;
    private final FpsConfig cfg = FpsConfig.get();

    private static final int[] FPS_STEPS = {30, 60, 90, 120, 144, 165, 240, 260};
    private static final int[] IDLE_STEPS = {5, 10, 15, 20, 30, 60};

    private int px, py, pw, ph;

    public FpsBoostScreen(Screen parent) {
        super(Text.literal("FPS Boost"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        pw = Math.min(380, width - 16);
        ph = Math.min(230, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        int sx = px + 8, sw = 90, y = py + 40;

        addDrawableChild(ButtonWidget.builder(Text.literal("Max FPS"), b -> { cfg.presetMaxFps(); rebuild(); })
                .dimensions(sx, y, sw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Balanced"), b -> { cfg.presetBalanced(); rebuild(); })
                .dimensions(sx, y + 24, sw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CPU Saver"), b -> { cfg.presetCpuSaver(); rebuild(); })
                .dimensions(sx, y + 48, sw, 20).build());

        int ox = px + 108, ow = pw - 116, half = (ow - 4) / 2, oy = py + 40;
        int row = 0;

        // Row 1: frame caps (cycle on click)
        addDrawableChild(ButtonWidget.builder(Text.literal("Max FPS: " + (cfg.maxFps >= 260 ? "Unlimited" : cfg.maxFps)),
                b -> { cfg.maxFps = next(FPS_STEPS, cfg.maxFps); rebuild(); })
                .dimensions(ox, oy + row * 24, half, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Idle FPS: " + cfg.unfocusedFps),
                b -> { cfg.unfocusedFps = next(IDLE_STEPS, cfg.unfocusedFps); rebuild(); })
                .dimensions(ox + half + 4, oy + row * 24, half, 20).build());
        row++;

        toggle(ox, oy + row * 24, half, "Throttle idle", cfg.throttleWhenUnfocused, v -> cfg.throttleWhenUnfocused = v);
        toggle(ox + half + 4, oy + row * 24, half, "VSync off", cfg.disableVsync, v -> cfg.disableVsync = v);
        row++;

        toggle(ox, oy + row * 24, half, "Min particles", cfg.minimalParticles, v -> cfg.minimalParticles = v);
        toggle(ox + half + 4, oy + row * 24, half, "FPS HUD", cfg.showFpsHud, v -> cfg.showFpsHud = v);
        row++;

        toggle(ox, oy + row * 24, half, "No clouds", cfg.noClouds, v -> cfg.noClouds = v);
        toggle(ox + half + 4, oy + row * 24, half, "No ent. shadows", cfg.noEntityShadows, v -> cfg.noEntityShadows = v);
        row++;

        addDrawableChild(ButtonWidget.builder(Text.literal("Entity dist: " + cfg.entityDistancePercent + "%"),
                b -> { cfg.entityDistancePercent = cfg.entityDistancePercent <= 50 ? 100 : cfg.entityDistancePercent - 25; rebuild(); })
                .dimensions(ox, oy + row * 24, ow, 20).build());

        // Footer
        int fy = py + ph - 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> {
            FpsConfig.save();
            Optimizer.applyAll(client);
        }).dimensions(px + pw - 168, fy, 76, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(px + pw - 88, fy, 76, 20).build());
    }

    private void toggle(int x, int y, int w, String label, boolean value, java.util.function.Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label + ": " + (value ? "ON" : "OFF")),
                b -> { setter.accept(!value); rebuild(); })
                .dimensions(x, y, w, 20).build());
    }

    private static int next(int[] steps, int cur) {
        for (int s : steps) if (s > cur) return s;
        return steps[0];
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xAA000000); // dim only, no blur
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(px, py, px + pw, py + ph, PANEL);
        ctx.fill(px, py, px + pw, py + 30, SIDEBAR);
        ctx.fill(px, py + 30, px + pw, py + 32, ACCENT);
        ctx.fill(px, py + 32, px + 104, py + ph, SIDEBAR);

        ctx.drawTextWithShadow(textRenderer, "FPS BOOST", px + 10, py + 11, ACCENT);
        ctx.drawTextWithShadow(textRenderer, "v1.0", px + pw - 30, py + 11, 0xFF8A8F9C);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        FpsConfig.save();
        client.setScreen(parent);
    }
}
