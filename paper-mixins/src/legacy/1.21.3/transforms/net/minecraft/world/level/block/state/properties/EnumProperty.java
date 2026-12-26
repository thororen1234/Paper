package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EnumProperty", "after EnumProperty/use Enum", """
        public final class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess<T> { // Paper - optimise blockstate property access
        """);
        source.insert("before EnumProperty/<init>(String, Class<T>, List<T>)", """
            // Paper start - optimise blockstate property access
            private int[] idLookupTable;

            @Override
            public final int moonrise$getIdFor(final T value) {
                final Class<T> target = this.getValueClass();
                return ((value.getClass() != target && value.getDeclaringClass() != target)) ? -1 : this.idLookupTable[value.ordinal()];
            }

            private void init() {
                final java.util.Collection<T> values = this.getPossibleValues();
                final Class<T> clazz = this.getValueClass();

                int id = 0;
                this.idLookupTable = new int[clazz.getEnumConstants().length];
                Arrays.fill(this.idLookupTable, -1);
                final T[] byId = (T[])java.lang.reflect.Array.newInstance(clazz, values.size());

                for (final T value : values) {
                    final int valueId = id++;
                    this.idLookupTable[value.ordinal()] = valueId;
                    byId[valueId] = value;
                }

                this.moonrise$setById(byId);
            }
            // Paper end - optimise blockstate property access

        """);
        source.insert("tail EnumProperty/<init>(String, Class<T>, List<T>)", """
                this.init(); // Paper - optimise blockstate property access
        """);
        //? if >= 1.21.4 {
        source.replace("before EnumProperty/equals(Object)", "after EnumProperty/equals(Object)/other", """
            public boolean equals_unused(Object other) { // Paper - Perf: Optimize hashCode/equals
        """);
        //?} else {
        /*source.replace("before EnumProperty/equals(Object)", "after EnumProperty/equals(Object)/object", """
            public boolean equals_unused(Object object) { // Paper - Perf: Optimize hashCode/equals
        """);
        *///?}
    }
}
