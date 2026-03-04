package tsg.shadowblade.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Simple tick-based task scheduler to replace BukkitRunnable.
 * Gets ticked from the ServerTickEvents handler registered in ShadowBladeMod.
 */
public class TaskScheduler {

    public static final TaskScheduler INSTANCE = new TaskScheduler();

    private final List<FabricUtil.ScheduledTask> tasks = new ArrayList<>();
    private final List<FabricUtil.ScheduledTask> toAdd = new ArrayList<>();

    public void add(FabricUtil.ScheduledTask task) {
        synchronized (toAdd) {
            toAdd.add(task);
        }
    }

    public void tick() {
        synchronized (toAdd) {
            tasks.addAll(toAdd);
            toAdd.clear();
        }

        Iterator<FabricUtil.ScheduledTask> it = tasks.iterator();
        while (it.hasNext()) {
            FabricUtil.ScheduledTask task = it.next();
            if (task.cancelled) {
                it.remove();
                continue;
            }
            if (task.delayLeft > 0) {
                task.delayLeft--;
                continue;
            }
            try {
                task.task.accept(task);
            } catch (Exception e) {
                task.cancel();
            }
            if (task.period < 0 || task.cancelled) {
                it.remove();
            } else {
                task.delayLeft = task.period;
            }
        }
    }
}
