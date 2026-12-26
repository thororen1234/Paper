package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSkullPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemSkullPlayer/b(NBTTagCompound)/assignment", "after ItemSkullPlayer/b(NBTTagCompound)/call set", """
                    // Spigot start
                    TileEntitySkull.b(gameprofile, new com.google.common.base.Predicate<GameProfile>() {

                        @Override
                        public boolean apply(GameProfile gameprofile) {
                            nbttagcompound.set("SkullOwner", GameProfileSerializer.serialize(new NBTTagCompound(), gameprofile));
                            return false;
                        }
                    }, false);
                    // Spigot end
        """);
        source.insert("head ItemSkullPlayer/b(NBTTagCompound)/block [3/3]", """
                    // CraftBukkit start
                    // Paper start - clean up old duplicated properties
                    NBTTagCompound properties = nbttagcompound.getCompound("SkullOwner").getCompound("Properties");
                    for (String key : properties.getKeys()) {
                        net.minecraft.nbt.NBTTagList values = properties.getList(key, 10);
                        if (values.size() > 1) {
                            net.minecraft.nbt.NBTBase texture = values.get(values.size() - 1);
                            values = new net.minecraft.nbt.NBTTagList();
                            values.add(texture);
                            properties.set(key, values);
                        }
                    }
                    // Paper end
                    net.minecraft.nbt.NBTTagList textures = nbttagcompound.getCompound("SkullOwner").getCompound("Properties").getList("textures", 10); // Safe due to method contracts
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
