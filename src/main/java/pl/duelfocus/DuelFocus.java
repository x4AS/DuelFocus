package pl.duelfocus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;

public class DuelFocus implements ClientModInitializer {
    private static final double PICK_RANGE = 40.0;

    public static KeyMapping focusKey;
    public static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        focusKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.duelfocus.focus", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.duelfocus"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.duelfocus.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.duelfocus"));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        FocusState.tick(mc);
        if (mc.player == null || mc.level == null) return;

        while (menuKey.consumeClick()) {
            mc.setScreen(new ConfigScreen());
        }
        while (focusKey.consumeClick()) {
            if (FocusState.isActive()) {
                FocusState.disable("Focus wyłączony");
            } else {
                Player target = lookedAtPlayer(mc);
                if (target != null) {
                    FocusState.focus(target);
                } else {
                    FocusState.message("Najedź celownikiem na gracza");
                }
            }
        }
    }

    /** Gracz pod celownikiem (najbliższy na linii wzroku). */
    private static Player lookedAtPlayer(Minecraft mc) {
        Vec3 eye = mc.player.getEyePosition();
        Vec3 end = eye.add(mc.player.getViewVector(1.0F).scale(PICK_RANGE));
        Player best = null;
        double bestDistance = Double.MAX_VALUE;

        for (Player player : mc.level.players()) {
            if (player == mc.player || player.isSpectator()) continue;
            Optional<Vec3> hit = player.getBoundingBox().inflate(0.3).clip(eye, end);
            if (hit.isPresent() && eye.distanceToSqr(hit.get()) < bestDistance) {
                bestDistance = eye.distanceToSqr(hit.get());
                best = player;
            }
        }
        return best;
    }
}
