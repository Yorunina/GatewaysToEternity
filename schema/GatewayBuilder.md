# 用 GatewayBuilder 编写普通试炼

装好匹配的模组和 KubeJS 后完整重启。下面是[血月入侵](examples/blood_moon.js)的完整脚本。把它单独放入测试实例的 `kubejs/server_scripts/`，在空旷场地手持回响碎片对空气右键。门在世界坐标 Z 正方向 8 格处生成。示例不扣材料、没有冷却，会掉落真实钻石，**不要直接放进正式服**。测试后移走脚本并 `/reload`。

```js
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
```

## 改成两波

把上面从 `.wave(...)` 至 `.reward(...)` 的部分换成：

```js
        .duration(1200).prepare(100)
        .wave(wave => {
            wave.mob('minecraft:husk', 4)
            wave.reward('minecraft:emerald', 1) // 第一波结束时掉落
        })
        .wave(wave => {
            wave.prepare(200)                  // 只改第二波的准备时间
            wave.mob('minecraft:husk', 2)
            wave.mob('minecraft:skeleton', 3)
        })
        .reward('minecraft:diamond', 3)       // 全部通关才掉落
```

`.wave` 每调用一次就追加一波，同一回调内的怪物同时出场。外层 `.duration` 和 `.prepare` 只影响**之后**追加的波次；波内设置不影响其他波。时间单位为游戏刻（正常速度每秒 20 刻），默认每波战斗 1200 刻，准备 200 刻。战斗时间为正整数，准备时间可为 0。

## 谁负责开门？

- **事件里直接开门**：用 `.open(player, blockPos)`，X、Z 自动居中，Y 不变。或用 `.open(player, x, y, z)` 原样传坐标。它在玩家所在维度调用 `GatewayManager.trial(...).tryOpen(...)`，只有返回 `SUCCESS` 才扣材料。不再手动生成门或重复派发事件。参见[开门结果与检查](Gateway.md#opening-a-dynamic-gateway-from-a-server-script)。
- **祭坛等已有入口负责开门**：用 `.build()` 返回 `GatewayNormal`，不要再调 `.open()`。`.build()` 只包含战斗定义，**不带** `create` 的试炼 ID、`.name()`、`.data()`、`.limit()`。由外部入口通过 `GatewayManager.trial(id)` 设置这些开门参数。
- **已有复杂定义或无尽门**：原接口不变，继续用 [GatewayManager.trial 与事件监听](TrialEvents.md)。普通门中也可以用 `.addWave(existingWave)` 追加原有 `GatewayWave`。构建器是可变的，每次定义新玩法请重新 `create`。

## 常用选项

| 写在哪 | 调用 | 含义 |
| --- | --- | --- |
| 外层 | `.size(GatewaySize.LARGE)`、`.color(Color.DARK_RED)` | 默认中型、青色。 |
| 外层 | `.dome(32)` 或 `.curtain(32)` | 纯视觉结界，半径 4–64 格，默认无结界。不限制玩家离场。 |
| 外层 | `.bossBar('kubejs:textures/gui/gateways/lava.png')` | 指定进度条材质。默认显示进度条，不开雾。 |
| 外层 | `.rules(rules)`、`.display(settings)` | 使用原有规则和显示对象。`.display` 整体替换，单项覆盖请写在其后。 |
| 外层 | `.limit('example:blood_moon', 1200)`、`.data({difficulty: 2})` | 同一玩家按键互斥并冷却；每场复制数据。见[回声试炼](examples/echo_trial.js)。 |
| 波内 | `wave.mob(id, count)` | 每组 1–256 只。请用可生成的生物 ID，注册过的非生物实体也不等于能参战。 |
| 波内 | `wave.mob(id, count, modifiers, nbt)` | 第三个参数为该组的修饰器列表，第四个参数可省。只传 NBT 时修饰器写 `[]`。 |
| 波内 | `wave.modifier(modifier)`、`wave.entry(entity)` | 整波修饰器，或直接加入已有的 `WaveEntity`。 |
| 外层或波内 | `.reward(id, count)` | 一次添加一组掉落，数量 1 至物品堆叠上限。波内为波次奖励，外层为通关奖励，不保证指定玩家拾取。 |
| 外层 | `.addReward(reward)`、`.failure(failure)` | 传入原有奖励或失败处理对象。任务、称号等按玩家结算请监听 `GatewayEvents.completed`，不要在两边重复发奖。 |

## 排错

空波次、未注册的物品或实体、越界或非整数数量等属于**脚本配置错误**，构建时会抛异常。位置被占、冷却、试炼 ID 无效等属于**开门结果**，请检查 `.open` 的返回值。开门成功不保证后续每只怪都能生成。

若游戏能用而编辑器不认识 `GatewayBuilder`，使用匹配版本的 ProbeJS 执行 `/probejs dump`，待生成完成后重启编辑器的 TypeScript 服务。不要手改生成的声明。Rhino 读取列表推荐用 `wave.entities()[0]`。

开发回归：将 [gateway_builder.js](../tests/kubejs/gateway_builder.js) 单独放到测试实例的 `kubejs/server_scripts/`，执行 `/reload`，在 `logs/kubejs/server.log` 检查 `[GatewayBuilder] PASS`。测试不生成实体；用完移走并重载。
