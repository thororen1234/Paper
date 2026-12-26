package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDispenser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockDispenser/block", "head BlockDispenser/block", """
            public static final Map<Item, IDispenseBehavior> REGISTRY = (Map) SystemUtils.a((new Object2ObjectOpenHashMap()), (object2objectopenhashmap) -> { // CraftBukkit - decompile error
        """);
        source.insert("after BlockDispenser/block", """
            public static boolean eventFired = false; // CraftBukkit
        """);
        source.insert("after BlockDispenser/dispense(WorldServer, BlockPosition)/less_than", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(worldserver, blockposition)) // Paper - BlockFailedDispenseEvent is called here
        """);
        source.insert("after BlockDispenser/dispense(WorldServer, BlockPosition)/not_equal_to", """
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(worldserver, blockposition, itemstack, i)) return; // Paper - BlockPreDispenseEvent is called here
                        eventFired = false; // CraftBukkit - reset event status
        """);
    }
}
