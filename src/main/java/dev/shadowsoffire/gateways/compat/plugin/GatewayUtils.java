package dev.shadowsoffire.gateways.compat.plugin;

import dev.shadowsoffire.gateways.gate.WaveEntity.StandardWaveEntity;
import dev.shadowsoffire.gateways.gate.WaveModifier;
import dev.shadowsoffire.gateways.gate.WaveModifier.AttributeModifier;
import dev.shadowsoffire.gateways.gate.WaveModifier.EffectModifier;
import dev.shadowsoffire.placebo.json.ChancedEffectInstance;
import dev.shadowsoffire.placebo.json.GearSet;
import dev.shadowsoffire.placebo.json.RandomAttributeModifier;
import dev.shadowsoffire.placebo.json.WeightedItemStack;
import dev.shadowsoffire.placebo.util.StepFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.random.Weight;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class GatewayUtils {

    /**
     * Builds a standard wave entity.
     *
     * @param type          The entity type.
     * @param desc          The entity description.
     * @param tag           The entity tag.
     * @param modifiers     The wave modifiers.
     * @param finalizeSpawn Whether to finalize the spawn.
     * @param count         The entity count.
     * @return The built standard wave entity.
     */
    public static StandardWaveEntity buildStandardWaveEntity(EntityType<?> type, @Nullable String desc, @Nullable CompoundTag tag, List<WaveModifier> modifiers, boolean finalizeSpawn, int count) {
        return new StandardWaveEntity(type, Optional.ofNullable(desc), Optional.ofNullable(tag), modifiers, finalizeSpawn, count);
    }

    public static AttributeModifier buildAttributeModifier(Attribute attribute, Operation op, float value) {
        return new AttributeModifier(new RandomAttributeModifier(attribute, op, new StepFunction(value, 1, 0.0F)));
    }

    public static AttributeModifier buildStepAttributeModifier(Attribute attribute, Operation op, float value, int steps, float step) {
        return new AttributeModifier(new RandomAttributeModifier(attribute, op, new StepFunction(value, steps, step)));
    }

    public static EffectModifier buildEffectModifier(float chance, MobEffect effect, int amplifier, boolean ambient, boolean visible) {
        return new EffectModifier(new ChancedEffectInstance(chance, effect, new StepFunction(amplifier, 1, 0.0F), ambient, visible));
    }

    public static EffectModifier buildStepEffectModifier(float chance, MobEffect effect, int amplifier, int steps, float step, boolean ambient, boolean visible) {
        return new EffectModifier(new ChancedEffectInstance(chance, effect, new StepFunction(amplifier, steps, step), ambient, visible));
    }

    public static WeightedItemStack buildWeightedItemStack(ItemStack stack, int weight, float dropChance) {
        return new WeightedItemStack(stack, Weight.of(weight), dropChance);
    }

    public static SimpleGearSetModifier buildSimpleGearSetEffectModifier(int weight,
                                                            float quality,
                                                            List<WeightedItemStack> mainhands,
                                                            List<WeightedItemStack> offhands,
                                                            List<WeightedItemStack> boots,
                                                            List<WeightedItemStack> leggings,
                                                            List<WeightedItemStack> chestplates,
                                                            List<WeightedItemStack> helmets
    ) {
        return new SimpleGearSetModifier(new GearSet(weight, quality, mainhands, offhands, boots, leggings, chestplates, helmets, List.of()));
    }
}
