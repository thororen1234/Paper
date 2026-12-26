package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.18.2 {
        /*source.insert("before access Map", """
        import java.util.Iterator;
        """);
        *///?}
        source.insert("before EnumProperty/<init>(String, Class<T>, Collection<T>)", """
            // Paper start - optimise iblockdata state lookup
            private int[] idLookupTable;

            @Override
            public final int getIdFor(final T value) {
                return this.idLookupTable[value.ordinal()];
            }
            // Paper end - optimise iblockdata state lookup

        """);
        //? if < 1.18.2 {
        /*source.insert("after EnumProperty/<init>(String, Class<T>, Collection<T>)/assignment", """
                Iterator<T> iterator = values.iterator(); // Paper - decompile fix
        """);
        *///?}
        source.insert("tail EnumProperty/<init>(String, Class<T>, Collection<T>)", """
                // Paper start - optimise iblockdata state lookup
                int id = 0;
                this.idLookupTable = new int[type.getEnumConstants().length];
                java.util.Arrays.fill(this.idLookupTable, -1);
                for (final T value : this.getPossibleValues()) {
                    this.idLookupTable[value.ordinal()] = id++;
                }
                // Paper end - optimise iblockdata state lookup
        """);
        source.replace("before EnumProperty/equals(Object)", "after EnumProperty/equals(Object)/object", """
            public boolean equals_unused(Object object) { // Paper
        """);
    }
}
