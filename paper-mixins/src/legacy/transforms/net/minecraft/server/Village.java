package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Village implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Village/<init>()", "head Village/<init>()", """
            private Village() { // Paper - Nothing should call this - world needs to be set.
        """);
        source.replace("Village/a(int)/call addEntity", """
                        this.a.addEntity(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
        //? if < 1.10.2 {
        /*source.replace("before Village/a(NBTTagCompound)/usercache", "before Village/a(NBTTagCompound)/call a", """
                        UserCache usercache = MinecraftServer.getServer().getUserCache(); // Paper - Bandaid for world being null
        """);
        *///?}
    }
}
