package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPumpkin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access EnumDirection", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before BlockPumpkin", """
        import io.papermc.paper.event.block.PlayerShearBlockEvent; // Paper - PlayerShearBlockEvent namespace conflicts

        """);
        source.insert("before BlockPumpkin/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/enumdirection", """
                        // Paper start - Add PlayerShearBlockEvent
                        PlayerShearBlockEvent event = new PlayerShearBlockEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), MCUtil.toBukkitBlock(world, blockposition), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (enumhand == EnumHand.OFF_HAND ? org.bukkit.inventory.EquipmentSlot.OFF_HAND : org.bukkit.inventory.EquipmentSlot.HAND), new java.util.ArrayList<>());
                        event.getDrops().add(org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(new ItemStack(Items.PUMPKIN_SEEDS, 4)));
                        if (!event.callEvent()) {
                            return EnumInteractionResult.PASS;
                        }
                        // Paper end
        """);
        source.replace("after BlockPumpkin/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call set", "after BlockPumpkin/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call getX", """
                        // Paper start - Add PlayerShearBlockEvent
                        for (org.bukkit.inventory.ItemStack item : event.getDrops()) {
                        EntityItem entityitem = new EntityItem(world, (double) blockposition.getX() + 0.5D + (double) enumdirection1.getAdjacentX() * 0.65D, (double) blockposition.getY() + 0.1D, (double) blockposition.getZ() + 0.5D + (double) enumdirection1.getAdjacentZ() * 0.65D, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(item));
                        // Paper end
        """);
        source.insert("before BlockPumpkin/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/call damage", """
                        } // Paper - Add PlayerShearBlockEvent
        """);
    }
}
