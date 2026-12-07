package com.jjs.mod.client;

import com.jjs.mod.Move;
import com.jjs.mod.Technique;
import com.jjs.mod.Techniques;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class HudOverlay {
    private HudOverlay() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // full screen flash (ultimates, domains, Black Flash)
        if (ClientState.flashTicks > 0 && ClientState.flashTotal > 0) {
            float f = ClientState.flashTicks / (float) ClientState.flashTotal;
            int a = (int) (((ClientState.flashArgb >>> 24) & 0xFF) * f);
            if (a > 0) g.fill(0, 0, w, h, (a << 24) | (ClientState.flashArgb & 0xFFFFFF));
        }

        Technique t = Techniques.get(ClientState.tech);
        if (t == null || mc.options.hideGui) return;
        Font font = mc.font;

        int panelW = 132;
        int x0 = w - panelW - 2;
        int top = h - 132;
        int inner = panelW - 8;
        int tx = x0 + 4;
        g.fill(x0, top, w - 2, h - 14, 0x88000000);
        g.drawString(font, t.name, tx, top + 4, 0xFF000000 | t.color);
        if (ClientState.rct) g.drawString(font, "RCT", x0 + panelW - 24, top + 4, 0xFF40E070);

        // cursed energy bar
        int by = top + 16;
        if (t.maxCe > 0) {
            g.fill(tx, by, tx + inner, by + 6, 0xFF222222);
            int fillW = (int) (inner * Math.max(0f, Math.min(1f, ClientState.ce / t.maxCe)));
            g.fill(tx, by, tx + fillW, by + 6, 0xFF000000 | t.color);
        } else {
            g.drawString(font, "Heavenly Restriction", tx, by - 1, 0xFFAAAAAA);
        }

        // ability rows
        int ry = top + 27;
        for (int i = 0; i < 6; i++) {
            Move m = t.moves[i];
            int y = ry + i * 14;
            float cd = ClientState.cd[i];
            g.fill(tx, y, tx + inner, y + 12, 0x22FFFFFF);
            if (cd > 0) {
                float ratio = Math.min(1f, cd / Math.max(1, m.cooldown()));
                g.fill(tx, y, tx + (int) (inner * ratio), y + 12, 0xAA555555);
            }
            String key = Keys.MOVES[i].getTranslatedKeyMessage().getString();
            boolean noCe = t.maxCe > 0 && m.cost() > 0 && ClientState.ce < m.cost();
            int color = cd > 0 ? 0xFF888888 : noCe ? 0xFFFF5555 : 0xFFFFFFFF;
            String right = cd > 0 ? String.format("%.1fs", cd / 20f) : (m.cost() > 0 ? String.valueOf(m.cost()) : "");
            String label = font.plainSubstrByWidth("[" + key + "] " + m.name(), inner - 8 - font.width(right));
            g.drawString(font, label, tx + 2, y + 2, color);
            if (!right.isEmpty()) {
                g.drawString(font, right, tx + inner - font.width(right) - 2, y + 2, color);
            }
        }
    }
}
