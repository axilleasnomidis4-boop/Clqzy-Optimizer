package dev.optimizer;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Remembers crystals removed early. If the server never confirms a removal
 * (hit rejected, out of range, protected area), the crystal is put back.
 */
public final class CrystalTracker {
    // 40 ticks = 2 seconds. Must be longer than your ping.
    private static final int TIMEOUT_TICKS = 40;

    private static final Map<Integer, Pending> PENDING = new HashMap<>();
    private static ClientWorld world;

    private static final class Pending {
        final EndCrystalEntity crystal;
        int age;

        Pending(EndCrystalEntity crystal) {
            this.crystal = crystal;
        }
    }

    private CrystalTracker() {
    }

    public static void remove(ClientWorld current, EndCrystalEntity crystal) {
        sync(current);
        PENDING.put(crystal.getId(), new Pending(crystal));
        current.removeEntity(crystal.getId(), Entity.RemovalReason.DISCARDED);
    }

    public static void confirm(int id) {
        PENDING.remove(id);
    }

    public static void tick(ClientWorld current) {
        sync(current);
        if (current == null) return;

        Iterator<Map.Entry<Integer, Pending>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Pending> entry = it.next();
            Pending pending = entry.getValue();
            if (++pending.age < TIMEOUT_TICKS) continue;

            it.remove();
            if (current.getEntityById(entry.getKey()) == null) {
                restore(current, pending.crystal);
            }
        }
    }

    private static void restore(ClientWorld current, EndCrystalEntity old) {
        EndCrystalEntity copy = new EndCrystalEntity(current, old.getX(), old.getY(), old.getZ());
        copy.setId(old.getId());
        copy.setUuid(old.getUuid());
        copy.setShowBottom(old.shouldShowBottom());
        copy.setBeamTarget(old.getBeamTarget());
        current.addEntity(copy);
    }

    // Forget everything when the player changes world or disconnects.
    private static void sync(ClientWorld current) {
        if (current != world) {
            PENDING.clear();
            world = current;
        }
    }
}
