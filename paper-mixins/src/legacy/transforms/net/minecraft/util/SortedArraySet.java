package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SortedArraySet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SortedArraySet/<init>(int, Comparator<T>)", """
            // Paper start - optimise removeIf
            @Override
            public boolean removeIf(java.util.function.Predicate<? super T> filter) {
                // prev. impl used an iterator, which could be n^2 and creates garbage
                int i = 0, len = this.size;
                T[] backingArray = this.contents;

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
                    T curr = backingArray[i];
                    if (!filter.test(curr)) { // if test throws we're screwed
                        backingArray[lastIndex++] = curr;
                    }
                }

                // cleanup end
                Arrays.fill(backingArray, lastIndex, len, null);
                this.size = lastIndex;
                return true;
            }
            // Paper end - optimise removeIf
        """);
        source.replace("head SortedArraySet/create(int)", "tail SortedArraySet/create(int)", """
                return new SortedArraySet<>(initialCapacity, Comparator.<T>naturalOrder()); // Paper - decompile fix
        """);
    }
}
