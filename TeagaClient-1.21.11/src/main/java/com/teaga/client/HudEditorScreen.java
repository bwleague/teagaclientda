package com.teaga.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private static final String[] NAMES = {"Fullbright", "Toggle Sprint", "No Hurtcam", "FPS", "CPS",
            "Zoom", "Freelook", "Keystrokes", "Time Changer"};
    private static final int BW = 120, BH = 18;
    private int dragging = -1, offsetX, offsetY;

    public HudEditorScreen() { super(Component.literal("Teaga Client")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x80121212);
    }

    /** 9 modulos + 2 opcoes, em duas colunas centralizadas. */
    private int bx(int i) { return width / 2 - BW - 3 + (i % 2) * (BW + 6); }
    private int by(int i) { return height / 2 - 60 + (i / 2) * (BH + 4); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        TeagaClient.refresh();
        g.drawCenteredString(font, "TEAGA CLIENT", width / 2, height / 2 - 76, Hud.YELLOW);
        for (int i = 0; i < NAMES.length; i++) {
            Hud.box(g, bx(i), by(i), BW, BH, NAMES[i], TeagaClient.on(i));
        }
        int hour = TeagaClient.DATA[9];
        Hud.box(g, bx(9), by(9), BW, BH, "Hora: " + (hour == 6000 ? "Dia" : hour == 12500 ? "Pôr do sol" : "Noite"), false);
        Hud.box(g, bx(10), by(10), BW, BH, "Opacidade: " + TeagaClient.DATA[10] * 100 / 255 + "%", false);
        Hud.draw(g);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return false;
        double mx = event.x(), my = event.y();
        for (int e = 2; e >= 0; e--) {
            if (Hud.visible(e) && inside(mx, my, Hud.x(e), Hud.y(e), Hud.w(e), Hud.h(e))) {
                dragging = e;
                offsetX = (int) mx - Hud.x(e);
                offsetY = (int) my - Hud.y(e);
                return true;
            }
        }
        for (int i = 0; i < 11; i++) {
            if (inside(mx, my, bx(i), by(i), BW, BH)) {
                if (i < 9) TeagaNative.toggle(i);
                else if (i == 9) TeagaNative.cycleTime();
                else TeagaNative.cycleOpacity();
                TeagaClient.refresh();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging < 0) return false;
        TeagaNative.move(dragging, (int) event.x() - offsetX, (int) event.y() - offsetY,
                width - Hud.w(dragging), height - Hud.h(dragging));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging >= 0) TeagaNative.save();
        dragging = -1;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (TeagaClient.editorKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() { TeagaNative.save(); }
}
