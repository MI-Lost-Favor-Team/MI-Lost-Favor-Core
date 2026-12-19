package dev.wp.milfcore.common.compat.sfm;

import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

public final class ControllerTankLayout {
    private final IFluidHandler[] handlers;
    private final int[] starts;
    private final int total;
    private final List<IFluidHandler> source;
    private final long epoch;

    public ControllerTankLayout(List<IFluidHandler> delegates, long epoch) {
        this.source = delegates;
        this.epoch = epoch;
        int size = delegates.size();
        handlers = delegates.toArray(new IFluidHandler[0]);
        starts = new int[size];
        int running = 0;
        for (int i = 0; i < size; i++) {
            starts[i] = running;
            running += handlers[i].getTanks();
        }
        total = running;
    }

    public boolean matches(List<IFluidHandler> list, long currentEpoch) {
        return source == list && epoch == currentEpoch;
    }

    public int total() {
        return total;
    }

    public int handlerIndex(int tank) {
        if (tank < 0 || tank >= total) {
            return -1;
        }
        int low = 0;
        int high = starts.length - 1;
        while (low < high) {
            int mid = (low + high + 1) >>> 1;
            if (starts[mid] <= tank) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }

    public IFluidHandler handler(int index) {
        return handlers[index];
    }

    public int localTank(int index, int tank) {
        return tank - starts[index];
    }
}
