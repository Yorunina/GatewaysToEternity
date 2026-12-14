package dev.shadowsoffire.gateways.compat.plugin;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.gateways.gate.WaveEntity;
import dev.shadowsoffire.gateways.gate.WaveModifier;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Function;

public class FunctionWaveEntity implements WaveEntity {
    protected final Function<Level, Entity> factory;
    protected final List<WaveModifier> modifiers;
    protected final boolean finalizeSpawn;
    protected final int count;

    public FunctionWaveEntity(Function<Level, Entity> factory, List<WaveModifier> modifiers, boolean finalizeSpawn, int count) {
        this.factory = factory;
        this.modifiers = modifiers;
        this.finalizeSpawn = finalizeSpawn;
        this.count = count;
    }

    @Override
    public LivingEntity createEntity(Level level) {
        Entity ent = this.factory.apply(level);
        if (ent instanceof LivingEntity living) {
            this.modifiers.forEach(m -> m.apply(living));
            return living;
        }
        return null;
    }

    @Override
    public MutableComponent getDescription() {
        return null;
    }

    @Override
    public boolean shouldFinalizeSpawn() {
        return this.finalizeSpawn;
    }

    @Override
    public int getCount() {
        return this.count;
    }

    @Override
    public Codec<? extends WaveEntity> getCodec() {
        return null;
    }
}