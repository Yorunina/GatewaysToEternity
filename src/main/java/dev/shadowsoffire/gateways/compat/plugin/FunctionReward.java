package dev.shadowsoffire.gateways.compat.plugin;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.gate.Reward;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;


public record FunctionReward(Consumer<RewardFailureContext> consumer) implements Reward {
    public void generateLoot(ServerLevel level, GatewayEntity gate, Player summoner, Consumer<ItemStack> list) {
        consumer.accept(new RewardFailureContext(level, gate, summoner, list));
    }

    public void appendHoverText(Consumer<MutableComponent> list) {
    }
    public Codec<? extends Reward> getCodec() {
        return CODEC;
    }
    public record RewardFailureContext(ServerLevel level, GatewayEntity gate, Player summoner, Consumer<ItemStack> list) {}
}


