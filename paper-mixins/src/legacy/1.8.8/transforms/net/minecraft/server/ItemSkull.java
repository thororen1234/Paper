package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.9.4 {
        source.insert("before ItemSkull/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call set", """
                            // Spigot Start
                            if ( !Blocks.SKULL.canPlace( world, blockposition ) )
                            {
                                return EnumInteractionResult.FAIL;
                            }
                            // Spigot End
        """);
        //?} else {
        /*source.insert("before ItemSkull/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/call set", """
                            // Spigot Start
                            if ( !Blocks.SKULL.canPlace( world, blockposition ) )
                            {
                                return false;
                            }
                            // Spigot End
        """);
        *///?}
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
    }
}
