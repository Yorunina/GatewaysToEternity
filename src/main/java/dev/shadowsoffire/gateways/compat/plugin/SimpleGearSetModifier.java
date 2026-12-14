package dev.shadowsoffire.gateways.compat.plugin;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.gateways.gate.WaveModifier;
import dev.shadowsoffire.placebo.json.GearSet;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

public record SimpleGearSetModifier(GearSet set) implements WaveModifier {
    public void apply(LivingEntity entity) {
        this.set.apply(entity);
    }

    public void appendHoverText(Consumer<MutableComponent> list) {}

    @Override
    public Codec<? extends WaveModifier> getCodec() {
        return null;
    }
}