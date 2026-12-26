package net.minecraft.server;

public interface KeyedObject {
    MinecraftKey getMinecraftKey();
    default String getMinecraftKeyString() {
        //? if >= 1.13.2 {
        MinecraftKey key = getMinecraftKey();
        return key != null ? key.toString() : null;
        //?} else {
        /*return getMinecraftKey().toString();
        *///?}
    }
}
