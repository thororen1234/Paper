package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderGenerate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [1/7]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [2/9]", """
                if (this.r.r && this.m.paperSpigotConfig.generateCaves) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [2/7]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [3/9]", """
                if (this.r.z && this.m.paperSpigotConfig.generateCanyon) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [3/7]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [4/9]", """
                if (this.r.w && this.n && this.m.paperSpigotConfig.generateMineshaft) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [4/7]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [5/9]", """
                if (this.r.v && this.n && this.m.paperSpigotConfig.generateVillage) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [5/7]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [6/9]", """
                if (this.r.u && this.n && this.m.paperSpigotConfig.generateStronghold) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [6/7]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [7/9]", """
                if (this.r.x && this.n && this.m.paperSpigotConfig.generateTemple) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [7/7]", "before ChunkProviderGenerate/getOrCreateChunk(int, int)/access A", """
                if (this.r.y && this.n && this.m.paperSpigotConfig.generateMonument) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/if [1/11]", "head ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/block [2/15]", """
                if (this.r.w && this.n && this.m.paperSpigotConfig.generateMineshaft) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/if [2/11]", "head ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/block [3/15]", """
                if (this.r.v && this.n && this.m.paperSpigotConfig.generateVillage) { // PaperSpigot
        """);
        source.replace("ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/access u", """
                if (this.r.u && this.n && this.m.paperSpigotConfig.generateStronghold) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/if [4/11]", "head ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/block [5/15]", """
                if (this.r.x && this.n && this.m.paperSpigotConfig.generateTemple) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/if [5/11]", "head ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/block [6/15]", """
                if (this.r.y && this.n && this.m.paperSpigotConfig.generateMonument) { // PaperSpigot
        """);
        source.replace("ChunkProviderGenerate/getChunkAt(IChunkProvider, int, int)/access s", """
                if (this.r.s && this.m.paperSpigotConfig.generateDungeon) { // PaperSpigot
        """);
        source.replace("head ChunkProviderGenerate/recreateStructures(Chunk, int, int)", "head ChunkProviderGenerate/recreateStructures(Chunk, int, int)/block [2/6]", """
                if (this.r.w && this.n && this.m.paperSpigotConfig.generateMineshaft) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [2/5]", "head ChunkProviderGenerate/recreateStructures(Chunk, int, int)/block [3/6]", """
                if (this.r.v && this.n && this.m.paperSpigotConfig.generateVillage) { // PaperSpigot
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access u", """
                if (this.r.u && this.n && this.m.paperSpigotConfig.generateStronghold) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [4/5]", "head ChunkProviderGenerate/recreateStructures(Chunk, int, int)/block [5/6]", """
                if (this.r.x && this.n && this.m.paperSpigotConfig.generateTemple) { // PaperSpigot
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [5/5]", "before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access A", """
                if (this.r.y && this.n && this.m.paperSpigotConfig.generateMonument) { // PaperSpigot
        """);
    }
}
