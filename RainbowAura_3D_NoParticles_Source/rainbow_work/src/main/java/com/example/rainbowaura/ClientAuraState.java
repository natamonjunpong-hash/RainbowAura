package com.example.rainbowaura;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientAuraState {
    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> BURSTS = new ConcurrentHashMap<>();
    private static long clientTick;

    private ClientAuraState() {}

    public static void apply(UUID id, boolean active, boolean burst) {
        if (active) ACTIVE.add(id); else ACTIVE.remove(id);
        if (burst) BURSTS.put(id, clientTick + 24);
    }

    public static boolean isActive(UUID id) { return ACTIVE.contains(id); }
    public static float burstProgress(UUID id) {
        Long end = BURSTS.get(id);
        if (end == null) return 0;
        long remaining = end - clientTick;
        if (remaining <= 0) { BURSTS.remove(id); return 0; }
        return 1.0F - remaining / 24.0F;
    }

    public static void tick() { clientTick++; }
}
