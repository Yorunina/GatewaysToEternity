package dev.shadowsoffire.gateways.client;

import java.util.Map;

import dev.shadowsoffire.gateways.Gateways;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

record TrialPalette(ResourceLocation base, ResourceLocation emission, int accent) {
    private static final Map<Integer, TrialPalette> COLORS = Map.of(
        ChatFormatting.GREEN.getColor(), new TrialPalette("emerald", 0x75bb82),
        ChatFormatting.AQUA.getColor(), new TrialPalette("jade", 0x79bfb8),
        ChatFormatting.LIGHT_PURPLE.getColor(), new TrialPalette("lavender", 0xd2b4e9),
        ChatFormatting.DARK_PURPLE.getColor(), new TrialPalette("void", 0x8571de),
        ChatFormatting.YELLOW.getColor(), new TrialPalette("amber", 0xe9bb67),
        ChatFormatting.RED.getColor(), new TrialPalette("crimson", 0xf28b96),
        ChatFormatting.DARK_RED.getColor(), new TrialPalette("cinder", 0xe47043));

    private TrialPalette(String key, int accent) {
        this(Gateways.loc("textures/entity/" + key + "_base.png"), Gateways.loc("textures/entity/" + key + "_emissive.png"), accent);
    }

    static TrialPalette of(int rgb) {
        return COLORS.getOrDefault(rgb & 0xffffff, COLORS.get(ChatFormatting.AQUA.getColor()));
    }

    static int accent(int rgb) {
        TrialPalette theme = COLORS.get(rgb & 0xffffff);
        return theme == null ? rgb : theme.accent();
    }
}