package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderGenerate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkProviderGenerate/getOrCreateChunk(int, int)/access r", """
                if (this.s.r && this.n.paperConfig.generateCaves) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [2/9]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [3/11]", """
                if (this.s.A && this.n.paperConfig.generateCanyon) { // Paper
        """);
        source.replace("after ChunkProviderGenerate/getOrCreateChunk(int, int)/access o", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [5/11]", """
                    if (this.s.w && this.n.paperConfig.generateMineshaft) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [5/9]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [6/11]", """
                    if (this.s.v&& this.n.paperConfig.generateVillage) { // Paper
        """);
        source.replace("ChunkProviderGenerate/getOrCreateChunk(int, int)/access u", """
                    if (this.s.u && this.n.paperConfig.generateStronghold) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [7/9]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [8/11]", """
                    if (this.s.x && this.n.paperConfig.generateTemple) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [8/9]", "before ChunkProviderGenerate/getOrCreateChunk(int, int)/access B", """
                    if (this.s.y && this.n.paperConfig.generateMonument) { // Paper
        """);
        source.insert("after ChunkProviderGenerate/a(int, int, int)/if [1/8]", """
                                // CraftBukkit start - fix MC-54738
                                if (f5 < -1.8F) {
                                    f5 = -1.8F;
                                }
                                // CraftBukkit end
        """);
        source.replace("after ChunkProviderGenerate/recreateStructures(int, int)/access o", "head ChunkProviderGenerate/recreateStructures(int, int)/block [3/17]", """
                    if (this.s.w && this.n.paperConfig.generateMineshaft) { // Paper
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(int, int)/access v", """
                    if (this.s.v && this.n.paperConfig.generateVillage) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [4/13]", "head ChunkProviderGenerate/recreateStructures(int, int)/block [5/17]", """
                    if (this.s.u && this.n.paperConfig.generateStronghold) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [5/13]", "head ChunkProviderGenerate/recreateStructures(int, int)/block [6/17]", """
                    if (this.s.x && this.n.paperConfig.generateTemple) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [6/13]", "head ChunkProviderGenerate/recreateStructures(int, int)/block [7/17]", """
                    if (this.s.y && this.n.paperConfig.generateMonument) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [11/13]", "before ChunkProviderGenerate/recreateStructures(int, int)/access t", """
                if (this.s.s && this.n.paperConfig.generateDungeon) { // Paper
        """);
        source.replace("after ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access o", "head ChunkProviderGenerate/recreateStructures(Chunk, int, int)/block [3/8]", """
                    if (this.s.w && this.n.paperConfig.generateMineshaft) { // Paper
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access v", """
                    if (this.s.v && this.n.paperConfig.generateVillage) { // Paper
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access u", """
                    if (this.s.u && this.n.paperConfig.generateStronghold) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [5/7]", "head ChunkProviderGenerate/recreateStructures(Chunk, int, int)/block [6/8]", """
                    if (this.s.x && this.n.paperConfig.generateTemple) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [6/7]", "before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access B", """
                    if (this.s.y && this.n.paperConfig.generateMonument) { // Paper
        """);
    }
}
