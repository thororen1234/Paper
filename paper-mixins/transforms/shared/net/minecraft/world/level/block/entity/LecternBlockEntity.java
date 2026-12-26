package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LecternBlockEntity/use Container", """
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
                public void setMaxStackSize(int size) {
                    this.maxStack = size;
                }

                @Override
                public org.bukkit.@Nullable Location getLocation() {
                    if (LecternBlockEntity.this.level == null) return null;
                    return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(LecternBlockEntity.this.worldPosition, LecternBlockEntity.this.level);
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
        source.insert("after LecternBlockEntity/anonymous/setItem(int, ItemStack)/slot", """
                    // CraftBukkit start
                    if (slot == 0) {
                        LecternBlockEntity.this.setBook(itemStack);
                        if (LecternBlockEntity.this.getLevel() != null && LecternBlockEntity.this.real) { // Paper - don't update the block for fake block entities
                            LecternBlock.resetBookState(null, LecternBlockEntity.this.getLevel(), LecternBlockEntity.this.getBlockPos(), LecternBlockEntity.this.getBlockState(), LecternBlockEntity.this.hasBook());
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("LecternBlockEntity/anonymous/getMaxStackSize()/return", "            return this.maxStack; // CraftBukkit\n");
        source.replace("LecternBlockEntity/onBookItemRemove()/call getLevel", """
                if (this.level != null && this.real) LecternBlock.resetBookState(null, this.getLevel(), this.getBlockPos(), this.getBlockState(), false); // Paper - don't update the block for fake block entities
        """);
        source.replace("LecternBlockEntity/setPage(int)/call getLevel", """
                    if (this.level != null && this.real) LecternBlock.signalPageChange(this.getLevel(), this.getBlockPos(), this.getBlockState()); // CraftBukkit // Paper - don't update the block for fake block entities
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
        source.replace("LecternBlockEntity/createCommandSourceStack(Player, ServerLevel)/call getServer [1/2]", """
                    ? new CommandSourceStack(this.commandSource, pos, Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, level.getServer(), player) // CraftBukkit - commandSource
        """);
        source.replace("LecternBlockEntity/createCommandSourceStack(Player, ServerLevel)/call literal", """
                        this.commandSource, pos, Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, Component.literal("Lectern"), level.getServer() // CraftBukkit - commandSource
        """);
        source.replace("LecternBlockEntity/createMenu(int, Inventory, Player)/new LecternMenu", """
                return new LecternMenu(containerId, this.bookAccess, this.dataAccess, inventory); // CraftBukkit
        """);
    }
}
