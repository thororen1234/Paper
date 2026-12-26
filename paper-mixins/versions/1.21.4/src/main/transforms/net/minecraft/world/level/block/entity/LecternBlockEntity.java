package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LecternBlockEntity/bookAccess", "after LecternBlockEntity/use Container", """
            // CraftBukkit start - add fields and methods
            public final Container bookAccess = new LecternInventory();
            public class LecternInventory implements Container {
                public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
                private int maxStack = 1;

                @Override
                public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                    return java.util.List.of(LecternBlockEntity.this.book);
                }

                @Override
                public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    this.transaction.add(player);
                }

                @Override
                public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    this.transaction.remove(player);
                }

                @Override
                public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                    return this.transaction;
                }

                @Override
                public void setMaxStackSize(int i) {
                    this.maxStack = i;
                }

                @Override
                public org.bukkit.Location getLocation() {
                    if (LecternBlockEntity.this.level == null) return null;
                    return io.papermc.paper.util.MCUtil.toLocation(LecternBlockEntity.this.level, LecternBlockEntity.this.worldPosition);
                }

                @Override
                public org.bukkit.inventory.InventoryHolder getOwner() {
                    return LecternBlockEntity.this.getOwner();
                }

                public LecternBlockEntity getLectern() {
                    return LecternBlockEntity.this;
                }
                // CraftBukkit end

        """);
        source.insert("tail LecternBlockEntity/anonymous/setItem(int, ItemStack)", """
                    // CraftBukkit start
                    if (slot == 0) {
                        LecternBlockEntity.this.setBook(stack);
                        if (LecternBlockEntity.this.getLevel() != null) {
                            LecternBlock.resetBookState(null, LecternBlockEntity.this.getLevel(), LecternBlockEntity.this.getBlockPos(), LecternBlockEntity.this.getBlockState(), LecternBlockEntity.this.hasBook());
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("head LecternBlockEntity/anonymous/getMaxStackSize()/block", "tail LecternBlockEntity/anonymous/getMaxStackSize()", """
                    return this.maxStack; // CraftBukkit
        """);
        source.replace("LecternBlockEntity/setPage(int)/call getLevel", """
                    if (this.level != null) LecternBlock.signalPageChange(this.getLevel(), this.getBlockPos(), this.getBlockState()); // CraftBukkit
        """);
        source.insert("before LecternBlockEntity/createCommandSourceStack(Player, ServerLevel)", """
            // CraftBukkit start
            private final CommandSource commandSource = new CommandSource() {

                @Override
                public void sendSystemMessage(Component message) {
                }

                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack commandSourceStack) {
                    return commandSourceStack.getEntity() != null
                        ? commandSourceStack.getEntity().getBukkitEntity()
                        : new org.bukkit.craftbukkit.command.CraftBlockCommandSender(commandSourceStack, LecternBlockEntity.this);
                }

                @Override
                public boolean acceptsSuccess() {
                    return false;
                }

                @Override
                public boolean acceptsFailure() {
                    return false;
                }

                @Override
                public boolean shouldInformAdmins() {
                    return false;
                }
            };
            // CraftBukkit end
        """);
        source.replace("before LecternBlockEntity/createCommandSourceStack(Player, ServerLevel)/return", "tail LecternBlockEntity/createCommandSourceStack(Player, ServerLevel)", """
                return new CommandSourceStack(this.commandSource, vec3, Vec2.ZERO, level, 2, string, component, level.getServer(), player); // CraftBukkit - commandSource
        """);
        source.replace("head LecternBlockEntity/createMenu(int, Inventory, Player)/block", "tail LecternBlockEntity/createMenu(int, Inventory, Player)", """
                return new LecternMenu(containerId, this.bookAccess, this.dataAccess, playerInventory); // CraftBukkit
        """);
    }
}
