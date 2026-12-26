package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndCrystalItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EndCrystalItem/useOn(UseOnContext)/call above", """
                    BlockPos blockposition1 = blockposition.above(); final BlockPos aboveBlockPosition = blockposition1; // Paper - OBFHELPER
        """);
        //? if >= 1.20.6 {
        source.insert("after EndCrystalItem/useOn(UseOnContext)/call isCancelled", """
                                    if (context.getPlayer() != null) context.getPlayer().containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
        //?}
        source.replace("after EndCrystalItem/useOn(UseOnContext)/not_equal_to", "after EndCrystalItem/useOn(UseOnContext)/call tryRespawn", """
                                    enderdragonbattle.tryRespawn(aboveBlockPosition); // Paper - Perf: Do crystal-portal proximity check before entity lookup
        """);
    }
}
