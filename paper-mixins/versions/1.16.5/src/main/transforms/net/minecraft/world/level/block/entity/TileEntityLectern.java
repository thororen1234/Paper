package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityLectern implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntityLectern", "head TileEntityLectern", """
        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.Arrays;
        import java.util.List;
        import java.util.UUID;
        import org.bukkit.Location;
        import org.bukkit.block.Lectern;
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.inventory.InventoryHolder;
        // CraftBukkit end
        """);
        source.replace("before TileEntityLectern/inventory", "before TileEntityLectern/anonymous/getSize()", """
        public class TileEntityLectern extends TileEntity implements Clearable, ITileInventory, ICommandListener { // CraftBukkit - ICommandListener

            // CraftBukkit start - add fields and methods
            public final IInventory inventory = new LecternInventory();
            public class LecternInventory implements IInventory {

                public List<HumanEntity> transaction = new ArrayList<>();
                private int maxStack = 1;

                @Override
                public List<ItemStack> getContents() {
                    return Arrays.asList(book);
                }

                @Override
                public void onOpen(CraftHumanEntity who) {
                    transaction.add(who);
                }

                @Override
                public void onClose(CraftHumanEntity who) {
                    transaction.remove(who);
                }

                @Override
                public List<HumanEntity> getViewers() {
                    return transaction;
                }

                @Override
                public void setMaxStackSize(int i) {
                    maxStack = i;
                }

                @Override
                public Location getLocation() {
                    return new Location(world.getWorld(), position.getX(), position.getY(), position.getZ());
                }

                @Override
                public InventoryHolder getOwner() {
                    return (Lectern) TileEntityLectern.this.getOwner();
                }

                public TileEntityLectern getLectern() {
                    return TileEntityLectern.this;
                }
                // CraftBukkit end

        """);
        source.replace("head TileEntityLectern/anonymous/setItem(int, ItemStack)", "after TileEntityLectern/anonymous/setItem(int, ItemStack)", """
                // CraftBukkit start
                public void setItem(int i, ItemStack itemstack) {
                    if (i == 0) {
                        TileEntityLectern.this.setBook(itemstack);
                        if (TileEntityLectern.this.getWorld() != null) {
                            BlockLectern.setHasBook(TileEntityLectern.this.getWorld(), TileEntityLectern.this.getPosition(), TileEntityLectern.this.getBlock(), TileEntityLectern.this.hasBook());
                        }
                    }
                }
                // CraftBukkit end
        """);
        source.replace("head TileEntityLectern/anonymous/getMaxStackSize()/block", "tail TileEntityLectern/anonymous/getMaxStackSize()", """
                    return maxStack; // CraftBukkit
        """);
        source.replace("TileEntityLectern/setPage(int)/call a", """
                    if (this.world != null) BlockLectern.a(this.getWorld(), this.getPosition(), this.getBlock()); // CraftBukkit
        """);
        source.insert("before TileEntityLectern/a(EntityHuman)", """
            // CraftBukkit start
            @Override
            public void sendMessage(IChatBaseComponent ichatbasecomponent, UUID uuid) {
            }

            @Override
            public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return wrapper.getEntity() != null ? wrapper.getEntity().getBukkitSender(wrapper) : new org.bukkit.craftbukkit.command.CraftBlockCommandSender(wrapper, this);
            }

            @Override
            public boolean shouldSendSuccess() {
                return false;
            }

            @Override
            public boolean shouldSendFailure() {
                return false;
            }

            @Override
            public boolean shouldBroadcastCommands() {
                return false;
            }

            // CraftBukkit end
        """);
        source.replace("before TileEntityLectern/a(EntityHuman)/return", "tail TileEntityLectern/a(EntityHuman)", """
                // CraftBukkit - this
                return new CommandListenerWrapper(this, vec3d, Vec2F.a, (WorldServer) this.world, 2, s, (IChatBaseComponent) object, this.world.getMinecraftServer(), entityhuman);
        """);
        source.replace("after TileEntityLectern/createMenu(int, PlayerInventory, EntityHuman)/i", "tail TileEntityLectern/createMenu(int, PlayerInventory, EntityHuman)", """
                return new ContainerLectern(i, this.inventory, this.containerProperties, playerinventory); // CraftBukkit
        """);
    }
}
