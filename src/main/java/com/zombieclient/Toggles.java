package com.zombieclient;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;

/** Applies modules that change vanilla settings, and puts the old value back when turned off. */
final class Toggles {
    private final Map<OptionInstance<?>, Object> previous = new HashMap<>();
    private boolean chunks, hitboxes;

    void tick(Minecraft mc) {
        apply(Module.STATIC_FOV, mc.options.fovEffectScale(), 0.0);
        apply(Module.STEADY, mc.options.bobView(), false);
        apply(Module.CLOUDS, mc.options.cloudStatus(), CloudStatus.OFF);
        apply(Module.PARTICLES, mc.options.particles(), ParticleStatus.MINIMAL);
        apply(Module.NO_BLUR, mc.options.menuBackgroundBlurriness(), 0);
        apply(Module.LOW_DETAIL, mc.options.entityShadows(), false);
        apply(Module.LOW_DETAIL, mc.options.biomeBlendRadius(), 0);
        apply(Module.LOW_DETAIL, mc.options.ambientOcclusion(), false);
        chunks = debug(mc, Module.CHUNKS, chunks, DebugScreenEntries.CHUNK_BORDERS);
        hitboxes = debug(mc, Module.HITBOXES, hitboxes, DebugScreenEntries.ENTITY_HITBOXES);
    }

    // Only touches the F3 debug entry when the module is switched.
    private boolean debug(Minecraft mc, Module m, boolean was, Identifier entry) {
        if (m.enabled != was && mc.debugEntries.isCurrentlyEnabled(entry) != m.enabled)
            mc.debugEntries.toggleStatus(entry);
        return m.enabled;
    }

    @SuppressWarnings("unchecked")
    private <T> void apply(Module m, OptionInstance<T> option, T value) {
        if (m.enabled) {
            previous.putIfAbsent(option, option.get());
            if (!value.equals(option.get())) option.set(value);
        } else if (previous.containsKey(option)) {
            option.set((T) previous.remove(option));
        }
    }
}
