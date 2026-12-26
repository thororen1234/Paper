package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkullBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access NbtUtils", """
        import net.minecraft.nbt.ListTag;
        """);
        source.replace("head SkullBlockEntity/getUpdatePacket()/block", "tail SkullBlockEntity/getUpdatePacket()", """
                return ClientboundBlockEntityDataPacket.create(this, e -> sanitizeTileEntityUUID(e.getUpdateTag())); // Paper
        """);
        source.insert("after SkullBlockEntity/getUpdatePacket()", """

            // Paper start
            public static CompoundTag sanitizeTileEntityUUID(CompoundTag cmp) {
                CompoundTag owner = cmp.getCompound("Owner");
                if (!owner.isEmpty()) {
                    sanitizeUUID(owner);
                }
                return cmp;
            }

            public static void sanitizeUUID(CompoundTag owner) {
                CompoundTag properties = owner.getCompound("Properties");
                ListTag list = null;
                if (!properties.isEmpty()) {
                    list = properties.getList("textures", 10);
                }

                if (list != null && !list.isEmpty()) {
                    String textures = ((CompoundTag)list.get(0)).getString("Value");
                    if (textures != null && textures.length() > 3) {
                        UUID uuid = UUID.nameUUIDFromBytes(textures.getBytes());
                        owner.putUUID("Id", uuid);
                        return;
                    }
                }
                owner.putUUID("Id", UUID.randomUUID());
            }
            // Paper end
        """);
        source.insert("after SkullBlockEntity/updateOwnerProfile()/call setChanged", """
                    // Paper start
                }, () -> {
                    final @Nullable Level level = this.getLevel();
                    return "SkullBlockEntity at " + this.getBlockPos() + (level == null ? "" : (" in level: " + level.dimension().location()));
                    // Paper end
        """);
        source.insert("head SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)", """
                // Paper start
                updateGameprofile(owner, callback, null);
            }

            private static final boolean DEBUG_INVALID_SKULL_PROFILES = Boolean.getBoolean("Paper.debugInvalidSkullProfiles");

            public static void updateGameprofile(@Nullable GameProfile owner, Consumer<GameProfile> callback, final @Nullable java.util.function.Supplier<String> debugInfo) {
        """);
        source.insert("before SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profile", """
                    final @Nullable Throwable trace = DEBUG_INVALID_SKULL_PROFILES ? new Throwable("updateGameprofile caller debug trace") : null;
        """);
        source.replace("after SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profile", "before SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profilex", """
                        Util.PROFILE_EXECUTOR.execute(() -> { // Paper - not a good idea to use BLOCKING OPERATIONS on the worldgen executor
                            try {
                            // Paper end
        """);
        source.insert("after SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/call ifElse", """
                            // Paper start
                            } catch (final Exception ex) {
                                if (trace != null) {
                                    ex.addSuppressed(trace);
                                }
                                final String ownerMessage = "Original profile: '" + owner + "'";
                                final String debugMessage = " Run with -DPaper.debugInvalidSkullProfiles=true for further debug information.";
                                final String message = ownerMessage + (trace == null ? debugMessage : "");
                                if (debugInfo == null) {
                                    throw new RuntimeException(message, ex);
                                }
                                throw new RuntimeException(debugInfo.get() + " " + message, ex);
                            }
                            // Paper end
        """);
    }
}
