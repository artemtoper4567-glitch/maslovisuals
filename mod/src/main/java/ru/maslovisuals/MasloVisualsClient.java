package ru.maslovisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;

public class MasloVisualsClient implements ClientModInitializer {
    public static boolean chinaHat = true;
    public static boolean jumpCircles = true;
    public static boolean trails = true;
    public static boolean hitParticles = true;
    public static boolean hudWatermark = true;
    public static boolean hudCoords = true;

    private static boolean wasOnGround = true;

    @Override
    public void onInitializeClient() {
        KeyBinding openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.maslovisuals.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.maslovisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new MasloMenuScreen());
            }
            if (client.player == null || client.world == null) return;

            if (trails && (client.player.getVelocity().x != 0 || client.player.getVelocity().z != 0)) {
                client.world.addParticle(
                    ParticleTypes.HAPPY_VILLAGER,
                    client.player.getX(), client.player.getY() + 0.15, client.player.getZ(),
                    0, 0.01, 0
                );
            }
            if (chinaHat) {
                double y = client.player.getY() + client.player.getHeight() + 0.25;
                for (int i = 0; i < 6; i++) {
                    double angle = (client.world.getTime() * 0.18) + (Math.PI * 2 * i / 6.0);
                    client.world.addParticle(
                        ParticleTypes.END_ROD,
                        client.player.getX() + Math.cos(angle) * 0.42,
                        y,
                        client.player.getZ() + Math.sin(angle) * 0.42,
                        0, 0, 0
                    );
                }
            }
            boolean onGround = client.player.isOnGround();
            if (jumpCircles && wasOnGround && !onGround) {
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * 2 * i / 10.0;
                    client.world.addParticle(
                        ParticleTypes.HAPPY_VILLAGER,
                        client.player.getX() + Math.cos(a) * 0.55,
                        client.player.getY() + 0.05,
                        client.player.getZ() + Math.sin(a) * 0.55,
                        Math.cos(a) * 0.04, 0.01, Math.sin(a) * 0.04
                    );
                }
            }
            wasOnGround = onGround;
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            if (hudWatermark) {
                ctx.fill(8, 8, 114, 24, 0xEEFFFFFF);
                ctx.fill(8, 8, 12, 24, 0xFF16A34A);
                ctx.drawText(mc.textRenderer, "maslovisuals", 17, 12, 0xFF14532D, false);
            }
            if (hudCoords) {
                String pos = String.format("XYZ: %.0f / %.0f / %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                ctx.fill(8, 28, 140, 42, 0xDCF0FDF4);
                ctx.drawText(mc.textRenderer, pos, 14, 31, 0xFF15803D, false);
            }
        });
    }
}
