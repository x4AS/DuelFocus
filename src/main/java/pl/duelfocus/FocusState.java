package pl.duelfocus;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class FocusState {
    private static UUID target;
    private static String targetName = "";

    private FocusState() {}

    public static boolean isActive() {
        return target != null;
    }

    public static String targetName() {
        return targetName;
    }

    public static void focus(Player player) {
        target = player.getUUID();
        targetName = player.getGameProfile().getName();
        message("Focus: " + targetName);
    }

    public static void disable(String reason) {
        target = null;
        message(reason);
    }

    public static void tick(Minecraft mc) {
        if (target == null) return;
        if (mc.level == null) {
            target = null;
            return;
        }
        Player player = mc.level.getPlayerByUUID(target);
        if (player == null || player.isDeadOrDying()) {
            disable("Cel zniknął, focus wyłączony");
        }
    }

    public static boolean shouldHide(Entity entity) {
        if (target == null) return false;
        // także to, co siedzi na ukrytym graczu (np. hologramy z rangą)
        Entity vehicle = entity.getVehicle();
        if (vehicle != null && shouldHide(vehicle)) return true;

        return entity instanceof Player
                && entity != Minecraft.getInstance().player
                && !entity.getUUID().equals(target);
    }

    public static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal(text), true);
        }
    }
}
