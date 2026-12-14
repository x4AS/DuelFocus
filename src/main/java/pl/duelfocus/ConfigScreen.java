package pl.duelfocus;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;

public class ConfigScreen extends Screen {
    private KeyMapping waitingFor;

    public ConfigScreen() {
        super(Component.literal("DuelFocus"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;

        addKeyButton("Klawisz focus", DuelFocus.focusKey, left, 30);
        addKeyButton("Klawisz menu", DuelFocus.menuKey, left, 54);

        String off = FocusState.isActive()
                ? "Wyłącz focus (" + FocusState.targetName() + ")"
                : "Focus wyłączony";
        Button offButton = Button.builder(Component.literal(off), b -> {
            FocusState.disable("Focus wyłączony");
            rebuildWidgets();
        }).bounds(left, 78, 310, 20).build();
        offButton.active = FocusState.isActive();
        addRenderableWidget(offButton);

        List<Player> players = minecraft.level.players().stream()
                .filter(p -> p != minecraft.player && !p.isSpectator())
                .sorted(Comparator.comparingDouble((Player p) -> p.distanceToSqr(minecraft.player)))
                .limit(8)
                .map(p -> (Player) p)
                .toList();

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            String label = player.getGameProfile().getName()
                    + " (" + (int) player.distanceTo(minecraft.player) + " m)";
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                FocusState.focus(player);
                onClose();
            }).bounds(left + (i % 2) * 157, 116 + (i / 2) * 22, 153, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
                .bounds(width / 2 - 75, height - 26, 150, 20).build());
    }

    private void addKeyButton(String name, KeyMapping key, int x, int y) {
        String value = waitingFor == key
                ? "> naciśnij klawisz <"
                : key.getTranslatedKeyMessage().getString();
        addRenderableWidget(Button.builder(Component.literal(name + ": " + value), b -> {
            waitingFor = key;
            rebuildWidgets();
        }).bounds(x, y, 310, 20).build());
    }

    private void bind(InputConstants.Key input) {
        waitingFor.setKey(input);
        KeyMapping.resetMapping();
        minecraft.options.save();
        waitingFor = null;
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingFor != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingFor = null;
                rebuildWidgets();
            } else {
                bind(InputConstants.getKey(keyCode, scanCode));
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (waitingFor != null) {
            bind(InputConstants.Type.MOUSE.getOrCreate(button));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        graphics.drawCenteredString(font, "Wybierz cel (najbliżsi gracze):", width / 2, 104, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
