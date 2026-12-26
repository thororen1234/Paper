package io.papermc.paper.transforms.net.minecraft.world.entity.variant;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureCheck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("StructureCheck/test(SpawnContext)/call pos", """
                    return context.level().getLevel().structureManager().getStructureWithPieceAt(context.pos(), this.requiredStructures, context.level()).isValid(); // Paper - Fix swamp hut cat generation deadlock
            """);
        } else {
            source.replace("StructureCheck/test(SpawnContext)/call pos", """
                    return context.level().getLevel().structureManager().getStructureWithPieceAt(context.pos(), this.requiredStructures, context.level()) != null; // Paper - Fix swamp hut cat generation deadlock
            """);
        }
    }
}
