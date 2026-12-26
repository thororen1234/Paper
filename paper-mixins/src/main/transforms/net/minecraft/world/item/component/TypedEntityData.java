package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TypedEntityData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TypedEntityData/of(T, CompoundTag)", """
            // Paper start - utils for item meta
            public static <IdType> TypedEntityData<IdType> decode(final Codec<IdType> idTypeCodec, final CompoundTag tag) {
                return codec(idTypeCodec).decode(net.minecraft.nbt.NbtOps.INSTANCE, tag).result().orElseThrow().getFirst();
            }

            public static TypedEntityData<EntityType<?>> decodeEntity(final CompoundTag tag) {
                return decode(net.minecraft.world.entity.EntityType.CODEC, tag);
            }

            public static TypedEntityData<net.minecraft.world.level.block.entity.BlockEntityType<?>> decodeBlockEntity(final CompoundTag tag) {
                return decode(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec(), tag);
            }

            public CompoundTag copyTagWithEntityId() {
                final CompoundTag tag = this.tag.copy();
                tag.putString("id", EntityType.getKey((EntityType<?>) this.type).toString());
                return tag;
            }

            public CompoundTag copyTagWithBlockEntityId() {
                final CompoundTag tag = this.tag.copy();
                tag.putString("id", net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey((net.minecraft.world.level.block.entity.BlockEntityType<?>) this.type).toString());
                return tag;
            }
            // Paper end - utils for item meta

        """);
    }
}
