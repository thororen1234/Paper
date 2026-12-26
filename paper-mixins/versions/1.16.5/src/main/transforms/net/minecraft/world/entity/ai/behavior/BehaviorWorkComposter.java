package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorWorkComposter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BehaviorWorkComposter/a(WorldServer, EntityVillager)", "after BehaviorWorkComposter/a(WorldServer, EntityVillager)/modifiers", """
            protected void doWork(WorldServer worldserver, EntityVillager entityvillager) { // PAIL
        """);
        source.replace("BehaviorWorkComposter/a(WorldServer, EntityVillager, GlobalPos, IBlockData)/call d", """
                    iblockdata = BlockComposter.d(iblockdata, (World) worldserver, blockposition, entityvillager); // CraftBukkit
        """);
        source.replace("after BehaviorWorkComposter/a(WorldServer, EntityVillager, GlobalPos, IBlockData)/l1", "before BehaviorWorkComposter/a(WorldServer, EntityVillager, GlobalPos, IBlockData)/if [4/4]", """
                                iblockdata1 = BlockComposter.a(iblockdata1, worldserver, itemstack, blockposition, entityvillager); // CraftBukkit
        """);
    }
}
