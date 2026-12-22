package dev.shadowsoffire.gateways.compat.plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import dev.shadowsoffire.gateways.gate.BossEventSettings;
import dev.shadowsoffire.gateways.gate.Failure;
import dev.shadowsoffire.gateways.gate.GateRules;
import dev.shadowsoffire.gateways.gate.Gateway;
import dev.shadowsoffire.gateways.gate.GatewayManager;
import dev.shadowsoffire.gateways.gate.GatewayTrial;
import dev.shadowsoffire.gateways.gate.Reward;
import dev.shadowsoffire.gateways.gate.SpawnAlgorithms;
import dev.shadowsoffire.gateways.gate.Wave;
import dev.shadowsoffire.gateways.gate.WaveEntity;
import dev.shadowsoffire.gateways.gate.WaveModifier;
import dev.shadowsoffire.gateways.gate.normal.NormalGateway;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class GatewayBuilder {
    private final GatewayTrial trial;
    private final List<Wave> waves = new ArrayList<>();
    private final List<Reward> rewards = new ArrayList<>();
    private final List<Failure> failures = new ArrayList<>();
    private Gateway.Size size = Gateway.Size.MEDIUM;
    private TextColor color = TextColor.fromLegacyFormat(ChatFormatting.AQUA);
    private GateRules rules = GateRules.DEFAULT;
    private BossEventSettings display = new BossEventSettings(BossEventSettings.Mode.BOSS_BAR, false);
    private int duration = 1200;
    private int prepare = 200;

    private GatewayBuilder(String id) {
        this.trial = GatewayManager.trial(id);
    }

    public static GatewayBuilder create(String id) {
        return new GatewayBuilder(id);
    }

    public GatewayBuilder name(Component name) {
        trial.name(name);
        return this;
    }

    public GatewayBuilder data(CompoundTag data) {
        trial.data(data);
        return this;
    }

    public GatewayBuilder limit(String key, double ticks) {
        trial.limit(key, integer("cooldown", ticks, 0, Integer.MAX_VALUE));
        return this;
    }

    public GatewayBuilder size(Gateway.Size size) {
        this.size = Objects.requireNonNull(size, "size");
        return this;
    }

    public GatewayBuilder color(TextColor color) {
        this.color = Objects.requireNonNull(color, "color");
        return this;
    }

    public GatewayBuilder rules(GateRules rules) {
        this.rules = Objects.requireNonNull(rules, "rules");
        return this;
    }

    public GatewayBuilder display(BossEventSettings settings) {
        this.display = Objects.requireNonNull(settings, "display");
        return this;
    }

    public GatewayBuilder dome(double radius) {
        return domain("dome", radius);
    }

    public GatewayBuilder curtain(double radius) {
        return domain("curtain", radius);
    }

    private GatewayBuilder domain(String style, double radius) {
        return display(new BossEventSettings(display.mode(), display.fog(), style, integer("radius", radius, 4, 64), display.tint(), display.texture()));
    }

    public GatewayBuilder bossBar(String texture) {
        return display(new BossEventSettings(display.mode(), display.fog(), display.domain(), display.radius(), display.tint(), texture));
    }

    public GatewayBuilder duration(double ticks) {
        this.duration = integer("duration", ticks, 1, Integer.MAX_VALUE);
        return this;
    }

    public GatewayBuilder prepare(double ticks) {
        this.prepare = integer("prepare", ticks, 0, Integer.MAX_VALUE);
        return this;
    }

    public GatewayBuilder wave(Consumer<WaveBuilder> configure) {
        WaveBuilder wave = new WaveBuilder(duration, prepare);
        configure.accept(wave);
        if (wave.entities.isEmpty()) throw new IllegalArgumentException("Wave " + (waves.size() + 1) + " requires at least one mob");
        return addWave(new Wave(List.copyOf(wave.entities), List.copyOf(wave.modifiers), List.copyOf(wave.rewards), wave.duration, wave.prepare));
    }

    public GatewayBuilder addWave(Wave wave) {
        waves.add(Objects.requireNonNull(wave, "wave"));
        return this;
    }

    public GatewayBuilder reward(String id, double count) {
        rewards.add(stackReward(id, count));
        return this;
    }

    public GatewayBuilder addReward(Reward reward) {
        rewards.add(Objects.requireNonNull(reward, "reward"));
        return this;
    }

    public GatewayBuilder failure(Failure failure) {
        failures.add(Objects.requireNonNull(failure, "failure"));
        return this;
    }

    public NormalGateway build() {
        if (waves.isEmpty()) throw new IllegalArgumentException("Gateway requires at least one wave");
        return new NormalGateway(size, color, List.copyOf(waves), List.copyOf(rewards), List.copyOf(failures), SpawnAlgorithms.OPEN_FIELD, rules, display);
    }

    public String open(Player player, BlockPos pos) {
        return open(player, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    public String open(Player player, double x, double y, double z) {
        if (player == null) return "INVALID_PLAYER";
        return trial.tryOpen(player.level(), player, build(), x, y, z);
    }

    private static int integer(String field, double value, int min, int max) {
        if (value != (int) value || value < min || value > max) {
            throw new IllegalArgumentException(field + " must be an integer in [" + min + ", " + max + "], got " + value);
        }
        return (int) value;
    }

    private static Reward stackReward(String id, double count) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null || !ForgeRegistries.ITEMS.containsKey(key)) throw new IllegalArgumentException("Unknown item: " + id);
        ItemStack stack = new ItemStack(ForgeRegistries.ITEMS.getValue(key));
        if (stack.isEmpty()) throw new IllegalArgumentException("Empty reward: " + id);
        stack.setCount(integer("reward count", count, 1, stack.getMaxStackSize()));
        return new Reward.StackReward(stack);
    }

    public static final class WaveBuilder {
        private final List<WaveEntity> entities = new ArrayList<>();
        private final List<WaveModifier> modifiers = new ArrayList<>();
        private final List<Reward> rewards = new ArrayList<>();
        private int duration;
        private int prepare;

        private WaveBuilder(int duration, int prepare) {
            this.duration = duration;
            this.prepare = prepare;
        }

        public WaveBuilder duration(double ticks) {
            this.duration = integer("duration", ticks, 1, Integer.MAX_VALUE);
            return this;
        }

        public WaveBuilder prepare(double ticks) {
            this.prepare = integer("prepare", ticks, 0, Integer.MAX_VALUE);
            return this;
        }

        public WaveBuilder mob(String id, double count) {
            return mob(id, count, List.of());
        }

        public WaveBuilder mob(String id, double count, List<WaveModifier> modifiers) {
            return mob(id, count, modifiers, null);
        }

        public WaveBuilder mob(String id, double count, List<WaveModifier> modifiers, CompoundTag tag) {
            ResourceLocation key = ResourceLocation.tryParse(id);
            if (key == null || !ForgeRegistries.ENTITY_TYPES.containsKey(key)) throw new IllegalArgumentException("Unknown mob: " + id);
            return entry(GatewayUtils.buildStandardWaveEntity(ForgeRegistries.ENTITY_TYPES.getValue(key), "", tag == null ? null : tag.copy(),
                List.copyOf(modifiers), true, integer("mob count", count, 1, 256)));
        }

        public WaveBuilder entry(WaveEntity entity) {
            entities.add(Objects.requireNonNull(entity, "entry"));
            return this;
        }

        public WaveBuilder modifier(WaveModifier modifier) {
            modifiers.add(Objects.requireNonNull(modifier, "modifier"));
            return this;
        }

        public WaveBuilder reward(String id, double count) {
            rewards.add(stackReward(id, count));
            return this;
        }
    }
}
