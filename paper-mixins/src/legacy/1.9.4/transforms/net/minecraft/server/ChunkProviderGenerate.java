package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderGenerate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkProviderGenerate/getOrCreateChunk(int, int)/access r", """
                if (this.s.r && this.n.paperConfig.generateCaves) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [2/8]", "before ChunkProviderGenerate/getOrCreateChunk(int, int)/access A", """
                if (this.s.z && this.n.paperConfig.generateCanyon) { // Paper
        """);
        source.replace("after ChunkProviderGenerate/getOrCreateChunk(int, int)/access o", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [5/10]", """
                    if (this.s.w && this.n.paperConfig.generateMineshaft) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [5/8]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [6/10]", """
                    if (this.s.v&& this.n.paperConfig.generateVillage) { // Paper
        """);
        source.replace("ChunkProviderGenerate/getOrCreateChunk(int, int)/access u", """
                    if (this.s.u && this.n.paperConfig.generateStronghold) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [7/8]", "head ChunkProviderGenerate/getOrCreateChunk(int, int)/block [8/10]", """
                    if (this.s.x && this.n.paperConfig.generateTemple) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/getOrCreateChunk(int, int)/if [8/8]", "before ChunkProviderGenerate/getOrCreateChunk(int, int)/access B", """
                    if (this.s.y && this.n.paperConfig.generateMonument) { // Paper
        """);
        //? if >= 1.10.2 {
        source.insert("after ChunkProviderGenerate/a(int, int, int)/if [1/8]", """
                                // CraftBukkit start - fix MC-54738
                                if (f5 < -1.8F) {
                                    f5 = -1.8F;
                                }
                                // CraftBukkit end
        """);
        //?}
        source.replace("after ChunkProviderGenerate/recreateStructures(int, int)/access o", "head ChunkProviderGenerate/recreateStructures(int, int)/block [3/16]", """
                    if (this.s.w && this.n.paperConfig.generateMineshaft) { // Paper
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(int, int)/access v", """
                    if (this.s.v && this.n.paperConfig.generateVillage) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [4/12]", "head ChunkProviderGenerate/recreateStructures(int, int)/block [5/16]", """
                    if (this.s.u && this.n.paperConfig.generateStronghold) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [5/12]", "before ChunkProviderGenerate/recreateStructures(int, int)/access z", """
                    if (this.s.x && this.n.paperConfig.generateTemple) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [6/12]", "head ChunkProviderGenerate/recreateStructures(int, int)/block [7/16]", """
                    if (this.s.y && this.n.paperConfig.generateMonument) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(int, int)/if [10/12]", "before ChunkProviderGenerate/recreateStructures(int, int)/access t", """
                if (this.s.s && this.n.paperConfig.generateDungeon) { // Paper
        """);
        source.replace("after ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access o", "head ChunkProviderGenerate/recreateStructures(Chunk, int, int)/block [3/7]", """
                    if (this.s.w && this.n.paperConfig.generateMineshaft) { // Paper
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access v", """
                    if (this.s.v && this.n.paperConfig.generateVillage) { // Paper
        """);
        source.replace("ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access u", """
                    if (this.s.u && this.n.paperConfig.generateStronghold) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [5/6]", "before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access z", """
                    if (this.s.x && this.n.paperConfig.generateTemple) { // Paper
        """);
        source.replace("before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/if [6/6]", "before ChunkProviderGenerate/recreateStructures(Chunk, int, int)/access B", """
                    if (this.s.y && this.n.paperConfig.generateMonument) { // Paper
        """);
    }
}
