package org.core.effect.crowdControl;

import org.bukkit.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class IgnoreCC {

    private static final Map<UUID, Long> ignoring = new HashMap<>();

    public static void apply(Entity entity, long duration) {
        long end = System.currentTimeMillis() + duration;
        ignoring.merge(entity.getUniqueId(), end, Math::max);
    }

    public static boolean isIgnoring(Entity entity) {
        Long end = ignoring.get(entity.getUniqueId());
        if (end == null) return false;
        if (System.currentTimeMillis() >= end) {
            ignoring.remove(entity.getUniqueId());
            return false;
        }
        return true;
    }

    public static void clear(Entity entity) {
        ignoring.remove(entity.getUniqueId());
    }
}