package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArraySetSorted implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ArraySetSorted/b", "after ArraySetSorted/c", """
            private T[] b; private final T[] getBackingArray() { return this.b; } // Paper - OBFHELPER
            private int c; private final int getSize() { return this.c; } private final void setSize(int value) { this.c = value; } // Paper - OBFHELPER
        """);
        source.insert("before ArraySetSorted/a(int)", """
            // Paper start - optimise removeIf
            @Override
            public boolean removeIf(java.util.function.Predicate<? super T> filter) {
                // prev. impl used an iterator, which could be n^2 and creates garbage
                int i = 0, len = this.getSize();
                T[] backingArray = this.getBackingArray();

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
                this.setSize(lastIndex);
                return true;
            }
            // Paper end - optimise removeIf

        """);
        source.replace("head ArraySetSorted/a(int)", "tail ArraySetSorted/a(int)", """
                return new ArraySetSorted<>(i, (Comparator)Comparator.naturalOrder()); // Paper - decompile fix
        """);
        source.replace("head ArraySetSorted/a(Object[])", "tail ArraySetSorted/a(Object[])", """
                return (T[])aobject; // Paper - decompile fix
        """);
        source.replace("head ArraySetSorted/remove(Object)", "after ArraySetSorted/remove(Object)/i", """
                int i = this.c((T)object); // Paper - decompile fix
        """);
        source.replace("head ArraySetSorted/contains(Object)", "after ArraySetSorted/contains(Object)/i", """
                int i = this.c((T)object); // Paper - decompile fix
        """);
        source.replace("after ArraySetSorted/toArray(U[])/less_than", "after ArraySetSorted/toArray(U[])/type_cast", """
                    return (U[])Arrays.copyOf(this.b, this.c, au.getClass()); // Paper - decompile fix
        """);
    }
}
