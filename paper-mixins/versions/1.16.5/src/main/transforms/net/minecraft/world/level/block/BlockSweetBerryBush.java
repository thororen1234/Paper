package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSweetBerryBush implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockSweetBerryBush", """
        // CraftBukkit start
        import java.util.Collections;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.player.PlayerHarvestBlockEvent;
        // CraftBukkit end

        """);
        source.replace("before BlockSweetBerryBush/tick(IBlockData, WorldServer, BlockPosition, Random)/if", "after BlockSweetBerryBush/tick(IBlockData, WorldServer, BlockPosition, Random)/plus", """
                if (i < 3 && random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.sweetBerryModifier) * 5)) == 0 && worldserver.getLightLevel(blockposition.up(), 0) >= 9) { // Spigot
                    CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, (IBlockData) iblockdata.set(BlockSweetBerryBush.a, i + 1), 2); // CraftBukkit
        """);
        source.insert("after BlockSweetBerryBush/a(IBlockData, World, BlockPosition, Entity)/world", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.insert("before BlockSweetBerryBush/a(IBlockData, World, BlockPosition, Entity)/float_literal", """
                            CraftEventFactory.blockDamage = CraftBlock.at(world, blockposition); // CraftBukkit
        """);
        source.insert("after BlockSweetBerryBush/a(IBlockData, World, BlockPosition, Entity)/float_literal", """
                            CraftEventFactory.blockDamage = null; // CraftBukkit
        """);
        source.replace("before BlockSweetBerryBush/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/new ItemStack", "before BlockSweetBerryBush/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/multiply", """
                    // CraftBukkit start
                    PlayerHarvestBlockEvent event = CraftEventFactory.callPlayerHarvestBlockEvent(world, blockposition, entityhuman, Collections.singletonList(new ItemStack(Items.SWEET_BERRIES, j + (flag ? 1 : 0))));
                    if (event.isCancelled()) {
                        return EnumInteractionResult.SUCCESS; // We need to return a success either way, because making it PASS or FAIL will result in a bug where cancelling while harvesting w/ block in hand places block
                    }
                    for (org.bukkit.inventory.ItemStack itemStack : event.getItemsHarvested()) {
                        a(world, blockposition, CraftItemStack.asNMSCopy(itemStack));
                    }
                    // CraftBukkit end
        """);
    }
}
