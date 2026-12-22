package dev.shadowsoffire.gateways.client;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.systems.RenderSystem;

import dev.shadowsoffire.gateways.entity.EndlessGatewayEntity;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.entity.NormalGatewayEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;

final class TrialHud {
    private static final Map<String, ResourceLocation> TEXTURES = new WeakHashMap<>();

    static void clearTextures() {
        TEXTURES.clear();
    }

    private static ResourceLocation texture(String path) {
        if (path == null || path.isEmpty()) return GatewaysClient.BARS;
        return TEXTURES.computeIfAbsent(path, key -> {
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (id == null || !id.getPath().endsWith(".png")) return GatewaysClient.BARS;
            return Minecraft.getInstance().getResourceManager().getResource(id).isPresent() ? id : GatewaysClient.BARS;
        });
    }

    static void draw(GatewayEntity gate, GuiGraphics gfx, int x, int y, boolean world) {
        boolean active = gate.isWaveActive();
        int ticks = gate.getTicksActive();
        int wave = gate.getWave();
        int enemies = gate.getActiveEnemies();
        int duration = active ? gate.getMaxWaveTime() : gate.getSetupTime();
        String time = StringUtil.formatTickDuration(Math.max(0, duration - ticks));
        float timer = TrialMeter.time(ticks, duration, active);
        float left;
        int waves = 0;
        String status = I18n.get("boss.gateways.starting", wave + 1, time);
        String title = gate.getName().getString();
        if (gate instanceof NormalGatewayEntity normal) {
            waves = normal.getGateway().getNumWaves();
            int max = active && wave < waves ? normal.getCurrentWave().entities().stream().mapToInt(e -> e.getCount()).sum() : 0;
            left = TrialMeter.left(wave, waves, enemies, max);
            if (active) status = I18n.get("boss.gateways.wave", wave + 1, waves, time, enemies);
            if (normal.isLastWave()) {
                status = I18n.get("boss.gateways.done");
                timer = 0;
            }
        } else {
            EndlessGatewayEntity endless = (EndlessGatewayEntity) gate;
            int max = Math.max(0, endless.getMaxEnemies());
            left = active ? TrialMeter.left(0, 1, enemies, max) : timer;
            if (active) {
                title += "   " + I18n.get("boss.gateways.endless.top", wave + 1, "∞", time);
                status = I18n.get("boss.gateways.endless.bot", enemies, max, endless.getModifiersApplied());
            } else status += "  " + I18n.get("boss.gateways.endless.incoming", max);
        }
        ResourceLocation bars = texture(gate.getGateway().bossSettings().texture());
        int rgb = gate.getGateway().color().getValue();
        int main = TrialMeter.width(left);
        int clock = TrialMeter.width(timer);
        boolean warning = active && timer <= .2F;
        label(gfx, title, x + 91, y - 9, 0xffdf96, world);
        label(gfx, status, x + 91, y + 15, warning ? 0xff9682 : 0xfff4d6, world);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        slice(gfx, bars, x - 20, y - 2, 0, 0, 222, 17);
        slice(gfx, bars, x - 20, y + 25, 0, 34, 222, 11);
        tint(TrialPalette.accent(rgb));
        slice(gfx, bars, x, y + 4, 0, 22, main, 5);
        tint(warning ? 0xff4536 : active ? 0xffc76c : 0x92eaff);
        slice(gfx, bars, x, y + 29, 0, 30, clock, 3);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        slice(gfx, bars, x, y + 4, 0, 28, main, 2);
        int end = (gate.tickCount * 2) % 240;
        int start = Math.max(0, end - 16);
        slice(gfx, bars, x + start, y + 4, 16 + start - end, 50, Math.min(end, main) - start, 5);
        for (int i = 1; i < waves && waves <= 18; i++) {
            slice(gfx, bars, x + Math.round(182F * i / waves) - 3, y + 2, 22, 49, 7, 9);
        }
        RenderSystem.disableBlend();
    }

    private static void label(GuiGraphics gfx, String text, int cx, int y, int color, boolean world) {
        Font font = Minecraft.getInstance().font;
        Component label = Component.literal(text).withStyle(Style.EMPTY.withColor(color));
        int x = cx - font.width(label) / 2;
        if (world) GatewaysClient.drawReversedDropShadow(gfx, font, label, x, y);
        else gfx.drawString(font, label, x, y, color, true);
    }

    private static void tint(int rgb) {
        RenderSystem.setShaderColor((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1);
    }

    private static void slice(GuiGraphics gfx, ResourceLocation bars, int x, int y, int u, int v, int w, int h) {
        if (w > 0) gfx.blit(bars, x, y, u, v, w, h, 256, 64);
    }
}
