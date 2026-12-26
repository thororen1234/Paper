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
                return new ClientboundBlockEntityDataPacket(this.worldPosition, 4, sanitizeTileEntityUUID(this.getUpdateTag())); // Paper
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
        source.replace("after SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profile", "before SkullBlockEntity/updateGameprofile(GameProfile, Consumer<GameProfile>)/profilex", """
                        Util.PROFILE_EXECUTOR.execute(() -> { // Paper - not a good idea to use BLOCKING OPERATIONS on the worldgen executor
        """);
    }
}
