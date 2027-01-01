package com.teaga.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class Hud {
    private Hud() {}
    public static final int YELLOW = 0xFFFFD700, AMBER = 0xFFFFC107, WHITE = 0xFFFFFFFF, BLACK = 0xFF121212;
    private static final int[] MODULE_OF = {TeagaClient.FPS, TeagaClient.CPS, TeagaClient.KEYSTROKES};
    private static final int[][] SIZE = {{56, 14}, {56, 14}, {62, 76}};

    public static boolean visible(int e) { return TeagaClient.on(MODULE_OF[e]); }
    public static int w(int e) { return SIZE[e][0]; }
    public static int h(int e) { return SIZE[e][1]; }
    public static int x(int e) { return TeagaClient.DATA[3 + e * 2]; }
    public static int y(int e) { return TeagaClient.DATA[4 + e * 2]; }

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        // Limita a posicao caso a janela tenha diminuido, sem alterar o arquivo.
        for (int e = 0; e < 3; e++) {
            if (!visible(e)) continue;
            int x = Math.max(0, Math.min(x(e), g.guiWidth() - w(e)));
            int y = Math.max(0, Math.min(y(e), g.guiHeight() - h(e)));
            if (e == 0) label(g, x, y, mc.getFps() + " FPS");
            if (e == 1) label(g, x, y, TeagaClient.DATA[1] + " | " + TeagaClient.DATA[2]);
            if (e == 2) {
                var o = mc.options;
                box(g, x + 21, y, 20, 18, "W", o.keyUp.isDown());
                box(g, x, y + 20, 20, 18, "A", o.keyLeft.isDown());
                box(g, x + 21, y + 20, 20, 18, "S", o.keyDown.isDown());
                box(g, x + 42, y + 20, 20, 18, "D", o.keyRight.isDown());
                box(g, x, y + 40, 30, 18, "LMB", o.keyAttack.isDown());
                box(g, x + 32, y + 40, 30, 18, "RMB", o.keyUse.isDown());
                box(g, x, y + 60, 62, 16, "ESPAÇO", o.keyJump.isDown());
            }
        }
    }

    private static void label(GuiGraphics g, int x, int y, String text) {
        box(g, x, y, 56, 14, text, false);
    }

    public static void box(GuiGraphics g, int x, int y, int w, int h, String text, boolean active) {
        int bg = active ? YELLOW : (TeagaClient.DATA[10] << 24) | 0x1E1E1E;
        panel(g, x, y, w, h, bg, AMBER);
        var font = Minecraft.getInstance().font;
        g.drawString(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2, active ? BLACK : WHITE, false);
    }

    /** Retangulo com borda fina e cantos levemente arredondados. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h, int bg, int border) {
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
        g.fill(x + 1, y, x + w - 1, y + 1, border);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, border);
        g.fill(x, y + 1, x + 1, y + h - 1, border);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, border);
    }
}
