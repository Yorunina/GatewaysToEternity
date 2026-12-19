package dev.shadowsoffire.gateways.client;

import java.util.List;


import dev.shadowsoffire.attributeslib.api.AttributeHelper;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.gate.Failure;
import dev.shadowsoffire.gateways.gate.Reward;
import dev.shadowsoffire.gateways.gate.Wave;
import dev.shadowsoffire.gateways.gate.WaveEntity;
import dev.shadowsoffire.gateways.gate.WaveModifier;
import dev.shadowsoffire.gateways.gate.endless.EndlessGateway;
import dev.shadowsoffire.gateways.gate.endless.EndlessModifier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Client code specific to {@link NormalGateway}
 */
public class EndlessGateClient {

    public static final ResourceLocation BARS = GatewaysClient.BARS;

    public static void appendPearlTooltip(EndlessGateway gate, Level level, List<Component> tooltips, TooltipFlag flag) {
        MutableComponent comp;

        Wave wave = gate.baseWave();
        comp = Component.translatable("tooltip.gateways.endless.base_wave").withStyle(ChatFormatting.GRAY);
        tooltips.add(comp);

        comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.entities").withStyle(Style.EMPTY.withColor(0x87CEEB)));
        tooltips.add(comp);

        for (WaveEntity entity : wave.entities()) {
            comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.dot", entity.getDescription()).withStyle(Style.EMPTY.withColor(0x87CEEB)));
            tooltips.add(comp);
        }

        if (!wave.modifiers().isEmpty()) {
            comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.modifiers").withStyle(ChatFormatting.RED));
            tooltips.add(comp);
            for (WaveModifier modif : wave.modifiers()) {
                modif.appendHoverText(c -> {
                    tooltips.add(AttributeHelper.list().append(Component.translatable("tooltip.gateways.dot", c.withStyle(ChatFormatting.RED)).withStyle(ChatFormatting.RED)));
                });
            }
        }

        comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.rewards").withStyle(ChatFormatting.GOLD));
        tooltips.add(comp);
        for (Reward r : wave.rewards()) {
            r.appendHoverText(c -> {
                tooltips.add(AttributeHelper.list().append(Component.translatable("tooltip.gateways.dot", c).withStyle(ChatFormatting.GOLD)));
            });
        }

        int modifIdx = Math.floorMod(GatewaysClient.scrollIdx, gate.modifiers().size());
        EndlessModifier modif = gate.modifiers().get(modifIdx);

        if (Screen.hasShiftDown()) {
            comp = Component.translatable("tooltip.gateways.endless.modifier", modifIdx + 1, gate.modifiers().size()).withStyle(ChatFormatting.LIGHT_PURPLE);
            comp.append(CommonComponents.SPACE);
            comp.append(Component.translatable("tooltip.gateways.scroll").withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withUnderlined(false)));
            tooltips.add(comp);

            comp = AttributeHelper.list().append(modif.appMode().getDescription().withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltips.add(comp);

            if (modif.waveTime() != 0) {
                String value = modif.waveTime() > 0 ? "+" + modif.waveTime() : String.valueOf(modif.waveTime());
                comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.endless.wave_time", value).withStyle(ChatFormatting.LIGHT_PURPLE));
                tooltips.add(comp);
            }

            if (modif.setupTime() != 0) {
                String value = modif.setupTime() > 0 ? "+" + modif.setupTime() : String.valueOf(modif.setupTime());
                comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.endless.setup_time", value).withStyle(ChatFormatting.LIGHT_PURPLE));
                tooltips.add(comp);
            }

            if (!modif.entities().isEmpty()) {
                comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.entities").withStyle(Style.EMPTY.withColor(0x87CEEB)));
                tooltips.add(comp);
                for (WaveEntity entity : modif.entities()) {
                    comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.dot", entity.getDescription()).withStyle(Style.EMPTY.withColor(0x87CEEB)));
                    tooltips.add(comp);
                }
            }

            if (!modif.modifiers().isEmpty()) {
                comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.modifiers").withStyle(ChatFormatting.RED));
                tooltips.add(comp);
                for (WaveModifier waveModif : modif.modifiers()) {
                    waveModif.appendHoverText(c -> {
                        tooltips.add(AttributeHelper.list().append(Component.translatable("tooltip.gateways.dot", c.withStyle(ChatFormatting.RED)).withStyle(ChatFormatting.RED)));
                    });
                }
            }

            if (!modif.rewards().isEmpty()) {
                comp = AttributeHelper.list().append(Component.translatable("tooltip.gateways.rewards").withStyle(ChatFormatting.GOLD));
                tooltips.add(comp);
                for (Reward r : modif.rewards()) {
                    r.appendHoverText(c -> {
                        tooltips.add(AttributeHelper.list().append(Component.translatable("tooltip.gateways.dot", c).withStyle(ChatFormatting.GOLD)));
                    });
                }
            }
        }
        else {
            comp = Component.translatable("tooltip.gateways.endless.num_modif" + (gate.modifiers().size() == 1 ? "" : "s"), gate.modifiers().size()).withStyle(ChatFormatting.LIGHT_PURPLE);
            comp.append(CommonComponents.SPACE);
            comp.append(Component.translatable("tooltip.gateways.shift").withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY)));
            tooltips.add(comp);
        }

        List<Failure> failures = gate.failures();
        if (!failures.isEmpty()) {
            if (Screen.hasControlDown()) {
                comp = Component.translatable("tooltip.gateways.failures").withStyle(Style.EMPTY.withColor(ChatFormatting.RED));
                tooltips.add(comp);
                for (Failure f : failures) {
                    f.appendHoverText(c -> {
                        tooltips.add(AttributeHelper.list().append(c.withStyle(Style.EMPTY.withColor(ChatFormatting.RED))));
                    });
                }
            }
            else {
                comp = Component.translatable("tooltip.gateways.num_failure" + (failures.size() == 1 ? "" : "s"), failures.size()).withStyle(Style.EMPTY.withColor(ChatFormatting.RED));
                comp.append(CommonComponents.SPACE);
                comp.append(Component.translatable("tooltip.gateways.ctrl").withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY)));
                tooltips.add(comp);
            }
        }

        List<MutableComponent> deviations = gate.rules().buildDeviations();
        if (!deviations.isEmpty()) {
            if (Screen.hasAltDown()) {
                comp = Component.translatable("tooltip.gateways.rules", deviations.size()).withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GREEN));
                tooltips.add(comp);
                deviations.forEach(c -> {
                    tooltips.add(AttributeHelper.list().append(c.withStyle(ChatFormatting.DARK_GREEN)));
                });
            }
            else {
                comp = Component.translatable("tooltip.gateways.num_rule" + (deviations.size() == 1 ? "" : "s"), deviations.size()).withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GREEN));
                comp.append(CommonComponents.SPACE);
                comp.append(Component.translatable("tooltip.gateways.alt").withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY)));
                tooltips.add(comp);
            }
        }
    }

    public static void renderBossBar(GatewayEntity gateEntity, Object guiGfx, int x, int y, boolean isInWorld) {
        TrialHud.draw(gateEntity, (GuiGraphics) guiGfx, x, y, isInWorld);
    }
}
