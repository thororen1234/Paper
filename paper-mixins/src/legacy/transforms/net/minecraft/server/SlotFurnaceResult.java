package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SlotFurnaceResult implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.event.inventory.FurnaceExtractEvent;
        // CraftBukkit end
        """);
        //? if >= 1.12.2 {
        source.replace("SlotFurnaceResult/a", """
            private final EntityHuman a;public EntityHuman getPlayer() { return a; } // Paper OBFHELPER
        """);
        //?}
        source.insert("before SlotFurnaceResult/c(ItemStack)/while_loop", """
                    // CraftBukkit start - fire FurnaceExtractEvent
                    Player player = (Player) a.getBukkitEntity();
                    TileEntityFurnace furnace = ((TileEntityFurnace) this.inventory);
                    org.bukkit.block.Block block = a.world.getWorld().getBlockAt(furnace.position.getX(), furnace.position.getY(), furnace.position.getZ());

                    if (b != 0) {
                        FurnaceExtractEvent event = new FurnaceExtractEvent(player, block, org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(itemstack.getItem()), b, i);
                        a.world.getServer().getPluginManager().callEvent(event);
                        i = event.getExpToDrop();
                    }
                    // CraftBukkit end

        """);
        //? if >= 1.12.2 {
        source.replace("SlotFurnaceResult/c(ItemStack)/plus", """
                        this.a.world.addEntity(new EntityExperienceOrb(this.a.world, this.a.locX, this.a.locY + 0.5D, this.a.locZ + 0.5D, j, org.bukkit.entity.ExperienceOrb.SpawnReason.FURNACE, getPlayer())); // Paper
        """);
        //?}
    }
}
