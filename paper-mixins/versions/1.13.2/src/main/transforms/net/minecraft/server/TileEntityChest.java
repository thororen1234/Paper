package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end
        """);
        source.replace("before TileEntityChest", "head TileEntityChest", """
        public class TileEntityChest extends TileEntityLootable { // Paper - Remove ITickable
        """);
        source.insert("after TileEntityChest/k", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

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

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("after TileEntityChest/load(NBTTagCompound)/int_literal", "after TileEntityChest/load(NBTTagCompound)/call getString", """
                    this.i = MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound); // Paper - Catch ParseException
        """);
        source.replace("head TileEntityChest/getMaxStackSize()", "tail TileEntityChest/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("before TileEntityChest/tick()/f", """
                // Paper start
            }
            private void doOpenLogic() {
        """);
        source.replace("after TileEntityChest/tick()/f", "after TileEntityChest/tick()/remainder", """
                int i = this.position.getX();
                int j = this.position.getY();
                int k = this.position.getZ();
                if (false && !this.world.isClientSide && this.f != 0 && (this.k + i + j + k) % 200 == 0) { // Paper - disable block
                    // Paper end
        """);
        source.replace("before TileEntityChest/tick()/access e", "before TileEntityChest/tick()/access BLOCK_CHEST_OPEN", """
                if (this.f == 1 && this.a == 0.0F) { // check == 1 instead of > 0, first open
        """);
        source.insert("after TileEntityChest/tick()/if [4/9]", """
                // Paper start
            }
            private void doCloseLogic() {
                this.e = this.a;
                // Paper end
        """);
        source.replace("before TileEntityChest/tick()/if [5/9]", "before TileEntityChest/tick()/f1", """
                if (this.f == 0/* && this.a > 0.0F || this.f > 0 && this.a < 1.0F*/) { // Paper disable all but player count check
                    /* // Paper disable animation stuff
        """);
        source.insert("before TileEntityChest/tick()/greater_than_equal", """

        """);
        source.replace("after TileEntityChest/tick()/greater_than_equal", "after TileEntityChest/tick()/if [8/9]", """
                    */
                        // add some delay
                        MCUtil.scheduleTask(10, () -> {
                            if (this.f == 0) this.a(SoundEffects.BLOCK_CHEST_CLOSE);
                        });
                    // } // Paper end
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/if [2/2]", """
                    int oldPower = Math.max(0, Math.min(15, this.f)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("before TileEntityChest/startOpen(EntityHuman)/call p", """
                    if (this.world == null) return; // CraftBukkit
                    doOpenLogic(); // Paper

                    // CraftBukkit start - Call redstone event
                    if (this.getBlock() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.f));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position, oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("after TileEntityChest/closeContainer(EntityHuman)/parenthesized", """
                    int oldPower = Math.max(0, Math.min(15, this.f)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("before TileEntityChest/closeContainer(EntityHuman)/call p", """

                    // CraftBukkit start - Call redstone event
                    doCloseLogic(); // Paper
                    if (this.getBlock() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.f));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position, oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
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
