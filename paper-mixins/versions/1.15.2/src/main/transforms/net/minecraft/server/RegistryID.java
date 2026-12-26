package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegistryID implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegistryID/a", "after RegistryID/b", """
            private K[] b; // Paper - diff below
        """);
        source.replace("after RegistryID/c", "after RegistryID/d", """
            private K[] d; // Paper - diff below
        """);
        source.insert("after RegistryID/f", """
            private java.util.BitSet usedIds; // Paper
            // Paper start
            public void removeValue(K value) {
                removeValue(value, this.b);
                removeValue(value, this.d);
                rehash(this.b.length);
            }
            public void removeValue(K value, K[] arr) {
                for (int i = 0; i < arr.length; i++) {
                    K k = arr[i];
                    if (k == value) {
                        arr[i] = null;
                    }
                }
            }
        """);
        source.replace("after RegistryID/<init>(int)/divide", "after RegistryID/<init>(int)/access b", """
                this.b = (K[]) (new Object[i]); // Paper - decompile fix
        """);
        source.replace("after RegistryID/<init>(int)/access c", "tail RegistryID/<init>(int)", """
                this.d = (K[]) (new Object[i]); // Paper - decompile fix
                this.usedIds = new java.util.BitSet(); // Paper
        """);
        source.insert("head RegistryID/c()", """
                // Paper start
                /*
        """);
        source.insert("after RegistryID/c()/while_loop", """
                */
                this.e = this.usedIds.nextClearBit(0);
                // Paper end
        """);
        source.insert("before RegistryID/d(int)", """
            private void rehash(int i) { d(i); } // Paper - OBFHELPER
        """);
        source.replace("RegistryID/d(int)/type_cast [1/2]", """
                this.b = (K[]) (new Object[i]); // Paper - decompile fix
        """);
        source.replace("RegistryID/d(int)/access d", """
                this.d = (K[]) (new Object[i]); // Paper - decompile fix
        """);
        source.insert("after RegistryID/d(int)/access f", """
                this.usedIds.clear(); // Paper
        """);
        source.insert("after RegistryID/a(K, int)/assignment [5/5]", """
                this.usedIds.set(i); // Paper
        """);
        source.insert("tail RegistryID/a()", """
                this.usedIds.clear(); // Paper
        """);
    }
}
