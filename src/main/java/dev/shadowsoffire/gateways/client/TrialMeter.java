package dev.shadowsoffire.gateways.client;

final class TrialMeter {
    static int width(float fraction) {
        return Math.min(182, Math.max(0, Math.round(182 * fraction)));
    }

    static float time(int ticks, int duration, boolean active) {
        if (duration <= 0) return 0;
        return (active ? duration - ticks : ticks) / (float) duration;
    }

    static float left(int wave, int waves, int enemies, int total) {
        if (wave >= waves) return 0;
        float remaining = total <= 0 ? 1 : Math.min(1, enemies / (float) total);
        return (waves - wave - 1 + remaining) / waves;
    }
}
