package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.9.4 {
            "before ItemDoor/a(World, BlockPosition, EnumDirection, Block, boolean)/access LOWER", "tail ItemDoor/a(World, BlockPosition, EnumDirection, Block, boolean)",
            //?} else {
            /*"before ItemDoor/a(World, BlockPosition, EnumDirection, Block)/access LOWER", "tail ItemDoor/a(World, BlockPosition, EnumDirection, Block)",
            *///?}
            """
                // Spigot start - update physics after the block multi place event
                world.setTypeAndData(blockposition, iblockdata.set(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER), 3);
                world.setTypeAndData(blockposition3, iblockdata.set(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER), 3);
                // world.applyPhysics(blockposition, block);
                // world.applyPhysics(blockposition3, block);
                // Spigot end
        """);
    }
}
