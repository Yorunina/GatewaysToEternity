package dev.shadowsoffire.gateways.compat.plugin;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.entity.GatewayEntity.FailureReason;
import dev.shadowsoffire.gateways.gate.Failure;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

public record FunctionFailure(Consumer<FunctionFailureContext> consumer) implements Failure {
    public void onFailure(ServerLevel level, GatewayEntity gate, Player summoner, FailureReason reason) {
        consumer.accept(new FunctionFailureContext(level, gate, summoner, reason));
    }
    public Codec<? extends Failure> getCodec() {
        return CODEC;
    }
    public void appendHoverText(Consumer<MutableComponent> list) {
    }

    public record FunctionFailureContext(ServerLevel level, GatewayEntity gate, Player summoner, FailureReason reason) {}
}


