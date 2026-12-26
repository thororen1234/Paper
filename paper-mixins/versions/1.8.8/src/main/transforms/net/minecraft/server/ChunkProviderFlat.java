package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderFlat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkProviderFlat/<init>(World, long, boolean, String)/if [2/11]", "before ChunkProviderFlat/<init>(World, long, boolean, String)/map1", """
                    if (map.containsKey("village") && world.paperSpigotConfig.generateVillage) { // PaperSpigot
        """);
        source.replace("before ChunkProviderFlat/<init>(World, long, boolean, String)/if [4/11]", "before ChunkProviderFlat/<init>(World, long, boolean, String)/new WorldGenLargeFeature", """
                    if (map.containsKey("biome_1") && world.paperSpigotConfig.generateTemple) { // PaperSpigot
        """);
        source.replace("before ChunkProviderFlat/<init>(World, long, boolean, String)/if [5/11]", "before ChunkProviderFlat/<init>(World, long, boolean, String)/new WorldGenMineshaft", """
                    if (map.containsKey("mineshaft") && world.paperSpigotConfig.generateMineshaft) { // PaperSpigot
        """);
        source.replace("before ChunkProviderFlat/<init>(World, long, boolean, String)/if [6/11]", "before ChunkProviderFlat/<init>(World, long, boolean, String)/new WorldGenStronghold", """
                    if (map.containsKey("stronghold") && world.paperSpigotConfig.generateStronghold) { // PaperSpigot
        """);
        source.replace("before ChunkProviderFlat/<init>(World, long, boolean, String)/if [7/11]", "before ChunkProviderFlat/<init>(World, long, boolean, String)/new WorldGenMonument", """
                    if (map.containsKey("oceanmonument") && world.paperSpigotConfig.generateMonument) { // PaperSpigot
        """);
        source.replace("before ChunkProviderFlat/<init>(World, long, boolean, String)/access g", "before ChunkProviderFlat/<init>(World, long, boolean, String)/j", """
                this.g = world.paperSpigotConfig.generateDungeon && this.d.b().containsKey("dungeon");  // PaperSpigot
        """);
    }
}
