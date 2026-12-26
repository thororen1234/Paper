package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IntegerProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before IntegerProperty", "after IntegerProperty/use Integer", """
        public final class IntegerProperty extends Property<Integer> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess<Integer> { // Paper - optimise blockstate property access
        """);
        source.insert("before IntegerProperty/<init>(String, int, int)", """
            // Paper start - optimise blockstate property access
            @Override
            public final int moonrise$getIdFor(final Integer value) {
                final int val = value.intValue();
                final int ret = val - this.min;

                return ret | ((this.max - ret) >> 31);
            }

            private void init() {
                final int min = this.min;
                final int max = this.max;

                final Integer[] byId = new Integer[max - min + 1];
                for (int i = min; i <= max; ++i) {
                    byId[i - min] = Integer.valueOf(i);
                }

                this.moonrise$setById(byId);
            }
            // Paper end - optimise blockstate property access

        """);
        source.insert("tail IntegerProperty/<init>(String, int, int)", """
                this.init(); // Paper - optimise blockstate property access
        """);
        //? if >= 1.21.4 {
        source.replace("before IntegerProperty/equals(Object)", "after IntegerProperty/equals(Object)/other", """
            public boolean equals_unused(Object other) { // Paper - Perf: Optimize hashCode/equals
        """);
        //?} else {
        /*source.replace("before IntegerProperty/equals(Object)", "after IntegerProperty/equals(Object)/object", """
            public boolean equals_unused(Object object) { // Paper - Perf: Optimize hashCode/equals
        """);
        *///?}
    }
}
