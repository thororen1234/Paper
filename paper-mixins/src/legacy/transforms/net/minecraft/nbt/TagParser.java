package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagParser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TagParser/reader", """
            private int depth; // Paper
        """);
        source.insert("before TagParser/readStruct()/compoundTag", """
                this.increaseDepth(); // Paper
        """);
        source.insert("before TagParser/readStruct()/return", """
                this.depth--; // Paper
        """);
        source.insert("before TagParser/readListTag()/listTag", """
                    this.increaseDepth(); // Paper
        """);
        source.insert("before TagParser/readListTag()/return", """
                    this.depth--; // Paper
        """);
        source.replace("TagParser/readArray(TagType<?>, TagType<?>)/call getAsByte", """
                        list.add((T)(Byte)((NumericTag)tag).getAsByte()); // Paper - decompile fix
        """);
        source.replace("TagParser/readArray(TagType<?>, TagType<?>)/call getAsLong", """
                        list.add((T)(Long)((NumericTag)tag).getAsLong()); // Paper - decompile fix
        """);
        source.replace("TagParser/readArray(TagType<?>, TagType<?>)/call getAsInt", """
                        list.add((T)(Integer)((NumericTag)tag).getAsInt()); // Paper - decompile fix
        """);
        source.insert("tail TagParser", """

            private void increaseDepth() throws CommandSyntaxException {
                this.depth++;
                if (this.depth > 512) {
                    throw new io.papermc.paper.brigadier.TagParseCommandSyntaxException("NBT tag is too complex, depth > 512");
                }
            }
        """);
    }
}
