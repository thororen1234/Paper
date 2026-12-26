package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use org", """
        import io.papermc.paper.event.player.PlayerBedFailEnterEvent; // Paper
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.replace("BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/use a", """
                    // CraftBukkit - moved world and biome check into EntityHuman
                    if (false && !a(world)) {
        """);
        source.insert("before BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call sleep", """
                        // CraftBukkit start
                        IBlockData finaliblockdata = iblockdata;
                        BlockPosition finalblockposition = blockposition;
                        // CraftBukkit end
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call sleep", """
                            // Paper start - PlayerBedFailEnterEvent
        """);
        source.replace("head BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/block [12/12]", "tail BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/block [12/12]", """
                                PlayerBedFailEnterEvent event = new PlayerBedFailEnterEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), PlayerBedFailEnterEvent.FailReason.VALUES[entityhuman_enumbedresult.ordinal()], org.bukkit.craftbukkit.block.CraftBlock.at(world, finalblockposition), entityhuman_enumbedresult == EntityHuman.EnumBedResult.NOT_POSSIBLE_HERE, PaperAdventure.asAdventure(entityhuman_enumbedresult.getChatComponent()));
                                if (!event.callEvent()) {
                                    return;
                                }
                                // Paper end
                            // CraftBukkit start - handling bed explosion from below here
                            if (event.getWillExplode()) { // Paper
                                this.explodeBed(finaliblockdata, world, finalblockposition);
                            } else
                            // CraftBukkit end
                            if (entityhuman_enumbedresult != null) {
                                final net.kyori.adventure.text.Component message = event.getMessage(); // Paper
                                if(message != null) entityhuman.a(PaperAdventure.asVanilla(message), true); // Paper
        """);
        source.insert("after BlockBed/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/if [8/8]", """
                            } // Paper
        """);
        source.insert("before BlockBed/a(World)", """
            // CraftBukkit start
            private EnumInteractionResult explodeBed(IBlockData iblockdata, World world, BlockPosition blockposition) {
                {
                    {
                        world.a(blockposition, false);
                        BlockPosition blockposition1 = blockposition.shift(((EnumDirection) iblockdata.get(BlockBed.FACING)).opposite());

                        if (world.getType(blockposition1).getBlock() == this) {
                            world.a(blockposition1, false);
                        }

                        world.createExplosion((Entity) null, DamageSource.a(), (ExplosionDamageCalculator) null, (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, 5.0F, true, Explosion.Effect.DESTROY);
                        return EnumInteractionResult.SUCCESS;
                    }
                }
            }
            // CraftBukkit end

        """);
        source.replace("head BlockBed/a(World)", "tail BlockBed/a(World)", """
                // CraftBukkit - moved world and biome check into EntityHuman
                return true || world.getDimensionManager().isBedWorks();
        """);
    }
}
