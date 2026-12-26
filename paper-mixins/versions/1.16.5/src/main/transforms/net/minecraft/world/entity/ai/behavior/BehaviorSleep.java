package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorSleep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BehaviorSleep/a(WorldServer, EntityLiving)/iblockdata", """
                        IBlockData iblockdata = worldserver.getTypeIfLoaded(globalpos.getBlockPosition()); // Paper
                        if (iblockdata == null) { return false; } // Paper
        """);
    }
}
