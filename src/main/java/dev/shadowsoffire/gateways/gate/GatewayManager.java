package dev.shadowsoffire.gateways.gate;

import dev.shadowsoffire.gateways.Gateways;
import dev.shadowsoffire.gateways.entity.GatewayEntity;
import dev.shadowsoffire.gateways.gate.endless.EndlessGateway;
import dev.shadowsoffire.gateways.gate.normal.NormalGateway;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class GatewayManager {
    private static boolean opening;

    private GatewayManager() {}

    public static GatewayTrial trial(String id) {
        return new GatewayTrial(id);
    }

    public static boolean isGatewayMob(Entity entity) {
        return entity != null && entity.getPersistentData().hasUUID("gateways.owner");
    }

    public static String tryOpen(Level level, Player player, Gateway gate, double x, double y, double z) {
        return tryOpen(level, player, gate, x, y, z, "", 0);
    }

    public static String tryOpen(Level level, Player player, Gateway gate, double x, double y, double z, String key, int cooldownTicks) {
        return open(level, player, gate, x, y, z, key, cooldownTicks, null);
    }

    static String open(Level level, Player player, Gateway gate, double x, double y, double z, String key, int cooldownTicks, GatewayTrial trial) {
        if (!(level instanceof ServerLevel server) || !server.getServer().isSameThread()) return "INVALID_LEVEL";
        if (opening) return "ALREADY_ACTIVE";
        if (player == null || !player.isAlive() || player.level() != server) return "INVALID_PLAYER";
        if (gate == null || gate.size() == null || gate.color() == null || gate.rules() == null || gate.spawnAlgo() == null || gate.bossSettings() == null) return "INVALID_GATE";
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return "NO_SPACE";
        if (key == null || cooldownTicks < 0 || (key.isEmpty() && cooldownTicks != 0)) return "INVALID_KEY";
        if (gate.rules().spacing() < 0 || !Double.isFinite(gate.rules().spacing()) || !Double.isFinite(gate.rules().spawnRange())
            || !Double.isFinite(gate.rules().leashRange()) || gate.bossSettings().radius() < 4 || gate.bossSettings().radius() > 64) return "INVALID_GATE";
        if (gate instanceof NormalGateway normal && (normal.waves() == null || normal.waves().isEmpty() || !normal.waves().stream().allMatch(GatewayManager::valid))) return "INVALID_WAVE";
        if (gate instanceof EndlessGateway endless && !valid(endless.baseWave())) return "INVALID_WAVE";

        CompoundTag state = null;
        if (!key.isEmpty()) {
            state = player.getPersistentData().getCompound("gateways.events");
            CompoundTag previous = state.getCompound(key);
            if (previous.hasUUID("gate")) {
                for (ServerLevel dimension : server.getServer().getAllLevels()) {
                    if (dimension.getEntity(previous.getUUID("gate")) instanceof GatewayEntity) return "ALREADY_ACTIVE";
                }
            }
            if (server.getGameTime() < previous.getLong("until")) return "COOLDOWN";
        }

        GatewayEntity entity = gate.createEntity(level, player);
        if (trial != null) trial.apply(entity);
        entity.setPos(x, y, z);
        String check = checkPosition(server, entity);
        if (!check.equals("SUCCESS")) return check;
        opening = true;
        try {
            if (!server.addFreshEntity(entity) || entity.isRemoved() || server.getEntity(entity.getUUID()) != entity) {
                entity.discard();
                return "SPAWN_FAILED";
            }
            entity.onGateCreated();
            if (entity.isRemoved()) return "SPAWN_FAILED";
        } catch (RuntimeException ex) {
            entity.discard();
            Gateways.LOGGER.error("Could not open gateway at {}", entity.blockPosition(), ex);
            return "SPAWN_FAILED";
        } finally {
            opening = false;
        }
        if (state != null) {
            CompoundTag active = new CompoundTag();
            active.putUUID("gate", entity.getUUID());
            active.putLong("until", server.getGameTime() + cooldownTicks);
            state.put(key, active);
            player.getPersistentData().put("gateways.events", state);
        }
        return "SUCCESS";
    }

    private static boolean valid(Wave wave) {
        return wave != null && wave.maxWaveTime() > 0 && wave.setupTime() >= 0 && wave.entities() != null && !wave.entities().isEmpty()
            && wave.entities().stream().allMatch(e -> e != null && e.getCount() > 0);
    }

    private static int radius(Gateway gate) {
        return gate.bossSettings().domain().equals("none") ? 0 : gate.bossSettings().radius();
    }

    private static String checkPosition(ServerLevel level, GatewayEntity entity) {
        Gateway gate = entity.getGateway();
        GateRules rules = gate.rules();
        AABB box = entity.getBoundingBox();
        if (box.minY < level.getMinBuildHeight() || box.maxY > level.getMaxBuildHeight() || !level.getWorldBorder().isWithinBounds(box.minX, box.minZ)
            || !level.getWorldBorder().isWithinBounds(box.maxX, box.maxZ)
            || !level.isPositionEntityTicking(entity.blockPosition()) || !level.noCollision(entity)) return "NO_SPACE";
        int radius = radius(gate);
        double spacing = Math.max(0, rules.spacing());
        AABB nearby = box.inflate(Math.max(spacing, radius + 64));
        for (GatewayEntity other : level.getEntitiesOfClass(GatewayEntity.class, nearby)) {
            if (!other.isValid()) continue;
            int distance = radius + radius(other.getGateway());
            if (box.inflate(Math.max(spacing, other.getGateway().rules().spacing())).intersects(other.getBoundingBox())
                || entity.distanceToSqr(other) < distance * distance) return "AREA_OCCUPIED";
        }
        if (rules.leashRange() <= 0 || rules.spawnRange() < 0) return "NO_VALID_SPAWN";
        if (gate.spawnAlgo() == SpawnAlgorithms.OPEN_FIELD || gate.spawnAlgo() == SpawnAlgorithms.INWARD_SPIRAL) {
            BlockPos floor = entity.blockPosition().below();
            double bottom = Math.max(level.getMinBuildHeight(), entity.getY() - rules.leashRange() - 1);
            while (floor.getY() >= bottom && level.isEmptyBlock(floor)) floor = floor.below();
            if (floor.getY() < bottom) return "NO_VALID_SPAWN";
        }
        return "SUCCESS";
    }
}
