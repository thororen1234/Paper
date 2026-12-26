package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTypes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityTypes/a", """
            // Paper start
            public static Map<Class<? extends Entity>, MinecraftKey> clsToKeyMap = new java.util.HashMap<>();
            public static Map<Class<? extends Entity>, org.bukkit.entity.EntityType> clsToTypeMap = new java.util.HashMap<>();
            // Paper end

        """);
        source.insert("before EntityTypes/a(Entity)", """
            @Nullable public static MinecraftKey getKey(Entity entity) { return a(entity); } // Paper - OBFHELPER
        """);
        source.replace("EntityTypes/b(Entity)/i", """
                int i = EntityTypes.b.a(entity.getClass()); // Paper - Decompile fix
        """);
        source.insert("before EntityTypes/a()", """
            public static Set<MinecraftKey> getEntityNameList() { return a(); } // Paper - OBFHELPER
        """);
        source.insert("after EntityTypes/a(int, String, Class<? extends Entity>, String)/access d", """
                    clsToKeyMap.put(oclass, minecraftkey); // Paper
                    clsToTypeMap.put(oclass, org.bukkit.entity.EntityType.fromName(s)); // Paper
        """);
        source.replace("after EntityTypes/a(int, String, Class<? extends Entity>, String)/call size", "after EntityTypes/a(int, String, Class<? extends Entity>, String)/type_cast", """
                        EntityTypes.g.add(null); // Paper - Decompile fix
        """);
    }
}
