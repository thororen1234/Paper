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

        public class TileEntityChest extends TileEntityLootable implements IInventory { // Paper - Remove ITickable
        """);
        source.replace("after TileEntityChest/a", "after TileEntityChest/j", """
            public TileEntityChest f; // Paper - Adjacent Chest Z Neg
            public TileEntityChest g; // Paper - Adjacent Chest X Pos
            public TileEntityChest h; // Paper - Adjacent Chest X Neg
            public TileEntityChest i; // Paper - Adjacent Chest Z Pos
            public float j; // Paper - lid angle
        """);
        source.replace("after TileEntityChest/k", "after TileEntityChest/l", """
            public int l; // Paper - Number of viewers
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
        source.insert(
            //? if >= 1.10.2 {
            "head TileEntityChest/E_()",
            //?} else {
            /*"head TileEntityChest/c()",
            *///?}
            """
                // Paper - Disable all of this, just in case this does get ticked
                /*
        """);
        source.replace(
            //? if >= 1.10.2 {
            "after TileEntityChest/E_()/if [7/13]", "tail TileEntityChest/E_()",
            //?} else {
            /*"after TileEntityChest/c()/if [7/13]", "tail TileEntityChest/c()",
            *///?}
            """
                */
                // Paper end
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/if [2/2]", """
                    int oldPower = Math.max(0, Math.min(15, this.l)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/prefix_increment", """

                    // Paper start - Move chest open sound out of the tick loop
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

                        this.world.a((EntityHuman) null, d1, (double) this.position.getY() + 0.5D, d0, SoundEffects.X, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                    }
                    // Paper end

                    if (this.world == null) return; // CraftBukkit
        """);
        source.insert("after TileEntityChest/startOpen(EntityHuman)/call playBlockAction", """

                    // CraftBukkit start - Call redstone event
                    if (this.getBlock() == Blocks.TRAPPED_CHEST) {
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

                    // Paper start - Move chest close sound out of the tick loop
                    if (this.l == 0 && this.j > 0.0F || this.l > 0 && this.j < 1.0F) {
                        float f = 0.1F;

                        if (this.l > 0) {
                            this.j += f;
                        } else {
                            this.j -= f;
                        }

                        double d0 = (double) this.getPosition().getX() + 0.5D;
                        double d2 = (double) this.getPosition().getZ() + 0.5D;
                        int yLoc = this.position.getY();

                        if (this.i != null) {
                            d2 += 0.5D;
                        }

                        if (this.g != null) {
                            d0 += 0.5D;
                        }

                        this.world.a((EntityHuman) null, d0, (double) yLoc + 0.5D, d2, SoundEffects.V, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
                        this.j = 0.0F;
                    }
                    // Paper end

        """);
        source.insert("after TileEntityChest/closeContainer(EntityHuman)/int_literal", """

                    // CraftBukkit start - Call redstone event
                    if (this.getBlock() == Blocks.TRAPPED_CHEST) {
                        int newPower = Math.max(0, Math.min(15, this.l));

                        if (oldPower != newPower) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, position.getX(), position.getY(), position.getZ(), oldPower, newPower);
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before TileEntityChest/SyntheticClass_1", """
            // CraftBukkit start
            @Override
            public boolean isFilteredNBT() {
                return true;
            }
            // CraftBukkit end

        """);
    }
}
