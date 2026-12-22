package dev.shadowsoffire.gateways.entity;

import dev.shadowsoffire.gateways.GatewayObjects;
import dev.shadowsoffire.gateways.gate.*;
import dev.shadowsoffire.gateways.gate.normal.NormalGateway;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class NormalGatewayEntity extends GatewayEntity {
    public NormalGatewayEntity(Level level, Player placer, NormalGateway gate) {
        super(GatewayObjects.NORMAL_GATEWAY.get(), level, placer, gate);
        this.summonerId = placer.getUUID();
        this.gate = gate;
        this.setCustomName(Component.translatable(gate.getGatewayId().toString().replace(':', '.')).withStyle(Style.EMPTY.withColor(gate.color())));
        this.bossEvent = this.createBossEvent();
        this.refreshDimensions();
    }

    public NormalGatewayEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public boolean isLastWave() {
        return this.getWave() >= this.getGateway().getNumWaves();
    }

    @Override
    public Wave getCurrentWave() {
        return this.getGateway().getWave(Math.min(this.getGateway().getNumWaves() - 1, this.getWave()));
    }

    @Override
    protected boolean canStartNextWave() {
        return !this.isLastWave() && super.canStartNextWave();
    }

    @Override
    public boolean isCompleted() {
        return this.undroppedItems.isEmpty() && this.isLastWave();
    }

    @Override
    protected void completeWave() {
        Player player = this.summonerOrClosest();
        this.undroppedItems.addAll(this.getCurrentWave().spawnRewards((ServerLevel) this.level(), this, player));
    }

    @Override
    protected void completeGateway() {
        super.completeGateway();
        Player player = this.summonerOrClosest();
        this.getGateway().rewards().forEach(r -> {
            r.generateLoot((ServerLevel) this.level(), this, player, this::spawnCompletionItem);
        });
    }

    @Override
    public NormalGateway getGateway() {
        return (NormalGateway) super.getGateway();
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buf) {
        NormalGateway gateway = this.getGateway();
        if (gateway == null) {
            buf.writeBoolean(false);
            return;
        }
        buf.writeBoolean(true);
        buf.writeFloat(gateway.size().getScale());
        buf.writeInt(gateway.color().getValue());

        ListTag waveListNbt = new ListTag();
        gateway.waves().forEach(wave -> {
            CompoundTag waveNbt = new CompoundTag();
            int maxEnemies = wave.entities().stream().mapToInt(WaveEntity::getCount).sum();
            waveNbt.putInt("maxEnemies", maxEnemies);
            waveNbt.putInt("setupTime", wave.setupTime());
            waveNbt.putInt("maxWaveTime", wave.maxWaveTime());
            waveListNbt.add(waveNbt);
        });
        CompoundTag waveNbt = new CompoundTag();
        waveNbt.put("waves", waveListNbt);
        buf.writeNbt(waveNbt);
        buf.writeJsonWithCodec(BossEventSettings.CODEC, gateway.bossSettings());
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buf) {
        boolean isValid = buf.readBoolean();
        if (!isValid) {
            this.gate = null;
            return;
        }
        Gateway.Size size = Gateway.findSizeByScale(buf.readFloat());
        TextColor color = TextColor.fromRgb(buf.readInt());
        CompoundTag waveNbt = buf.readNbt();
        ListTag waveListNbt = waveNbt.getList("waves", 10);
        List<Wave> waves = waveListNbt.stream().map(pTag -> {
            CompoundTag pWaveNbt = (CompoundTag) pTag;
            int maxEnemies = pWaveNbt.getInt("maxEnemies");
            int setupTime = pWaveNbt.getInt("setupTime");
            int maxWaveTime = pWaveNbt.getInt("maxWaveTime");
            List<WaveEntity> waveEntities = List.of(new WaveEntity.StandardWaveEntity(EntityType.ZOMBIE, Optional.of(""), Optional.of(new CompoundTag()), List.of(), true, maxEnemies));
            return new Wave(waveEntities, List.of(), List.of(), maxWaveTime, setupTime);
        }).toList();
        BossEventSettings settings = buf.isReadable() ? buf.readJsonWithCodec(BossEventSettings.CODEC) : BossEventSettings.DEFAULT;
        this.gate = new NormalGateway(size, color, waves, List.of(), List.of(), SpawnAlgorithms.OPEN_FIELD, GateRules.DEFAULT, settings);
        this.refreshDimensions();
    }

}
