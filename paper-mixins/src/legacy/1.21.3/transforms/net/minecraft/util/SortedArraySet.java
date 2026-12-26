package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SortedArraySet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SortedArraySet", "after SortedArraySet/type_parameter", """
        public class SortedArraySet<T> extends AbstractSet<T> implements ca.spottedleaf.moonrise.patches.chunk_system.util.ChunkSystemSortedArraySet<T> { // Paper - rewrite chunk system
        """);
        source.insert("before SortedArraySet/<init>(int, Comparator<T>)", """
            // Paper start - rewrite chunk system
            @Override
            public final boolean removeIf(final java.util.function.Predicate<? super T> filter) {
                // prev. impl used an iterator, which could be n^2 and creates garbage
                int i = 0;
                final int len = this.size;
                final T[] backingArray = this.contents;

                for (;;) {
                    if (i >= len) {
                        return false;
                    }
                    if (!filter.test(backingArray[i])) {
                        ++i;
                        continue;
                    }
                    break;
                }

                // we only want to write back to backingArray if we really need to

                int lastIndex = i; // this is where new elements are shifted to

                for (; i < len; ++i) {
                    final T curr = backingArray[i];
                    if (!filter.test(curr)) { // if test throws we're screwed
                        backingArray[lastIndex++] = curr;
                    }
                }

                // cleanup end
                Arrays.fill(backingArray, lastIndex, len, null);
                this.size = lastIndex;
                return true;
            }

            @Override
            public final T moonrise$replace(final T object) {
                final int index = this.findIndex(object);
                if (index >= 0) {
                    final T old = this.contents[index];
                    this.contents[index] = object;
                    return old;
                } else {
                    this.addInternal(object, getInsertionPosition(index));
                    return object;
                }
            }

            @Override
            public final T moonrise$removeAndGet(final T object) {
                int i = this.findIndex(object);
                if (i >= 0) {
                    final T ret = this.contents[i];
                    this.removeInternal(i);
                    return ret;
                } else {
                    return null;
                }
            }

            @Override
            public final SortedArraySet<T> moonrise$copy() {
                final SortedArraySet<T> ret = SortedArraySet.create(this.comparator, 0);

                ret.size = this.size;
                ret.contents = Arrays.copyOf(this.contents, this.size);

                return ret;
            }

            @Override
            public Object[] moonrise$copyBackingArray() {
                return this.contents.clone();
            }
            // Paper end - rewrite chunk system

        """);
        //? if < 1.21.4 {
        /*source.replace("head SortedArraySet/create(int)", "tail SortedArraySet/create(int)", """
                return new SortedArraySet<>(initialCapacity, Comparator.<T>naturalOrder()); // Paper - decompile fix
        """);
        *///?}
    }
}
