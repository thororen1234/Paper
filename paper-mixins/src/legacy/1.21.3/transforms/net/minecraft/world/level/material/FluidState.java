package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FluidState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before FluidState", "after FluidState/use StateHolder", """
        public final class FluidState extends StateHolder<Fluid, FluidState> implements ca.spottedleaf.moonrise.patches.fluid.FluidFluidState { // Paper - fluid method optimisations
        """);
        source.insert("after FluidState/AMOUNT_FULL", """
            protected final boolean isEmpty; // Paper - Perf: moved from isEmpty()

            // Paper start - fluid method optimisations
            private int amount;
            //private boolean isEmpty;
            private boolean isSource;
            private float ownHeight;
            private boolean isRandomlyTicking;
            private BlockState legacyBlock;

            @Override
            public final void moonrise$initCaches() {
                this.amount = this.getType().getAmount((FluidState)(Object)this);
                //this.isEmpty = this.getType().isEmpty();
                this.isSource = this.getType().isSource((FluidState)(Object)this);
                this.ownHeight = this.getType().getOwnHeight((FluidState)(Object)this);
                this.isRandomlyTicking = this.getType().isRandomlyTicking();
            }
            // Paper end - fluid method optimisations
        """);
        source.insert("tail FluidState/<init>(Fluid, Reference2ObjectArrayMap<Property<?>, Comparable<?>>, MapCodec<FluidState>)",
        //? if >= 1.21.4 {
            """
                this.isEmpty = owner.isEmpty(); // Paper - Perf: moved from isEmpty()
        """);
        //?} else {
        /*    """
                this.isEmpty = fluid.isEmpty(); // Paper - Perf: moved from isEmpty()
        """);
        *///?}
        source.replace("head FluidState/isSource()", "tail FluidState/isSource()", """
                return this.isSource; // Paper - fluid method optimisations
        """);
        source.replace("head FluidState/isSourceOfType(Fluid)", "tail FluidState/isSourceOfType(Fluid)", """
                return this.isSource && this.owner == fluid;  // Paper - fluid method optimisations
        """);
        source.replace("head FluidState/isEmpty()", "tail FluidState/isEmpty()", """
                return this.isEmpty; // Paper - Perf: moved into constructor
        """);
        source.replace("head FluidState/getOwnHeight()", "tail FluidState/getOwnHeight()", """
                return this.ownHeight; // Paper - fluid method optimisations
        """);
        source.replace("head FluidState/getAmount()", "tail FluidState/getAmount()", """
                return this.amount; // Paper - fluid method optimisations
        """);
        source.replace("head FluidState/isRandomlyTicking()", "tail FluidState/isRandomlyTicking()", """
                return this.isRandomlyTicking; // Paper - fluid method optimisations
        """);
        source.replace("head FluidState/createLegacyBlock()", "tail FluidState/createLegacyBlock()", """
                // Paper start - fluid method optimisations
                if (this.legacyBlock != null) {
                    return this.legacyBlock;
                }
                return this.legacyBlock = this.getType().createLegacyBlock((FluidState)(Object)this);
                // Paper end - fluid method optimisations
        """);
    }
}
