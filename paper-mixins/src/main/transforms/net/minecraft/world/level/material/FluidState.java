package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FluidState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FluidState/use StateHolder", """
        public final class FluidState extends StateHolder<Fluid, FluidState> implements TypedInstance<Fluid>, ca.spottedleaf.moonrise.patches.fluid.FluidFluidState { // Paper - fluid method optimisations
        """);
        if (source.version().equals("26.3")) {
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

                // Paper start - optimise TypedInstance
                private final Fluid fluidOwner;
                private final Holder.Reference<Fluid> reference;
                // Paper end - optimise TypedInstance
            """);
        } else {
            source.insert("after FluidState/AMOUNT_FULL", """
                protected final boolean isEmpty; // Paper - Perf: moved from isEmpty()

                // Paper start - fluid method optimisations
                private int amount;
                //private boolean isEmpty;
                private boolean isSource;
                private boolean isFalling;
                private float ownHeight;
                private boolean isRandomlyTicking;
                private BlockState legacyBlock;

                @Override
                public final void moonrise$initCaches() {
                    this.amount = this.getType().getAmount((FluidState)(Object)this);
                    //this.isEmpty = this.getType().isEmpty();
                    this.isSource = this.getType().isSource((FluidState)(Object)this);
                    this.isFalling = this.getType().isFalling((FluidState)(Object)this);
                    this.ownHeight = this.getType().getOwnHeight((FluidState)(Object)this);
                    this.isRandomlyTicking = this.getType().isRandomlyTicking();
                }
                // Paper end - fluid method optimisations

                // Paper start - optimise TypedInstance
                private final Fluid fluidOwner;
                private final Holder.Reference<Fluid> reference;
                // Paper end - optimise TypedInstance
            """);
        }
        source.insert("after FluidState/<init>(Fluid, Property<?>[], Comparable<?>[])/call super", """
                // Paper start - optimise TypedInstance
                this.fluidOwner = owner;
                this.reference = owner.builtInRegistryHolder();
                // Paper end - optimise TypedInstance
                this.isEmpty = owner.isEmpty(); // Paper - Perf: moved from isEmpty()
        """);
        source.replace("FluidState/getType()/use this", "        return this.fluidOwner; // Paper - optimise TypedInstance\n");
        source.replace("FluidState/isSource()/call getType", "        return this.isSource; // Paper - fluid method optimisations\n");
        source.replace("FluidState/isSourceOfType(Fluid)/call isSource", """
                return this.isSource && this.owner == fluidType;  // Paper - fluid method optimisations
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("FluidState/isSourceOfType(TagKey<Fluid>)/call is", """
                    return this.isSource && this.reference.is(fluidTag); // Paper - fluid method optimisations
            """);
            source.replace("FluidState/isFalling()/call isFalling", "        return this.isFalling; // Paper - fluid method optimisations\n");
        }
        source.replace("FluidState/isEmpty()/call isEmpty", "        return this.isEmpty; // Paper - Perf: moved into constructor\n");
        source.replace("FluidState/getOwnHeight()/call getType", "        return this.ownHeight; // Paper - fluid method optimisations\n");
        source.replace("FluidState/getAmount()/call getType", "        return this.amount; // Paper - fluid method optimisations\n");
        source.replace("FluidState/isRandomlyTicking()/call getType", "        return this.isRandomlyTicking; // Paper - fluid method optimisations\n");
        source.replace("FluidState/createLegacyBlock()/call getType", """
                // Paper start - fluid method optimisations
                if (this.legacyBlock != null) {
                    return this.legacyBlock;
                }
                return this.legacyBlock = this.getType().createLegacyBlock((FluidState)(Object)this);
                // Paper end - fluid method optimisations
        """);
        source.replace("FluidState/typeHolder()/call getType", """
                return this.reference; // Paper - optimise TypedInstance
            }

            // Paper start - optimise TypedInstance
            @Override
            public final java.util.stream.Stream<net.minecraft.tags.TagKey<Fluid>> tags() {
                return this.reference.tags();
            }

            @Override
            public final boolean is(final net.minecraft.tags.TagKey<Fluid> tag) {
                return this.reference.is(tag);
            }

            @Override
            public final boolean is(final net.minecraft.core.HolderSet<Fluid> set) {
                return set.contains(this.reference);
            }

            @Override
            public final boolean is(final Fluid rawType) {
                return this.fluidOwner == rawType;
            }

            @Override
            public final boolean is(final Holder<Fluid> type) {
                return this.reference == type;
            }

            @Override
            public final boolean is(final net.minecraft.resources.ResourceKey<Fluid> type) {
                return this.reference.is(type);
        """);
        source.insert("after FluidState/typeHolder()", "    // Paper end - optimise TypedInstance\n");
    }
}
