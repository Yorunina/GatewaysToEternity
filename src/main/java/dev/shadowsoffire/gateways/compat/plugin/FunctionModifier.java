package dev.shadowsoffire.gateways.compat.plugin;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.gateways.gate.WaveModifier;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

public record FunctionModifier(Consumer<LivingEntity> func) implements WaveModifier {
    public void apply(LivingEntity entity) {
        func.accept(entity);
    }

    public void appendHoverText(Consumer<MutableComponent> list) {}

    @Override
    public Codec<? extends WaveModifier> getCodec() {
        return null;
    }
}