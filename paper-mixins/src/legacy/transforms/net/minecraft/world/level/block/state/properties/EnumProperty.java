package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnumProperty/<init>(String, Class<T>, Collection<T>)", """
            // Paper start - optimise iblockdata state lookup
            private int[] idLookupTable;

            @Override
            public final int getIdFor(final T value) {
                return this.idLookupTable[value.ordinal()];
            }
            // Paper end - optimise iblockdata state lookup

        """);
        source.insert("tail EnumProperty/<init>(String, Class<T>, Collection<T>)", """
                // Paper start - optimise BlockState lookup
                int id = 0;
                this.idLookupTable = new int[type.getEnumConstants().length];
                java.util.Arrays.fill(this.idLookupTable, -1);
                for (final T value : this.getPossibleValues()) {
                    this.idLookupTable[value.ordinal()] = id++;
                }
                // Paper end - optimise BlockState lookup
        """);
        source.replace("before EnumProperty/equals(Object)", "after EnumProperty/equals(Object)/object", """
            public boolean equals_unused(Object object) { // Paper - Perf: Optimize hashCode/equals
        """);
    }
}
