package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "before ItemSkull/a(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call set",
            //?} else {
            /*"before ItemSkull/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call set",
            *///?}
            """
                            // Spigot Start
                            if ( !Blocks.SKULL.canPlace( world, blockposition ) )
                            {
                                return EnumInteractionResult.FAIL;
                            }
                            // Spigot End
        """);
        source.replace("before ItemSkull/a(NBTTagCompound)", "head ItemSkull/a(NBTTagCompound)", """
            public boolean a(final NBTTagCompound nbttagcompound) { // Spigot - make final
        """);
        source.replace("before ItemSkull/a(NBTTagCompound)/call b", "after ItemSkull/a(NBTTagCompound)/call set", """
                    // Spigot start
                    TileEntitySkull.b(gameprofile, new com.google.common.base.Predicate<GameProfile>() {

                        @Override
                        public boolean apply(GameProfile gameprofile) {
                            nbttagcompound.set("SkullOwner", GameProfileSerializer.serialize(new NBTTagCompound(), gameprofile));\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
                            return false;
                        }
                    });
                    // Spigot end
        """);
        source.insert("head ItemSkull/a(NBTTagCompound)/block [3/3]", """
                    // CraftBukkit start
                    NBTTagList textures = nbttagcompound.getCompound("SkullOwner").getCompound("Properties").getList("textures", 10); // Safe due to method contracts
                    for (int i = 0; i < textures.size(); i++) {
                        if (textures.get(i) instanceof NBTTagCompound && !((NBTTagCompound) textures.get(i)).hasKeyOfType("Signature", 8) && ((NBTTagCompound) textures.get(i)).getString("Value").trim().isEmpty()) {
                            nbttagcompound.remove("SkullOwner");
                            break;
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
