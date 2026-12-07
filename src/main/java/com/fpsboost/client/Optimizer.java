package com.fpsboost.client;

import com.fpsboost.config.FpsConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

/** Applies settings to vanilla options and throttles frame rate dynamically. */
public final class Optimizer {
    private static int lastCap = -1;

    private Optimizer() { }

    /** Per-tick: choose the frame cap (cheap; only writes when the value changes). */
    public static void tick(MinecraftClient client) {
        if (client.options == null) return;
        FpsConfig cfg = FpsConfig.get();

        int wanted = cfg.maxFps;
        if (cfg.throttleWhenUnfocused && !client.isWindowFocused()) {
            wanted = cfg.unfocusedFps;
        }
        if (wanted != lastCap) {
            client.options.getMaxFps().setValue(wanted);
            lastCap = wanted;
        }
    }

    /** One-shot: push the visual/GPU settings into vanilla options. */
    public static void applyAll(MinecraftClient client) {
        GameOptions o = client.options;
        if (o == null) return;
        FpsConfig cfg = FpsConfig.get();

        o.getEnableVsync().setValue(!cfg.disableVsync);
        setEnum(o.getParticles(), cfg.minimalParticles ? "MINIMAL" : "ALL");
        setEnum(o.getCloudRenderMode(), cfg.noClouds ? "OFF" : "FANCY");
        o.getEntityShadows().setValue(!cfg.noEntityShadows);
        o.getEntityDistanceScaling().setValue(cfg.entityDistancePercent / 100.0);
        o.getBiomeBlendRadius().setValue(cfg.biomeBlend);
        o.getMipmapLevels().setValue(cfg.mipmaps);

        lastCap = -1; // force re-apply of the frame cap
        tick(client);
        o.write();
    }

    /** Set an enum option by constant name, so we don't depend on the enum's package/class name. */
    private static <E extends Enum<E>> void setEnum(SimpleOption<E> option, String name) {
        for (E constant : option.getValue().getDeclaringClass().getEnumConstants()) {
            if (constant.name().equalsIgnoreCase(name)) {
                option.setValue(constant);
                return;
            }
        }
    }
}
