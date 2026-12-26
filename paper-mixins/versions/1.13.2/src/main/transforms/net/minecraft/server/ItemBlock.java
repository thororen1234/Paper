package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        import org.bukkit.event.block.BlockCanBuildEvent;
        // CraftBukkit end
        """);
        source.replace("ItemBlock/a(BlockActionContext)/plus", """
                        // world.a(entityhuman, blockposition, soundeffecttype.e(), SoundCategory.BLOCKS, (soundeffecttype.a() + 1.0F) / 2.0F, soundeffecttype.b() * 0.8F); // CraftBukkit - SPIGOT-1288
        """);
        source.replace("head ItemBlock/b(BlockActionContext, IBlockData)", "tail ItemBlock/b(BlockActionContext, IBlockData)", """
                // CraftBukkit start - store default return
                final World world = blockactioncontext.getWorld(); // Paper
                boolean defaultReturn = iblockdata.canPlace(world, blockactioncontext.getClickPosition()) && world.a(iblockdata, blockactioncontext.getClickPosition()) && world.checkNoVisiblePlayerCollisions(blockactioncontext.getEntity(), iblockdata.getCollisionShape(world, blockactioncontext.getClickPosition())); // Paper - Use our entity search
                org.bukkit.entity.Player player = (blockactioncontext.getEntity() instanceof EntityPlayer) ? (org.bukkit.entity.Player) blockactioncontext.getEntity().getBukkitEntity() : null;

                BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(blockactioncontext.getWorld(), blockactioncontext.getClickPosition()), player, CraftBlockData.fromData(iblockdata), defaultReturn);
                blockactioncontext.getWorld().getServer().getPluginManager().callEvent(event);

                return event.isBuildable();
                // CraftBukkit end
        """);
        source.replace("ItemBlock/a(World, EntityHuman, BlockPosition, ItemStack)/conditional_or", """
                            if (!world.isClientSide && tileentity.isFilteredNBT() && (entityhuman == null || !(entityhuman.isCreativeAndOp() || (entityhuman.abilities.canInstantlyBuild && entityhuman.getBukkitEntity().hasPermission("minecraft.nbt.place"))))) { // Spigot - add permission
        """);
    }
}
