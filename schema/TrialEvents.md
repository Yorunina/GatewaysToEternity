# 事件试炼：开一座门，按场次处理结果

[回声试炼](examples/echo_trial.js) 是可运行的服务端示例，不随模组自动启用。将它单独放进测试实例 `kubejs/server_scripts/`，安装匹配的模组后完整重启。在空旷场地手持紫水晶碎片对空气右键，门会在世界坐标 Z 正方向 8 格处生成。两波各两只尸壳。示例不消耗碎片，不发物品。移走示例后执行 `/reload`。

新建普通试炼时，先看 [GatewayBuilder：定义波次与奖励](GatewayBuilder.md)。已有战斗定义则直接按下文接入。

## 接入已有战斗

`gateway` 是现有 `GatewayNormal` 或 `GatewayEndless` 定义。事件负责决定何时开门；下面只描述这场试炼，不另建怪物表。

```js
function openEscort(player, gateway, pos, difficulty) {
    return GatewayManager.trial('example:escort')
        .name(Text.of('护送试炼'))
        .data({difficulty: difficulty})
        .limit('example:escort', 1200)
        .tryOpen(player.level, player, gateway, pos.x + 0.5, pos.y, pos.z + 0.5)
}

GatewayEvents.completed('example:escort', event => {
    let player = event.initiator
    if (player) player.tell('已通过难度 ' + event.data.getInt('difficulty') + ' 的护送试炼')
})
```

- `trial` 指定稳定的资源名（推荐 `命名空间:名称`，小写），非法名称返回 `INVALID_TRIAL_ID`。`name` 只影响显示，不参与判断。`data` 是可选的结构化 NBT（游戏的标签数据），每次开门会深拷贝；不放函数或玩家对象。
- `limit` 可选。用同一把键可让不同试炼共享同一名玩家的互斥和冷却；不指定时，同一试炼可以在互不冲突的位置并存。不要把随机实例号当冷却键。旧 `GatewayManager.tryOpen` 的调用和返回值保留，原来的键仍只用于防重和冷却。
- 仅在返回 `SUCCESS` 后扣费。失败原因见[开门规则](Gateway.md#opening-a-dynamic-gateway-from-a-server-script)。在击杀触发器中先用 `GatewayManager.isGatewayMob(event.entity)` 排除门怪。不要再手动生成门或重复调用创建事件。

## 监听和结算

在服务端脚本顶层注册 `GatewayEvents.事件名('example:escort', 回调)`。省略第一个参数时监听所有门；全局与指定 ID 是两次独立订阅，不要两边重复发奖励。无需在每次开门时注册，不要保留事件对象。事件是通知，不是用于拦截的可取消事件。

| 事件 | 触发点 |
| --- | --- |
| `opened` | 门加入世界后，第一波之前 |
| `mobSpawned` | 单只怪物加入世界后，`event.mob` 可用；整波仍有可能生成失败 |
| `waveStart` / `waveEnd` | 整波生成成功 / 本波清场；`event.waveNumber` 从 1 开始 |
| `completed` | 全部波次成功；个人进度应在这里处理，不要在 `waveEnd` 发 |
| `failed` | 挑战失败；`event.reason` 如 `SPAWN_FAILED`、`TIMER_ELAPSED` |
| `interrupted` | 移除、卸载、停服等导致的中断，不当成战败 |
| `closed` | 上述三种终局通知之一派发后，用 `event.outcome` 区分 `completed`、`failed`、`interrupted` |

`closed` 适合解除外部占用；它不表示物品已掉完或惩罚已执行。各事件共享同一场的 `event.data`，重载监听器不清空存活门的数据；结束后不能跨重启恢复。`event.gate`、`event.level` 分别是门实体和世界。`event.trialId` 标识玩法，`event.instanceId` 是本次门实体的 UUID。`event.initiatorId` 是创建时传入玩家的 UUID；`event.initiator` 只找本维度原玩家，离线或跨维度时为空，不转给旁人，也不补发。它不等于整队或投入材料的人。

命令和珍珠使用注册门 ID，例如 `gateways:endless/blaze`。未指定试炼 ID 的旧动态门使用 `gateways:normal_gateway` 或 `gateways:endless_gateway`。

## 回归检查

1. 同一试炼在不同位置开两场（不设 `limit`），分别修改 `event.data`，确认实例号不同、互不影响，结束一场不会关闭另一场。
2. 清完示例第一波，执行 `/reload` 后打完第二波，确认只出现一次通关消息且波数为 2。测试中途移除时应只收到 `interrupted` 和对应的 `closed`。
3. 让一波在生成部分怪物后失败，确认没有 `waveStart` 或 `completed`，只收到一次 `failed` 和一次 `closed`。在同一玩家和同一键上复测 `ALREADY_ACTIVE` 与 `COOLDOWN`。
