package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Map", """
        import com.destroystokyo.paper.event.block.TNTPrimeEvent; // Paper - TNTPrimeEvent
        """);
        source.insert("before access server", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after access item", """
        import net.minecraft.world.item.context.ItemActionContext;
        """);
        source.insert("after access VoxelShapes", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.block.BlockBurnEvent;
        import org.bukkit.event.block.BlockFadeEvent;
        // CraftBukkit end
        """);
        source.replace("head BlockFire/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)/block", "tail BlockFire/updateState(IBlockData, EnumDirection, IBlockData, GeneratorAccess, BlockPosition, BlockPosition)", """
                // CraftBukkit start
                if (!(generatoraccess instanceof WorldServer)) return this.canPlace(iblockdata, generatoraccess, blockposition) ? (IBlockData) this.a(generatoraccess, blockposition, (Integer) iblockdata.get(BlockFire.AGE)) : Blocks.AIR.getBlockData(); // Paper - don't fire events in world generation
                if (!this.canPlace(iblockdata, generatoraccess, blockposition)) {
                    // Suppress during worldgen
                    if (!(generatoraccess instanceof World)) {
                        return Blocks.AIR.getBlockData();
                    }
                    CraftBlockState blockState = CraftBlockState.getBlockState(generatoraccess, blockposition);
                    blockState.setData(Blocks.AIR.getBlockData());

                    BlockFadeEvent event = new BlockFadeEvent(blockState.getBlock(), blockState);
                    ((World) generatoraccess).getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        return blockState.getHandle();
                    }
                }
                return this.a(generatoraccess, blockposition, (Integer) iblockdata.get(BlockFire.AGE)); // Paper - diff on change, see "don't fire events in world generation"
                // CraftBukkit end
        """);
        source.replace("BlockFire/getPlacedState(IBlockAccess, BlockPosition)/call set", """
                            iblockdata1 = (IBlockData) iblockdata1.set(blockstateboolean, this.e(iblockaccess.getTypeIfLoaded(blockposition.shift(enumdirection)))); // Paper - prevent chunk loads
        """);
        source.replace("after BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call canPlace", "tail BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [3/18]", """
                        fireExtinguished(worldserver, blockposition); // CraftBukkit - invalid place location
        """);
        source.replace("after BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/less_than", "tail BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [4/18]", """
                        fireExtinguished(worldserver, blockposition); // CraftBukkit - extinguished by rain
        """);
        source.replace("after BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call d", "tail BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block [9/18]", """
                                    fireExtinguished(worldserver, blockposition); // CraftBukkit
        """);
        source.replace("after BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call e", "after BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call a [7/12]", """
                                fireExtinguished(worldserver, blockposition); // CraftBukkit
        """);
        source.replace("before BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call east", "after BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/call south", """
                        // CraftBukkit start - add source blockposition to burn calls
                        this.trySpread(worldserver, blockposition.east(), 300 + k, random, i, blockposition);
                        this.trySpread(worldserver, blockposition.west(), 300 + k, random, i, blockposition);
                        this.trySpread(worldserver, blockposition.down(), 250 + k, random, i, blockposition);
                        this.trySpread(worldserver, blockposition.up(), 250 + k, random, i, blockposition);
                        this.trySpread(worldserver, blockposition.north(), 300 + k, random, i, blockposition);
                        this.trySpread(worldserver, blockposition.south(), 300 + k, random, i, blockposition);
                        // CraftBukkit end
        """);
        source.insert("before BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/l1", """
                                        if (blockposition_mutableblockposition.isInvalidYLocation() || !worldserver.isLoaded(blockposition_mutableblockposition)) continue; // Paper
        """);
        source.replace("BlockFire/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/use j2", """
                                                // CraftBukkit start - Call to stop spread of fire
                                                if (worldserver.getType(blockposition_mutableblockposition).getBlock() != Blocks.FIRE) {
                                                    if (CraftEventFactory.callBlockIgniteEvent(worldserver, blockposition_mutableblockposition, blockposition).isCancelled()) {
                                                        continue;
                                                    }

                                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition_mutableblockposition, this.a(worldserver, blockposition_mutableblockposition, j2), 3); // CraftBukkit
                                                }
                                                // CraftBukkit end
        """);
        source.replace("before BlockFire/trySpread(World, BlockPosition, int, Random, int)", "after BlockFire/trySpread(World, BlockPosition, int, Random, int)/k", """
            private void trySpread(World world, BlockPosition blockposition, int i, Random random, int j, BlockPosition sourceposition) { // CraftBukkit add sourceposition
                // Paper start
                final IBlockData iblockdata = world.getTypeIfLoaded(blockposition);
                if (iblockdata == null) {
                    return;
                }
                int k = this.getBurnChance(iblockdata);
                // Paper end
        """);
        source.replace("BlockFire/trySpread(World, BlockPosition, int, Random, int)/iblockdata", """
                    //IBlockData iblockdata = world.getType(blockposition); // Paper

                    // CraftBukkit start
                    org.bukkit.block.Block theBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    org.bukkit.block.Block sourceBlock = world.getWorld().getBlockAt(sourceposition.getX(), sourceposition.getY(), sourceposition.getZ());

                    BlockBurnEvent event = new BlockBurnEvent(theBlock, sourceBlock);
                    world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("BlockFire/trySpread(World, BlockPosition, int, Random, int)/boolean_literal", """
                        if(iblockdata.getBlock() != Blocks.TNT) world.a(blockposition, false); // Paper - TNTPrimeEvent - We might be cancelling it below, move the setAir down
        """);
        source.insert("before BlockFire/trySpread(World, BlockPosition, int, Random, int)/call a [3/3]", """
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = MCUtil.toBukkitBlock(world, blockposition);
                        if (!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.FIRE, null).callEvent()) {
                            return;
                        }
                        world.setAir(blockposition, false);
                        // Paper end
        """);
        source.replace("before BlockFire/canBurn(IBlockAccess, BlockPosition)/if", "after BlockFire/canBurn(IBlockAccess, BlockPosition)/call e", """
                    if (this.e(iblockaccess.getTypeIfLoaded(blockposition.shift(enumdirection)))) { // Paper - prevent chunk loads
        """);
        source.replace("BlockFire/a(IWorldReader, BlockPosition)/iblockdata", """
                        // Paper start
                        IBlockData iblockdata = iworldreader.getTypeIfLoaded(blockposition.shift(enumdirection));
                        if (iblockdata == null) {
                            continue;
                        }
                        // Paper end
        """);
        source.replace("head BlockFire/e(IBlockData)/block", "tail BlockFire/e(IBlockData)", """
                return iblockdata != null && this.getFlameChance(iblockdata) > 0;  // Paper - iblockdata can be nullable if chunk is unloaded now
        """);
        source.replace("head BlockFire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", "before BlockFire/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call a", """
            // Paper start - ItemActionContext param
            public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag, ItemActionContext itemActionContext) {
                super.onPlace(iblockdata, world, blockposition, iblockdata1, flag, itemActionContext);
                // Paper end
        """);
    }
}
