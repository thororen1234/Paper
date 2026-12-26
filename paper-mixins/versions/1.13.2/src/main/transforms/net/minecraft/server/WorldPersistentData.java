package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldPersistentData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldPersistentData/a(Function<String, T>, String)/s", "after WorldPersistentData/a(Function<String, T>, String)/call get", """
                if ("Mineshaft_index".equals(s) || "Mineshaft".equals(s)) return null; // Paper - mineshaft is useless data
                T persistentbase = (T) this.data.get(s); // Paper - decompile fix
        """);
        source.replace("after WorldPersistentData/a(Function<String, T>, String)/call exists", "before WorldPersistentData/a(Function<String, T>, String)/call a", """
                            persistentbase = function.apply(s); // Paper - decompile fix
        """);
        source.replace("after WorldPersistentData/a(Function<String, T>, String)/call put", "before WorldPersistentData/a(Function<String, T>, String)/catch", """
                        } else this.data.put(s, NO_RESULT); // Paper
        """);
        source.replace("before WorldPersistentData/a(Function<String, T>, String)/return", "tail WorldPersistentData/a(Function<String, T>, String)", """
                return persistentbase == NO_RESULT ? null : persistentbase; // Paper
        """);
        source.insert("after WorldPersistentData/a(Function<String, T>, String)", """
            private static final PersistentBase NO_RESULT = new ForcedChunk("chunks"); // Paper
        """);
        source.insert("head WorldPersistentData/a(IDataManager, DimensionManager, String, int)", """
                if ("Mineshaft".equals(s) || "Mineshaft_index".equals(s)) return new NBTTagCompound(); // Paper
        """);
        source.insert("after WorldPersistentData/a(IDataManager, DimensionManager, String, int)/throwable1", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(throwable1); // Paper
        """);
    }
}
