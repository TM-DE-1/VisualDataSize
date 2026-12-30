package de.visualdatasize;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.Locale;

public final class ItemSizeCalculator {
    public static final class Result {
        private final long dataBytes;
        private final long slotBytes;
        private final long tagCount;

        public Result(long dataBytes, long slotBytes, long tagCount) {
            this.dataBytes = dataBytes;
            this.slotBytes = slotBytes;
            this.tagCount = tagCount;
        }

        public long dataBytes() {
            return dataBytes;
        }

        public long slotBytes() {
            return slotBytes;
        }

        public long tagCount() {
            return tagCount;
        }
    }

    private ItemSizeCalculator() {
    }

    public static Result measure(ItemStack stack, boolean showSlot, boolean showTags) throws IOException {
        if (stack.isEmpty()) {
            return new Result(0L, 0L, 0L);
        }

        CompoundTag tag = stack.hasTag() ? stack.getTag() : null;
        long dataBytes = tag == null ? 0L : countNbtBytes(tag);
        long slotBytes = showSlot ? countSlotBytes(stack) : 0L;
        long tagCount = (showTags && tag != null) ? countTags(tag) : 0L;

        return new Result(dataBytes, slotBytes, tagCount);
    }

    private static long countSlotBytes(ItemStack stack) throws IOException {
        CompoundTag out = new CompoundTag();
        stack.save(out);
        out.putByte("Slot", (byte) 0);

        CountingOutputStream counter = new CountingOutputStream();
        DataOutputStream data = new DataOutputStream(counter);
        out.write(data);
        data.flush();
        return counter.size();
    }

    private static long countNbtBytes(CompoundTag tag) throws IOException {
        CountingOutputStream counter = new CountingOutputStream();
        DataOutputStream out = new DataOutputStream(counter);
        NbtIo.write(tag, out);
        out.flush();
        return counter.size();
    }

    private static long countTags(Tag root) {
        long count = 0L;
        ArrayDeque<Tag> pending = new ArrayDeque<Tag>();
        pending.push(root);

        while (!pending.isEmpty()) {
            Tag tag = pending.pop();
            count++;

            if (tag instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) tag;
                for (String key : compound.getAllKeys()) {
                    Tag child = compound.get(key);
                    if (child != null) {
                        pending.push(child);
                    }
                }
            } else if (tag instanceof ListTag) {
                ListTag list = (ListTag) tag;
                for (int i = 0; i < list.size(); i++) {
                    pending.push(list.get(i));
                }
            }
        }

        return count;
    }

    public static String format(long bytes) {
        switch (ModConfig.format) {
            case BYTES:
                return bytes + " B";
            case KIB:
                return String.format(Locale.ROOT, "%.6f KiB (%d B)", bytes / 1024.0, bytes);
            case MIB:
                return String.format(Locale.ROOT, "%.6f MiB (%d B)", bytes / 1048576.0, bytes);
            case BITS:
                return bytesToBits(bytes);
            case SMART:
            default:
                return smart(bytes);
        }
    }

    private static String bytesToBits(long bytes) {
        if (bytes > Long.MAX_VALUE / 8L) {
            return bytes + " B";
        }
        return (bytes * 8L) + " bit (" + bytes + " B)";
    }

    private static String smart(long bytes) {
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 1048576L) {
            return String.format(Locale.ROOT, "%.3f KiB (%d B)", bytes / 1024.0, bytes);
        }
        return String.format(Locale.ROOT, "%.3f MiB (%d B)", bytes / 1048576.0, bytes);
    }

    private static final class CountingOutputStream extends OutputStream {
        private long count;

        @Override
        public void write(int value) throws IOException {
            add(1L);
        }

        @Override
        public void write(byte[] bytes, int offset, int length) throws IOException {
            if (bytes == null) {
                throw new NullPointerException("bytes");
            }
            if (offset < 0 || length < 0 || offset > bytes.length - length) {
                throw new IndexOutOfBoundsException("Invalid byte range");
            }
            add(length);
        }

        private void add(long amount) throws IOException {
            if (amount > Long.MAX_VALUE - count) {
                throw new IOException("Serialized size is too large");
            }
            count += amount;
        }

        private long size() {
            return count;
        }
    }
}
