package com.teaga.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class TeagaClient implements ClientModInitializer {
    public static final int FULLBRIGHT = 0, SPRINT = 1, NO_HURTCAM = 2, FPS = 3, CPS = 4,
            ZOOM = 5, FREELOOK = 6, KEYSTROKES = 7, TIME = 8;

    /** [mascara, lmb, rmb, x0, y0, x1, y1, x2, y2, hora, opacidade] */
    public static final int[] DATA = new int[11];

    public static KeyMapping zoomKey, freelookKey, editorKey;
    public static boolean freelooking;
    public static float freeYaw, freePitch;
    private static CameraType previousCamera;

    public static boolean on(int id) { return (DATA[0] & (1 << id)) != 0; }
    public static void refresh() { TeagaNative.snapshot(DATA); }

    @Override
    public void onInitializeClient() {
        TeagaNative.load();
        TeagaNative.init(FabricLoader.getInstance().getConfigDir().resolve("teaga_config.json").toString());
        refresh();

        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("teaga", "main"));
        zoomKey = key("zoom", GLFW.GLFW_KEY_C, category);
        freelookKey = key("freelook", GLFW.GLFW_KEY_LEFT_ALT, category);
        editorKey = key("editor", GLFW.GLFW_KEY_RIGHT_SHIFT, category);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("teaga", "hud"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.screen instanceof HudEditorScreen) return;
            refresh();
            Hud.draw(graphics);
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.teaga." + name, InputConstants.Type.KEYSYM, code, category));
    }

    private void tick(Minecraft mc) {
        while (editorKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new HudEditorScreen());
        }
        LocalPlayer player = mc.player;
        boolean wantsFreelook = player != null && on(FREELOOK) && mc.screen == null && freelookKey.isDown();
        if (wantsFreelook && !freelooking) {
            previousCamera = mc.options.getCameraType();
            freeYaw = player.getYRot();
            freePitch = player.getXRot();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!wantsFreelook && freelooking) {
            mc.options.setCameraType(previousCamera);
        }
        freelooking = wantsFreelook;

        if (player != null && on(SPRINT) && player.input.hasForwardImpulse() && !player.isShiftKeyDown()
                && !player.isUsingItem() && !player.horizontalCollision
                && player.getFoodData().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }
}
