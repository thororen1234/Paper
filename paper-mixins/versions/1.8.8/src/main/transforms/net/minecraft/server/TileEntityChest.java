package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityChest", "head TileEntityChest", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        // CraftBukkit end

        public class TileEntityChest extends TileEntityContainer implements IInventory { // PaperSpigot - remove IUpdatePlayerListBox
        """);
        source.replace("after TileEntityChest/a", "after TileEntityChest/j", """
            public TileEntityChest f; // PaperSpigot - adjacentChestZNeg
            public TileEntityChest g; // PaperSpigot - adjacentChestXPos
            public TileEntityChest h; // PaperSpigot - adjacentChestXNeg
            public TileEntityChest i; // PaperSpigot - adjacentChestZPos
            public float j; // PaperSpigot - lidAngle
        """);
        source.replace("after TileEntityChest/k", "after TileEntityChest/l", """
            public int l; // PaperSpigot - numPlayersUsing
        """);
        source.insert("head TileEntityChest/<init>()", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public ItemStack[] getContents() {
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
        source.replace("head TileEntityChest/getMaxStackSize()", "tail TileEntityChest/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.insert("head TileEntityChest/a(EntityHuman)", """
                if (this.world == null) return true; // CraftBukkit
        """);
        source.insert("head TileEntityChest/c()", """
                // PaperSpigot - Move chest sounds out of the tick loop
                /*
        """);
        source.replace("after TileEntityChest/c()/if [7/13]", "tail TileEntityChest/c()", """
                */
                // PaperSpigot end
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/if [2/2]", """
                    int oldPower = Math.max(0, Math.min(15, this.l)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/prefix_increment", """
                    if (this.world == null) return; // CraftBukkit

                    // PaperSpigot start - Move chest open sound out of the tick loop
                    this.m();

                    if (this.l > 0 && this.j == 0.0F && this.f == null && this.h == null) {
                        this.j = 0.7F;

                        double d0 = (double) this.position.getZ() + 0.5D;
                        double d1 = (double) this.position.getX() + 0.5D;

                        if (this.i != null) {
                            d0 += 0.5D;
                        }

                        if (this.g != null) {
                            d1 += 0.5D;
                        }

                        this.world.makeSound(d1, (double) this.position.getY() + 0.5D, d0, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                    }
                    // PaperSpigot end

        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/call playBlockAction", """

                    // CraftBukkit start - Call redstone event
                    if (this.w() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.l));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position.getX(), position.getY(), position.getZ(), oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("after TileEntityChest/closeContainer(EntityHuman)/instance_of", """
                    int oldPower = Math.max(0, Math.min(15, this.l)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("before TileEntityChest/closeContainer(EntityHuman)/int_literal", """
                    if (this.world == null) return; // CraftBukkit

                    // PaperSpigot start - Move chest close sound handling out of the tick loop
                    if (this.l == 0 && this.j > 0.0F || this.l > 0 && this.j < 1.0F) {
                        float f = 0.1F;

                        if (this.l > 0) {
                            this.j += f;
                        } else {
                            this.j -= f;
                        }

                        double d0 = (double) this.getPosition().getX() + 0.5D;
                        double d2 = (double) this.getPosition().getZ() + 0.5D;

                        if (this.i != null) {
                            d2 += 0.5D;
                        }

                        if (this.g != null) {
                            d0 += 0.5D;
                        }

                        this.world.makeSound(d0, (double) this.getPosition().getY() + 0.5D, d2, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                        this.j = 0.0F;
                    }
                    // PaperSpigot end

        """);
        source.insert("after TileEntityChest/closeContainer(EntityHuman)/int_literal", """

                    // CraftBukkit start - Call redstone event
                    if (this.w() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.l));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position.getX(), position.getY(), position.getZ(), oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before TileEntityChest/SyntheticClass_1", """
            // CraftBukkit start
            // PAIL
            @Override
            public boolean F() {
                return true;
            }
            // CraftBukkit end

        """);
    }
}
