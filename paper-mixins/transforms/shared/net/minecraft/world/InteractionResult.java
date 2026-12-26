package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InteractionResult implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("InteractionResult/Success/swingSource", """
            // Paper start - track more context in interaction result
            record PaperSuccessContext(net.minecraft.core.@Nullable BlockPos placedPos) {
                static PaperSuccessContext DEFAULT = new PaperSuccessContext(null);

                public PaperSuccessContext placedBlockAt(final net.minecraft.core.BlockPos pos) {
                    return new PaperSuccessContext(pos);
                }
            }
            record Success(InteractionResult.SwingSource swingSource, InteractionResult.ItemContext itemContext, PaperSuccessContext paperSuccessContext) implements InteractionResult {
                public InteractionResult.Success configurePaper(final java.util.function.UnaryOperator<PaperSuccessContext> context) {
                    return new InteractionResult.Success(this.swingSource, this.itemContext, context.apply(this.paperSuccessContext));
                }

                public Success(final InteractionResult.SwingSource swingSource, final InteractionResult.ItemContext itemContext) {
                    this(swingSource, itemContext, PaperSuccessContext.DEFAULT);
                }
                // Paper end - track more context in interaction result

        """);
        source.replace("InteractionResult/Success/heldItemTransformedTo(ItemStack)/new InteractionResult.Success", """
                    return new InteractionResult.Success(this.swingSource, new InteractionResult.ItemContext(true, itemStack), this.paperSuccessContext); // Paper - track more context in interaction result
        """);
        source.replace("InteractionResult/Success/withoutItem()/new InteractionResult.Success", """
                    return new InteractionResult.Success(this.swingSource, InteractionResult.ItemContext.NONE, this.paperSuccessContext); // Paper - track more context in interaction result
        """);
    }
}
