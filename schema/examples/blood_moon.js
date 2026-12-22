const BloodMoonTrial = 'example:blood_moon'

ItemEvents.rightClicked('minecraft:echo_shard', event => {
    let player = event.player
    let pos = player.blockPosition().offset(0, 0, 8)
    let result = GatewayBuilder.create(BloodMoonTrial)
        .name('血月入侵')
        .color(Color.DARK_RED)
        .dome(32)
        .wave(wave => {
            wave.mob('minecraft:zombie', 5)
            wave.mob('minecraft:skeleton', 3)
            wave.duration(1200)
            wave.prepare(200)
        })
        .reward('minecraft:diamond', 3)
        .open(player, pos)
    if (result != 'SUCCESS') player.tell(String(result))
})
