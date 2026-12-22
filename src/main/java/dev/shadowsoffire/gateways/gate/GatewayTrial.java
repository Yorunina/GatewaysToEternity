package dev.shadowsoffire.gateways.gate;

import dev.shadowsoffire.gateways.entity.GatewayEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class GatewayTrial {
    private final ResourceLocation id;
    private Component name;
    private CompoundTag data = new CompoundTag();
    private String key = "";
    private int cooldownTicks;

    GatewayTrial(String id) {
        this.id = id == null || id.isBlank() ? null : ResourceLocation.tryParse(id);
    }

    public GatewayTrial name(Component name) {
        this.name = name;
        return this;
    }

    public GatewayTrial data(CompoundTag data) {
        this.data = data.copy();
        return this;
    }

    public GatewayTrial limit(String key, int cooldownTicks) {
        this.key = key;
        this.cooldownTicks = cooldownTicks;
        return this;
    }

    public String tryOpen(Level level, Player player, Gateway gate, double x, double y, double z) {
        if (id == null || id.getPath().isEmpty()) return "INVALID_TRIAL_ID";
        return GatewayManager.open(level, player, gate, x, y, z, key, cooldownTicks, this);
    }

    void apply(GatewayEntity gate) {
        gate.setTrial(id.toString(), data.copy());
        if (name != null) gate.setCustomName(name.copy());
    }
}
