ServerEvents.recipes(() => {
    function check(value, message) {
        if (!value) throw new Error(message)
    }

    function rejects(action, field) {
        try {
            action()
        } catch (error) {
            check(String(error).includes(field), 'Unexpected error: ' + error)
            return
        }
        throw new Error('Accepted invalid ' + field)
    }

    function trial() {
        return GatewayBuilder.create('test:trial')
    }

    let plan = trial().name('Test').color(Color.DARK_RED).dome(32)
        .wave(wave => {
            wave.mob('minecraft:zombie', 5)
            wave.mob('minecraft:skeleton', 3)
            wave.duration(1200)
            wave.prepare(200)
        })
        .reward('minecraft:diamond', 3)
    let first = plan.build()
    let wave = first.getWave(0)
    check(first.getNumWaves() == 1, 'waves')
    check(wave.entities()[0].getCount() == 5 && wave.entities()[1].getCount() == 3, 'counts')
    check(wave.maxWaveTime() == 1200 && wave.setupTime() == 200, 'timings')
    check(first.rewards()[0].stack().count == 3, 'reward')
    check(first.bossSettings().domain() == 'dome' && first.bossSettings().radius() == 32, 'dome')
    let second = plan.duration(400).prepare(0).curtain(12).bossBar('kubejs:textures/gui/gateways/lava.png')
        .wave(w => w.mob('minecraft:husk', 1)).addWave(wave).build()
    check(first.getNumWaves() == 1 && second.getNumWaves() == 3, 'snapshot')
    check(second.getWave(1).maxWaveTime() == 400 && second.getWave(1).setupTime() == 0, 'defaults')
    check(second.getWave(2).setupTime() == 200, 'existing wave')
    check(second.bossSettings().domain() == 'curtain' && second.bossSettings().texture() == 'kubejs:textures/gui/gateways/lava.png', 'texture')
    let tag = new (Java.loadClass('net.minecraft.nbt.CompoundTag'))()
    tag.putBoolean('IsBaby', true)
    let custom = trial().rules(new GatewayRules(8, 32, true, true, false, true, false, 0, 32, 0))
        .display(new GatewayBossEventSettings(GatewayBossEventSettingsMode.BOSS_BAR, false, 'curtain', 32, -1))
        .wave(w => {
            w.mob('minecraft:zombie', 1, [], tag)
            w.entry(GatewayUtils.buildStandardWaveEntity('minecraft:husk', '', null, [], true, 2))
            w.reward('minecraft:emerald', 1)
        })
        .addReward(new GatewayStackReward(Item.of('minecraft:apple')))
        .failure(new GatewayFunctionFailure(ctx => {}))
        .build()
    check(!tag.contains('id'), 'input tag mutated')
    check(custom.rules().allowDiscarding() && custom.bossSettings().domain() == 'curtain', 'rules and display')
    check(custom.getWave(0).entities()[1].getCount() == 2, 'entry')
    check(custom.getWave(0).rewards()[0].stack().id == 'minecraft:emerald', 'wave reward')
    check(custom.rewards()[0].stack().id == 'minecraft:apple' && custom.failures().length == 1, 'custom results')
    rejects(() => trial().build(), 'wave')
    rejects(() => trial().wave(w => {}), 'mob')
    rejects(() => trial().wave(w => w.mob('minecraft:zombie', 0)), 'count')
    rejects(() => trial().wave(w => w.mob('minecraft:zombie', 1.5)), 'count')
    rejects(() => trial().wave(w => w.mob('test:absent', 1)), 'test:absent')
    rejects(() => trial().duration(0), 'duration')
    rejects(() => trial().prepare(-1), 'prepare')
    rejects(() => trial().curtain(65), 'radius')
    rejects(() => trial().reward('test:absent', 1), 'test:absent')
    rejects(() => trial().reward('minecraft:diamond', 0), 'count')
    rejects(() => trial().reward('minecraft:diamond', 65), 'count')
    rejects(() => trial().wave(w => w.mob('minecraft:zombie', 257)), 'count')
    rejects(() => trial().wave(w => w.duration(0)), 'duration')
    rejects(() => trial().wave(w => w.prepare(-1)), 'prepare')
    console.info('[GatewayBuilder] PASS')
})
