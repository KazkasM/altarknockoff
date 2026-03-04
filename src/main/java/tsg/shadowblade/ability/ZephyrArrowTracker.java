package tsg.shadowblade.ability;

import net.minecraft.entity.projectile.ArrowEntity;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class ZephyrArrowTracker {
    private static final Set<ArrowEntity> marked =
            Collections.newSetFromMap(new WeakHashMap<>());

    public static void mark(ArrowEntity arrow) {
        marked.add(arrow);
    }

    public static boolean isMarked(ArrowEntity arrow) {
        return marked.contains(arrow);
    }
}
