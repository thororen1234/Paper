package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockNote implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("BlockNote/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/call play", """
                        this.play(world, blockposition, iblockdata); // CraftBukkit
                        iblockdata = world.getType(blockposition); // CraftBukkit - SPIGOT-5617: update in case changed in event
        """);
        //?} else if >= 1.14.4 {
        /*source.replace("BlockNote/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/call play", """
                        this.play(world, blockposition, iblockdata); // CraftBukkit
        """);
        *///?} else {
        /*source.replace("BlockNote/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition)/call play", """
                        this.play(world, blockposition, iblockdata); // CraftBukkit
        """);
        *///?}
        source.replace("before BlockNote/play(World, BlockPosition)", "head BlockNote/play(World, BlockPosition)", """
            private void play(World world, BlockPosition blockposition, IBlockData data) { // CraftBukkit
        """);
        source.replace("after BlockNote/play(World, BlockPosition)/call up", "after BlockNote/play(World, BlockPosition)/int_literal", """
                    // CraftBukkit start
                    org.bukkit.event.block.NotePlayEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNotePlayEvent(world, blockposition, data.get(BlockNote.INSTRUMENT), data.get(BlockNote.NOTE));
                    if (!event.isCancelled()) {
                        world.playBlockAction(blockposition, this, 0, 0);
                    }
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.14.4 {
            "BlockNote/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call play",
            //?} else {
            /*"BlockNote/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, EnumDirection, float, float, float)/call play",
            *///?}
            """
                    this.play(world, blockposition, iblockdata); // CraftBukkit
        """);
        source.replace("before BlockNote/attack(IBlockData, World, BlockPosition, EntityHuman)/call play", "before BlockNote/attack(IBlockData, World, BlockPosition, EntityHuman)/call a", """
                    this.play(world, blockposition, iblockdata); // CraftBukkit
        """);
    }
}
