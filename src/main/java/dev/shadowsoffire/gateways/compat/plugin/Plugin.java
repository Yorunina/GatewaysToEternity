package dev.shadowsoffire.gateways.compat.plugin;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.shadowsoffire.gateways.entity.EndlessGatewayEntity;
import dev.shadowsoffire.gateways.entity.NormalGatewayEntity;
import dev.shadowsoffire.gateways.gate.*;
import dev.shadowsoffire.gateways.gate.endless.EndlessGateway;
import dev.shadowsoffire.gateways.gate.endless.EndlessModifier;
import dev.shadowsoffire.gateways.gate.normal.NormalGateway;

public class Plugin extends KubeJSPlugin {

    @Override
    public void registerEvents() {
        GatewayEventJS.register();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("GatewayBuilder", GatewayBuilder.class);
        event.add("GatewayManager", GatewayManager.class);
        event.add("GatewayNormal", NormalGateway.class);
        event.add("GatewayWaveModifier", WaveModifier.class);
        event.add("GatewayEndless", EndlessGateway.class);
        event.add("GatewayEndlessModifier", EndlessModifier.class);
        event.add("GatewayFunctionFailure", FunctionFailure.class);
        event.add("GatewayFunctionModifier", FunctionModifier.class);
        event.add("GatewayFunctionReward", FunctionReward.class);
        event.add("GatewayFunctionWaveEntity", FunctionWaveEntity.class);

        event.add("GatewayWave", Wave.class);
        event.add("GatewayUtils", GatewayUtils.class);

        event.add("GatewayRules", GateRules.class);
        event.add("GatewayStackReward", Reward.StackReward.class);
        event.add("GatewayStackListReward", Reward.StackListReward.class);
        event.add("GatewayXpReward", Reward.XpReward.class);
        event.add("GatewayCommandReward", Reward.CommandReward.class);
        event.add("GatewayEntityLootReward", Reward.EntityLootReward.class);
        event.add("GatewayLootTableReward", Reward.LootTableReward.class);
        event.add("GatewayChancedReward", Reward.ChancedReward.class);

        event.add("GatewaySize", Gateway.Size.class);

        event.add("GatewaySpawnAlgorithm", SpawnAlgorithms.class);
        event.add("GatewayBossEventSettings", BossEventSettings.class);
        event.add("GatewayBossEventSettingsMode", BossEventSettings.Mode.class);

        event.add("NormalGatewayEntity", NormalGatewayEntity.class);
        event.add("EndlessGatewayEntity", EndlessGatewayEntity.class);
    }
}
