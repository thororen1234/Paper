package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JukeboxBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head JukeboxBlockEntity", """

            // CraftBukkit start - add fields and methods
            public java.util.List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;
            public boolean opened;

            @Override
            public java.util.List<net.minecraft.world.item.ItemStack> getContents() {
                return java.util.Collections.singletonList(this.item);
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
            public org.bukkit.Location getLocation() {
                if (this.level == null) return null;
                return io.papermc.paper.util.MCUtil.toLocation(this.level, this.worldPosition);
            }
            // CraftBukkit end

        """);
        source.replace("head JukeboxBlockEntity/getMaxStackSize()/block", "tail JukeboxBlockEntity/getMaxStackSize()", """
                return this.maxStack; // CraftBukkit
        """);
        source.replace("head JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)", "after JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)/stack", """
            public void setSongItemWithoutPlaying(ItemStack stack, final long ticksSinceSongStarted) { // CraftBukkit - passed ticks since song started
        """);
        source.replace("before JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)/call fromStack", "after JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)/call getBlock", """
                this.jukeboxSongPlayer.song = null; // CraftBukkit - reset
                JukeboxSong.fromStack(this.level != null ? this.level.registryAccess() : org.bukkit.craftbukkit.CraftRegistry.getMinecraftRegistry(), stack) // Paper - fallback to other RegistryAccess if no level
                    .ifPresent(holder -> this.jukeboxSongPlayer.setSongWithoutPlaying((Holder<JukeboxSong>)holder, ticksSinceSongStarted)); // CraftBukkit - passed ticks since song started
                // CraftBukkit start - add null check for level
                if (this.level != null) {
                    this.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
                }
                // CraftBukkit end
        """);
    }
}
