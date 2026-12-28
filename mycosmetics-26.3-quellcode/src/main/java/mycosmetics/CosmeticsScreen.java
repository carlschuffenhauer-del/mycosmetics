package mycosmetics;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    public CosmeticsScreen() {
        super(Component.literal("✦ Cosmetics ✦"));
    }

    @Override
    protected void init() {
        // Menü am linken Rand, damit die Figur (F5) sichtbar bleibt
        for (int i = 0; i < CosmeticsMod.IDS.length; i++) {
            int index = i;
            addRenderableWidget(Button.builder(label(i), button -> {
                CosmeticsMod.toggle(CosmeticsMod.IDS[index]);
                button.setMessage(label(index));
            }).bounds(20, 45 + i * 26, 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(20, 160, 150, 20).build());
    }

    private Component label(int i) {
        String state = CosmeticsMod.isOn(CosmeticsMod.IDS[i]) ? "§aAN" : "§cAUS";
        return Component.literal(CosmeticsMod.NAMES[i] + ": " + state);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(10, 15, 180, 190, 0xC0101020); // nur ein Panel, kein Weichzeichner
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, title, 95 - font.width(title) / 2, 25, 0xFFFFD700, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
