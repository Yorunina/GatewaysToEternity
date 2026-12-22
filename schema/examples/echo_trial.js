const EchoTrial = 'example:echo'

ItemEvents.rightClicked('minecraft:amethyst_shard', event => {
    let player = event.player
    let result = GatewayBuilder.create(EchoTrial)
        .name('回声试炼')
        .color(Color.AQUA)
        .dome(16)
        .data({source: 'amethyst', wavesCleared: 0})
        .limit(EchoTrial, 1200)
        .prepare(60)
        .wave(wave => wave.mob('minecraft:husk', 2))
        .wave(wave => wave.mob('minecraft:husk', 2))
        .open(player, player.x, player.y, player.z + 8)
    if (result != 'SUCCESS') player.tell(String(result))
})

GatewayEvents.waveEnd(EchoTrial, event => {
    event.data.putInt('wavesCleared', event.waveNumber)
})

GatewayEvents.completed(EchoTrial, event => {
    let player = event.initiator
    if (player) player.tell('回声试炼通过，共清除 ' + event.data.getInt('wavesCleared') + ' 波')
})
