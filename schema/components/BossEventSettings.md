# Description
Boss Event Settings hold flags relating to the boss bar used by Gateways. Every field on this object is optional, meaning that `{}` is a legal definition of a Boss Event Settings object.

# Schema
```js
{
    "mode": "string",  // [Optional] || The drawing mode of the boss bar. Either "boss_bar" or "name_plate". Default value = "boss_bar".
    "fog": boolean,    // [Optional] || If the current mode is "boss_bar", this controls if fog is enabled. Has no effect when the mode is "name_plate". Default value = true.
    "texture": "string" // [Optional] || Client atlas, e.g. "kubejs:textures/gui/gateways/lava.png". Defaults to "gateways:textures/gui/trial.png".
}
```

For both normal and endless gateways, set `boss_event.texture` to a PNG resource ID. Keep the 256 x 64 layout of `assets/gateways/textures/gui/trial.png`, including the highlights and wave markers. The progress and timer fills are tinted in game. Missing resources fall back to the default atlas.

KubeJS accepts the texture as an optional sixth argument after the domain, radius and domain tint:

```js
new GatewayBossEventSettings(GatewayBossEventSettingsMode.BOSS_BAR, false, 'dome', 32, -1, 'kubejs:textures/gui/gateways/lava.png')
```