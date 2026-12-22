package dev.shadowsoffire.gateways.compat.plugin;

import java.util.UUID;

import javax.annotation.Nullable;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.event.Extra;
import dev.shadowsoffire.gateways.Gateways;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.event.GateEvent;
import dev.shadowsoffire.gateways.gate.normal.NormalGateway;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;

public final class GatewayEventJS extends EventJS {
    private static final EventGroup GROUP = EventGroup.of("GatewayEvents");
    private static final EventHandler OPENED = event("opened");
    private static final EventHandler MOB_SPAWNED = event("mobSpawned");
    private static final EventHandler WAVE_START = event("waveStart");
    private static final EventHandler WAVE_END = event("waveEnd");
    private static final EventHandler COMPLETED = event("completed");
    private static final EventHandler FAILED = event("failed");
    private static final EventHandler INTERRUPTED = event("interrupted");
    private static final EventHandler CLOSED = event("closed");

    private static EventHandler event(String name) {
        return GROUP.server(name, () -> GatewayEventJS.class).extra(Extra.STRING);
    }

    static void register() {
        GROUP.register();
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener((GateEvent.Opened e) -> post(OPENED, e, null));
        bus.addListener((GateEvent.WaveEntitySpawned e) -> post(MOB_SPAWNED, e, null));
        bus.addListener((GateEvent.WaveStarted e) -> post(WAVE_START, e, null));
        bus.addListener((GateEvent.WaveEnd e) -> post(WAVE_END, e, null));
        bus.addListener((GateEvent.Completed e) -> post(COMPLETED, e, "completed"));
        bus.addListener((GateEvent.Failed e) -> post(FAILED, e, "failed"));
        bus.addListener((GateEvent.Interrupted e) -> post(INTERRUPTED, e, "interrupted"));
    }

    private static void post(EventHandler handler, GateEvent event, @Nullable String outcome) {
        GatewayEntity gate = event.getEntity();
        if (gate.level().isClientSide || !gate.isValid()) return;
        if (!handler.hasListeners() && (outcome == null || !CLOSED.hasListeners())) return;
        GatewayEventJS context = new GatewayEventJS(event, outcome);
        context.dispatch(handler);
        if (outcome != null) context.dispatch(CLOSED);
    }

    private void dispatch(EventHandler handler) {
        try {
            handler.post(this, getTrialId());
        } catch (Exception ex) {
            Gateways.LOGGER.error("Gateway event {} failed for {} ({})", handler, getTrialId(), getInstanceId(), ex);
        }
    }

    private final GatewayEntity gate;
    private final LivingEntity mob;
    private final String outcome;
    private final int waveNumber;

    private GatewayEventJS(GateEvent event, @Nullable String outcome) {
        this.gate = event.getEntity();
        this.mob = event instanceof GateEvent.WaveEntitySpawned spawned ? spawned.getWaveEntity() : null;
        this.outcome = outcome;
        int wave = gate.getWave() + 1;
        this.waveNumber = gate.getGateway() instanceof NormalGateway normal ? Math.min(wave, normal.getNumWaves()) : wave;
    }

    public GatewayEntity getGate() { return gate; }
    public ServerLevel getLevel() { return (ServerLevel) gate.level(); }
    public String getTrialId() { return gate.getTrialId(); }
    public UUID getInstanceId() { return gate.getUUID(); }
    public UUID getInitiatorId() { return gate.getInitiatorId(); }
    @Nullable public Player getInitiator() { return gate.getInitiator(); }
    public CompoundTag getData() { return gate.getTrialData(); }
    public int getWaveNumber() { return waveNumber; }
    @Nullable public LivingEntity getMob() { return mob; }
    @Nullable public String getOutcome() { return outcome; }
    @Nullable public String getReason() { return gate.getFailureReason() == null ? null : gate.getFailureReason().name(); }
}
