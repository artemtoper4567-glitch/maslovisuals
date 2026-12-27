package ru.maslovisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class MasloMenuScreen extends Screen {
    private static class GreenButton {
        final int x;
        final int y;
        final int w;
        final int h;
        final String label;
        final Runnable action;

        GreenButton(int x, int y, int w, int h, String label, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
            this.action = action;
        }

        boolean hit(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private int activeTab = 0;
    private final String[] tabs = {"Персонаж", "Эффекты", "Интерфейс", "Аккаунты"};
    private final List<GreenButton> buttons = new ArrayList<>();
    private TextFieldWidget nickField;
    private String draftNick = "";

    public MasloMenuScreen() {
        super(Text.literal("maslovisuals"));
    }

    @Override
    protected void init() {
        clearChildren();
        buttons.clear();
        AccountManager.ensureCurrentSaved();

        int panelW = 390;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;
        int colX = left + 16;
        int colW = 228;

        int tabW = 54;
        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            String shortTitle = i == 2 ? "HUD" : tabs[i];
            buttons.add(new GreenButton(
                colX + i * (tabW + 4),
                top + 16,
                tabW,
                20,
                shortTitle,
                () -> {
                    activeTab = idx;
                    init();
                }
            ));
        }

        int y = top + 48;
        if (activeTab == 0) {
            nickField = null;
            buttons.add(new GreenButton(colX, y, colW, 24, toggle("China Hat", MasloVisualsClient.chinaHat), () -> {
                MasloVisualsClient.chinaHat = !MasloVisualsClient.chinaHat;
                init();
            }));
            buttons.add(new GreenButton(colX, y + 32, colW, 24, toggle("Trails", MasloVisualsClient.trails), () -> {
                MasloVisualsClient.trails = !MasloVisualsClient.trails;
                init();
            }));
        } else if (activeTab == 1) {
            nickField = null;
            buttons.add(new GreenButton(colX, y, colW, 24, toggle("Jump Circles", MasloVisualsClient.jumpCircles), () -> {
                MasloVisualsClient.jumpCircles = !MasloVisualsClient.jumpCircles;
                init();
            }));
            buttons.add(new GreenButton(colX, y + 32, colW, 24, toggle("Hit Particles", MasloVisualsClient.hitParticles), () -> {
                MasloVisualsClient.hitParticles = !MasloVisualsClient.hitParticles;
                init();
            }));
        } else if (activeTab == 2) {
            nickField = null;
            buttons.add(new GreenButton(colX, y, colW, 24, toggle("Watermark", MasloVisualsClient.hudWatermark), () -> {
                MasloVisualsClient.hudWatermark = !MasloVisualsClient.hudWatermark;
                init();
            }));
            buttons.add(new GreenButton(colX, y + 32, colW, 24, toggle("Координаты", MasloVisualsClient.hudCoords), () -> {
                MasloVisualsClient.hudCoords = !MasloVisualsClient.hudCoords;
                init();
            }));
        } else {
            nickField = new TextFieldWidget(textRenderer, colX, y, colW, 20, Text.literal("Ник"));
            nickField.setMaxLength(16);
            nickField.setText(draftNick);
            nickField.setChangedListener(val -> draftNick = val);
            addDrawableChild(nickField);

            buttons.add(new GreenButton(colX, y + 26, 111, 22, "Создать и войти", () -> {
                AccountManager.addAndSwitch(draftNick);
                draftNick = "";
                init();
            }));
            buttons.add(new GreenButton(colX + 117, y + 26, 111, 22, "Случайный ник", () -> {
                String generated = AccountManager.createRandomNick();
                AccountManager.addAndSwitch(generated);
                draftNick = "";
                init();
            }));

            String activeNick = MinecraftClient.getInstance().getSession().getUsername();
            int listY = y + 56;
            int shown = Math.min(4, AccountManager.ACCOUNTS.size());
            for (int i = 0; i < shown; i++) {
                String acc = AccountManager.ACCOUNTS.get(i);
                String caption = acc.equals(activeNick) ? "● " + acc : acc;
                buttons.add(new GreenButton(colX, listY + i * 24, colW, 20, caption, () -> {
                    AccountManager.switchTo(acc);
                    init();
                }));
            }
        }
    }

    private String toggle(String name, boolean state) {
        return name + ": " + (state ? "ВКЛ" : "ВЫКЛ");
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (GreenButton b : buttons) {
                if (b.hit(mouseX, mouseY)) {
                    b.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int panelW = 390;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        ctx.fill(left, top, left + panelW, top + panelH, 0xF5F0FDF4);
        ctx.fill(left, top, left + panelW, top + 4, 0xFF16A34A);

        for (GreenButton b : buttons) {
            boolean hovered = b.hit(mouseX, mouseY);
            int border = hovered ? 0xFF14532D : 0xFF16A34A;
            int bg = hovered ? 0xFFDCFCE7 : 0xFFFFFFFF;
            ctx.fill(b.x - 1, b.y - 1, b.x + b.w + 1, b.y + b.h + 1, border);
            ctx.fill(b.x, b.y, b.x + b.w, b.y + b.h, bg);
            ctx.drawCenteredTextWithShadow(textRenderer, b.label, b.x + b.w / 2, b.y + (b.h - 8) / 2, 0xFF15803D);
        }

        int oilX = left + 318;
        int oilY = top + 42;
        ctx.fill(left + 258, top + 16, left + 259, top + panelH - 16, 0xFFBBF7D0);
        ctx.fill(oilX - 14, oilY, oilX + 14, oilY + 14, 0xFF14532D);
        ctx.fill(oilX - 10, oilY + 14, oilX + 10, oilY + 26, 0xFFDCFCE7);
        ctx.fill(oilX - 34, oilY + 26, oilX + 34, oilY + 114, 0xFF15803D);
        ctx.fill(oilX - 30, oilY + 30, oilX + 30, oilY + 110, 0xFFFFFFFF);
        ctx.fill(oilX - 28, oilY + 58, oilX + 28, oilY + 108, 0xFF22C55E);
        ctx.fill(oilX - 14, oilY + 68, oilX + 14, oilY + 92, 0xFFFFFFFF);
        ctx.fill(oilX - 4, oilY + 74, oilX + 4, oilY + 86, 0xFF16A34A);
        ctx.drawCenteredTextWithShadow(textRenderer, "maslovisuals", oilX, oilY + 124, 0xFF14532D);

        String active = MinecraftClient.getInstance().getSession().getUsername();
        ctx.drawCenteredTextWithShadow(textRenderer, active, oilX, oilY + 140, 0xFF15803D);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
