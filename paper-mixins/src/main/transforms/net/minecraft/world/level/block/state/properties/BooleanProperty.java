package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BooleanProperty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BooleanProperty/use Property", """
        public final class BooleanProperty extends Property<Boolean> implements ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess<Boolean> { // Paper - optimise blockstate property access
        """);
        source.insert("before BooleanProperty/<init>(String)", """
            // Paper start - optimise blockstate property access
            private static final Boolean[] BY_ID = new Boolean[]{ Boolean.FALSE, Boolean.TRUE };

            @Override
            public final int moonrise$getIdFor(final Boolean value) {
                return value.booleanValue() ? 1 : 0;
            }
            // Paper end - optimise blockstate property access

        """);
        source.insert("after BooleanProperty/<init>(String)/call super", "        this.moonrise$setById(BY_ID); // Paper - optimise blockstate property access\n");
    }
}
