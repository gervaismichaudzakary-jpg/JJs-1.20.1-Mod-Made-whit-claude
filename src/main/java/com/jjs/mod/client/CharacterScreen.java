package com.jjs.mod.client;

import com.jjs.mod.Net;
import com.jjs.mod.Technique;
import com.jjs.mod.Techniques;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CharacterScreen extends Screen {
    public CharacterScreen() {
        super(Component.literal("Choose your Cursed Technique"));
    }

    @Override
    protected void init() {
        int bw = 170;
        int bh = 20;
        int gap = 6;
        int rows = (Techniques.ALL.length + 1) / 2;
        int top = this.height / 2 - (rows * (bh + gap)) / 2 + 8;
        for (int i = 0; i < Techniques.ALL.length; i++) {
            final int idx = i;
            Technique t = Techniques.ALL[i];
            int col = i % 2;
            int row = i / 2;
            int x = this.width / 2 - bw - gap / 2 + col * (bw + gap);
            int y = top + row * (bh + gap);
            StringBuilder tip = new StringBuilder(t.tagline);
            String[] keys = {"Z", "X", "C", "V", "R", "B"};
            for (int k = 0; k < 6; k++) tip.append("\n").append(keys[k]).append(": ").append(t.moves[k].name());
            this.addRenderableWidget(Button.builder(Component.literal(t.name), b -> {
                Net.CHANNEL.sendToServer(new Net.SelectMsg(idx));
                this.onClose();
            }).bounds(x, y, bw, bh).tooltip(Tooltip.create(Component.literal(tip.toString()))).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g);
        g.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        g.drawCenteredString(this.font, "Z X C V = moves   R = ultimate   B = domain / special   G = reverse technique",
                this.width / 2, 34, 0xAAAAAA);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
