package com.fpsboost.client;

import com.fpsboost.config.FpsConfig;
import com.fpsboost.ui.FpsBoostScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class FpsBoostClient implements ClientModInitializer {
    public static final String MOD_ID = "fpsboost";
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        FpsConfig.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fpsboost.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Optimizer.tick(client);
            while (openKey.wasPressed()) {
                client.setScreen(new FpsBoostScreen(client.currentScreen));
            }
        });

        // Apply saved settings once the client is up.
        ClientTickEvents.START_CLIENT_TICK.register(new ClientTickEvents.StartTick() {
            private boolean done = false;
            @Override
            public void onStartTick(MinecraftClient client) {
                if (!done && client.options != null) {
                    done = true;
                    Optimizer.applyAll(client);
                }
            }
        });

        // /fpsboost  -> works without a keyboard (touch launchers)
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("fpsboost").executes(ctx -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.send(() -> mc.setScreen(new FpsBoostScreen(mc.currentScreen)));
                    return 1;
                })));

        // Small FPS counter
        HudElementRegistry.addLast(Identifier.of(MOD_ID, "fps_hud"), (context, tickCounter) -> {
            FpsConfig cfg = FpsConfig.get();
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!cfg.showFpsHud || mc.options.hudHidden) return;
            String text = mc.getCurrentFps() + " FPS";
            int w = mc.textRenderer.getWidth(text);
            context.fill(4, 4, 4 + w + 8, 16, 0x99101015);
            context.fill(4, 4, 6, 16, 0xFF4F8CFF);
            context.drawTextWithShadow(mc.textRenderer, text, 10, 6, 0xFFFFFFFF);
        });
    }
}
