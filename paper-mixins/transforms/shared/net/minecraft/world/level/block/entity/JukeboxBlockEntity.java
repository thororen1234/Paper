package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JukeboxBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before JukeboxBlockEntity/SONG_ITEM_TAG_ID", """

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
            public org.bukkit.@org.jspecify.annotations.Nullable Location getLocation() {
                if (this.level == null) return null;
                return org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.worldPosition, this.level);
            }
            // CraftBukkit end

        """);
        source.insert("before JukeboxBlockEntity/setTheItem(ItemStack)/call isEmpty", "        if (this.level == null) return; // Paper - for unplaced block state\n");
        source.replace("JukeboxBlockEntity/getMaxStackSize()/return", "        return this.maxStack; // CraftBukkit\n");
        source.replace("JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)/itemStack", """
            public void setSongItemWithoutPlaying(final ItemStack itemStack, final long ticksSinceSongStarted) { // CraftBukkit - passed ticks since song started
        """);
        source.replace("before JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)/call ifPresent", "after JukeboxBlockEntity/setSongItemWithoutPlaying(ItemStack)/call getBlock", """
                this.jukeboxSongPlayer.song = null; // CraftBukkit - reset
                JukeboxSong.fromStack(itemStack).ifPresent(song -> this.jukeboxSongPlayer.setSongWithoutPlaying((Holder<JukeboxSong>)song, ticksSinceSongStarted)); // CraftBukkit - passed ticks since song started
                // CraftBukkit start - add null check for level
                if (this.level != null) {
                    this.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
                }
                // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("JukeboxBlockEntity/advancePlaylist(Container, int)/container", """
                private void advancePlaylist(final Container container, final int newPosition, final boolean replayCurrentSongOtherwise) { // Paper - Add JukeboxPlaylistAdvanceEvent
            """);
            source.insert("before JukeboxBlockEntity/advancePlaylist(Container, int)/call setItem", """
                    // Paper start - Add JukeboxPlaylistAdvanceEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callJukeboxPlaylistAdvanceEvent(this, container, newPosition, recordItem)) {
                        if (replayCurrentSongOtherwise) {
                            this.replayCurrentSong();
                        }
                        return;
                    }
                    // Paper end - Add JukeboxPlaylistAdvanceEvent
            """);
            source.replace("JukeboxBlockEntity/tryToAdvancePlaylist(boolean)/call advancePlaylist", """
                            .ifPresentOrElse(newPosition -> this.advancePlaylist(container, newPosition, replayCurrentSongOtherwise), replayCurrentSongOtherwise ? this::replayCurrentSong : () -> {}); // Paper - Add JukeboxPlaylistAdvanceEvent
            """);
        }
    }
}
