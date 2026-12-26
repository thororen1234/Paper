package io.papermc.paper.transforms.net.minecraft.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FriendlyByteBuf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FriendlyByteBuf/source", """
            public java.util.Locale adventure$locale; // Paper - track player's locale for server-side translations
        """);
        source.insert("head FriendlyByteBuf/writeJsonWithCodec(Codec<T>, T)", """
                // Paper start - Adventure; add max length parameter
                this.writeJsonWithCodec(codec, value, MAX_STRING_LENGTH);
            }
            public <T> void writeJsonWithCodec(Codec<T> codec, T value, int maxLength) {
                // Paper end - Adventure; add max length parameter
        """);
        source.replace("after FriendlyByteBuf/writeJsonWithCodec(Codec<T>, T)/plus", "tail FriendlyByteBuf/writeJsonWithCodec(Codec<T>, T)", """
                })), maxLength); // Paper - Adventure; add max length parameter
        """);
        source.insert("before FriendlyByteBuf/writeComponent(Component)", """
            // Paper start - adventure; support writing adventure components directly and server-side translations
            public FriendlyByteBuf writeComponent(final net.kyori.adventure.text.Component component) {
                return this.writeWithCodec(NbtOps.INSTANCE, io.papermc.paper.adventure.PaperAdventure.localizedCodec(this.adventure$locale), component);
            }

        """);
        source.replace("head FriendlyByteBuf/writeComponent(Component)", "tail FriendlyByteBuf/writeComponent(Component)", """
                if (text instanceof io.papermc.paper.adventure.AdventureComponent adv) {
                    return this.writeComponent(adv.adventure$component());
                }

                return this.writeWithCodec(NbtOps.INSTANCE, ComponentSerialization.localizedCodec(this.adventure$locale), text);
                // Paper end - adventure; support writing adventure components directly and server-side translations
        """);
        source.insert("after FriendlyByteBuf/writeComponent(Component)", """
            // Paper start - deprecated Tab List & Title APIs
            @Deprecated
            public FriendlyByteBuf writeComponent(final net.md_5.bungee.api.chat.BaseComponent[] component) {
                return this.writeComponent(java.util.Objects.requireNonNull(Component.Serializer.fromJson(net.md_5.bungee.chat.ComponentSerializer.toString(component))));
            }
            // Paper end - deprecated Tab List & Title APIs
        """);
        source.replace("after FriendlyByteBuf/writeItem(ItemStack)/call copy", "after FriendlyByteBuf/writeItem(ItemStack)/call setItemMeta", """
                        // CraftItemStack.setItemMeta(stack, CraftItemStack.getItemMeta(stack)); // Paper - This is no longer with raw NBT being handled in metadata
        """);
        source.replace("FriendlyByteBuf/readItem()/call getTag", """
                    if (false && itemstack.getTag() != null) { // Paper - This is no longer needed with raw NBT being handled in metadata
        """);
    }
}
