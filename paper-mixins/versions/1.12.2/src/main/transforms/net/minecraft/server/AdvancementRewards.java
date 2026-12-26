package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementRewards implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before AdvancementRewards/a(EntityPlayer)/anonymous", "head AdvancementRewards/a(EntityPlayer)/anonymous", """
                    // CraftBukkit start
                    ICommandListener icommandlistener = new AdvancementCommandListener(entityplayer, minecraftserver);

                    minecraftserver.aL().a(customfunction, icommandlistener);
                }

            }

                    public static class AdvancementCommandListener implements ICommandListener {

                        private final EntityPlayer entityplayer;
                        private final MinecraftServer minecraftserver;

                        public AdvancementCommandListener(EntityPlayer entityplayer, MinecraftServer minecraftserver) {
                            this.entityplayer = entityplayer;
                            this.minecraftserver = minecraftserver;
                        }

        """);
        source.replace("tail AdvancementRewards/a(EntityPlayer)/anonymous", "after AdvancementRewards/a(EntityPlayer)", """
                    }
            // CraftBukkit end
        """);
        source.replace("before AdvancementRewards/a/deserialize(JsonElement, Type, JsonDeserializationContext)", "head AdvancementRewards/a/deserialize(JsonElement, Type, JsonDeserializationContext)", """
                public AdvancementRewards deserialize(JsonElement jsonelement, Type type, JsonDeserializationContext jsondeserializationcontext) throws JsonParseException { // CraftBukkit - decompile error
        """);
    }
}
