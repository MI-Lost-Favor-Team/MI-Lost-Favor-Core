package dev.wp.milfcore.common.compat.neovitae;

import net.minecraft.world.item.ItemStack;

public final class RoutingScanMemo {
    private static long version;

    private RoutingScanMemo() {
    }

    public static void invalidate() {
        version++;
    }

    public static final class Scan {
        private static final byte UNKNOWN = -1;

        private long recordedVersion;
        private ItemStack[] stacks = new ItemStack[0];
        private byte[] extractable = new byte[0];
        private boolean complete;
        private boolean replay;
        private int slots;

        public void begin(int slots) {
            this.slots = slots;
            if (complete && recordedVersion == version && stacks.length == slots) {
                replay = true;
                return;
            }
            replay = false;
            complete = false;
            recordedVersion = version;
            if (stacks.length != slots) {
                stacks = new ItemStack[slots];
                extractable = new byte[slots];
            }
            java.util.Arrays.fill(extractable, UNKNOWN);
        }

        public int slots() {
            return slots;
        }

        public boolean replaying() {
            return replay;
        }

        public ItemStack stack(int slot) {
            return slot >= 0 && slot < stacks.length ? stacks[slot] : null;
        }

        public void recordStack(int slot, ItemStack stack) {
            if (slot >= 0 && slot < stacks.length) {
                stacks[slot] = stack;
            }
        }

        public int extractable(int slot) {
            return slot >= 0 && slot < extractable.length ? extractable[slot] : UNKNOWN;
        }

        public void recordExtractable(int slot, boolean value) {
            if (slot >= 0 && slot < extractable.length) {
                extractable[slot] = (byte) (value ? 1 : 0);
            }
        }

        public void finish(int transferred) {
            if (transferred > 0) {
                complete = false;
                invalidate();
            } else if (!replay && recordedVersion == version) {
                complete = true;
            }
            replay = false;
        }
    }
}
