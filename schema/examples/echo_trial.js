const EchoTrial = 'example:echo'

ItemEvents.rightClicked('minecraft:amethyst_shard', event => {
    let player = event.player
    let wave = new GatewayWave([
        GatewayUtils.buildStandardWaveEntity('minecraft:husk', '', null, [], true, 2)
    ], [], [], 1200, 60)
    let gateway = new GatewayNormal(GatewaySize.MEDIUM, Color.AQUA, [wave, wave], [], [],
        GatewaySpawnAlgorithm.OPEN_FIELD,
        new GatewayRules(8, 32, true, true, false, true, false, 0, 32, 0),
        new GatewayBossEventSettings(GatewayBossEventSettingsMode.BOSS_BAR, false, 'dome', 16, -1))

    let result = GatewayManager.trial(EchoTrial)
        .name(Text.of('回声试炼'))
        .data({source: 'amethyst', wavesCleared: 0})
        .limit(EchoTrial, 1200)
        .tryOpen(player.level, player, gateway, player.x, player.y, player.z + 8)
    if (result != 'SUCCESS') player.tell(String(result))
})

GatewayEvents.waveEnd(EchoTrial, event => {
    event.data.putInt('wavesCleared', event.waveNumber)
})

GatewayEvents.completed(EchoTrial, event => {
    let player = event.initiator
    if (player) player.tell('回声试炼通过，共清除 ' + event.data.getInt('wavesCleared') + ' 波')
})
