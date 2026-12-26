package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FriendlyByteBuf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access IntList", """
        import io.papermc.paper.adventure.PaperAdventure; // Paper
        """);
        source.insert("after FriendlyByteBuf/source", """
            public java.util.Locale adventure$locale; // Paper
        """);
        source.insert("before FriendlyByteBuf/writeComponent(Component)", """
            // Paper start
            public FriendlyByteBuf writeComponent(final net.kyori.adventure.text.Component component) {
                return this.writeUtf(PaperAdventure.asJsonString(component, this.adventure$locale), 262144);
            }

            @Deprecated
            public FriendlyByteBuf writeComponent(final net.md_5.bungee.api.chat.BaseComponent[] component) {
                return this.writeUtf(net.md_5.bungee.chat.ComponentSerializer.toString(component), 262144);
            }
            // Paper end

        """);
        source.replace("head FriendlyByteBuf/writeComponent(Component)", "tail FriendlyByteBuf/writeComponent(Component)", """
                //return this.a(IChatBaseComponent.ChatSerializer.a(ichatbasecomponent), 262144); // Paper - comment
                return this.writeUtf(PaperAdventure.asJsonString(text, this.adventure$locale), 262144); // Paper
        """);
        source.replace("after FriendlyByteBuf/writeItem(ItemStack)/call copy", "after FriendlyByteBuf/writeItem(ItemStack)/call setItemMeta", """
                        // CraftItemStack.setItemMeta(stack, CraftItemStack.getItemMeta(stack)); // Paper - This is no longer with raw NBT being handled in metadata
        """);
        source.replace("FriendlyByteBuf/readItem()/call getTag", """
                    if (false && itemstack.getTag() != null) { // Paper - This is no longer needed with raw NBT being handled in metadata
        """);
    }
}
