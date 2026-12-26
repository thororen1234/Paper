package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundCategory", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("before TileEntityChest", "head TileEntityChest", """
        // CraftBukkit start
        import net.minecraft.world.level.block.Blocks;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        public class TileEntityChest extends TileEntityLootable { // Paper - Remove ITickable
        """);
        source.insert("after TileEntityChest/j", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;
            public boolean opened;

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            @Override
            public int getMaxStackSize() {
                return maxStack;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("before TileEntityChest/tick()", "head TileEntityChest/tick()", "");
        source.replace("TileEntityChest/tick()/call a", """
            }

            public void doOpenLogic() {
                int i = this.position.getX();
                int j = this.position.getY();
                int k = this.position.getZ();

                //this.viewingCount = a(this.world, this, this.j, i, j, k, this.viewingCount); // Paper - check is faulty given our logic is called before active container set
        """);
        source.insert("after TileEntityChest/tick()/f", """

                // CraftBukkit start - If chest is forced open by API, remove a viewer due to playBlockAction() call and don't tick to prevent sound effects.
                if (opened) {
                    this.viewingCount--;
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("after TileEntityChest/tick()/if [1/6]", """
            }
        """);
        source.replace("before TileEntityChest/tick()/conditional_or", "before TileEntityChest/tick()/f1", """
            public void doCloseLogic() {
                if (this.viewingCount == 0 /* && this.a > 0.0F || this.viewingCount > 0 && this.a < 1.0F */) { // Paper - disable all but player count check
                    /* // Paper - disable animation stuff
        """);
        source.insert("after TileEntityChest/tick()/greater_than_equal", """
                    */
                    MCUtil.scheduleTask(10, () -> {
        """);
        source.replace("after TileEntityChest/tick()/access BLOCK_CHEST_CLOSE", "after TileEntityChest/tick()/if [5/6]", """
                        }, "Chest Sounds");
                    //} // Paper end
        """);
        source.insert("head TileEntityChest/playOpenSound(SoundEffect)", """
                if (!this.getBlock().contains(BlockChest.CHEST_TYPE_PROPERTY)) { return; } // Paper - this can be delayed, double check exists - Fixes GH-2074
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/if [2/2]", """
                    int oldPower = Math.max(0, Math.min(15, this.viewingCount)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("before TileEntityChest/startOpen(EntityHuman)/call onOpen", """
                    if (this.world == null) return; // CraftBukkit
                    doOpenLogic(); // Paper

                    // CraftBukkit start - Call redstone event
                    if (this.getBlock().getBlock() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.viewingCount));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position, oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("after TileEntityChest/closeContainer(EntityHuman)/parenthesized", """
                    int oldPower = Math.max(0, Math.min(15, this.viewingCount)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("before TileEntityChest/closeContainer(EntityHuman)/call onOpen", """

                    // CraftBukkit start - Call redstone event
                    doCloseLogic(); // Paper
                    if (this.getBlock().getBlock() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.viewingCount));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position, oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("after TileEntityChest/onOpen()/instance_of", "after TileEntityChest/onOpen()/int_literal", """
                    if (!opened) this.world.playBlockAction(this.position, block, 1, this.viewingCount); // CraftBukkit
        """);
        source.insert("tail TileEntityChest", """

            // CraftBukkit start
            @Override
            public boolean isFilteredNBT() {
                return false; // Paper
            }
            // CraftBukkit end
        """);
    }
}
