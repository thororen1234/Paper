package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head StructureGenerator/b(BlockPosition)", """
                if (this.c == null) return false; // PaperSpigot
        """);
        source.insert("head StructureGenerator/a(World, BlockPosition)", """
                if (this.c == null) return false; // PaperSpigot
        """);
        source.insert("before StructureGenerator/a(World)/access class", """
                    // Spigot Start
                    if ( world.spigotConfig.saveStructureInfo && !this.a().equals( "Mineshaft" ) )
                    {
        """);
        source.insert("after StructureGenerator/a(World)/access class", """
                    } else
                    {
                        this.d = new PersistentStructure( this.a() );
                    }
                    // Spigot End
        """);
    }
}
