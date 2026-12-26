package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPaletteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DataPaletteBlock", """
        // Paper start
        import com.destroystokyo.paper.antixray.PacketPlayOutMapChunkInfo; // Anti-Xray
        // Paper end

        """);
        source.replace("after DataPaletteBlock/d", "after DataPaletteBlock/e", """
            protected static final IBlockData a = Blocks.AIR.getBlockData(); public static final IBlockData DEFAULT_BLOCK_DATA = DataPaletteBlock.a; // Paper - OBFHELPER
            protected DataBits b; protected DataBits getDataBits() { return this.b; } // Paper - Anti-Xray - OBFHELPER
            protected DataPalette c; protected DataPalette getDataPalette() { return this.c; } // Paper - Anti-Xray - OBFHELPER
            private int e; private int getBitsPerValue() { return this.e; } // Paper - Anti-Xray - OBFHELPER
            private final IBlockData[] predefinedBlockData; // Paper - Anti-Xray - Add predefined block data
        """);
        source.insert("before DataPaletteBlock/<init>()", """
            // Paper start - Anti-Xray - Support default constructor
        """);
        source.replace("head DataPaletteBlock/<init>()", "tail DataPaletteBlock/<init>()", """
                this(null);
        """);
        source.insert("after DataPaletteBlock/<init>()", """
            // Paper end

            // Paper start - Anti-Xray - Add predefined block data
            public DataPaletteBlock(IBlockData[] predefinedBlockData) {
                this.predefinedBlockData = predefinedBlockData;

                if (predefinedBlockData == null) {
                    // Default constructor
                    this.setBitsPerValue(4);
                } else {
                    // Count the bits of the maximum array index to initialize a data palette with enough space from the beginning
                    // The length of the array is used because air is also added to the data palette from the beginning
                    // Start with at least 4
                    int maxIndex = predefinedBlockData.length >> 4;
                    int bitCount = 4;

                    while (maxIndex != 0) {
                        maxIndex >>= 1;
                        bitCount++;
                    }

                    // Initialize with at least 15 free indixes
                    this.setBitsPerValue((1 << bitCount) - predefinedBlockData.length < 16 ? bitCount + 1 : bitCount);
                }
            }
            // Paper end
        """);
        source.insert("before DataPaletteBlock/b(int)", """
            private void setBitsPerValue(int bitsPerValue) { this.b(bitsPerValue); } // Paper - Anti-Xray - OBFHELPER
        """);
        source.insert("before DataPaletteBlock/b(int)/new DataBits", """

                    // Paper start - Anti-Xray - Add predefined block data
                    if (this.predefinedBlockData != null) {
                        for (int j = 0; j < this.predefinedBlockData.length; j++) {
                            this.getDataPalette().getDataBits(this.predefinedBlockData[j]);
                        }
                    }
                    // Paper end

        """);
        source.insert("before DataPaletteBlock/b(PacketDataSerializer)", """
            // Paper start - Anti-Xray - Support default method
            public void writeBlocks(PacketDataSerializer packetDataSerializer) { this.b(packetDataSerializer); } // OBFHELPER
        """);
        source.insert("head DataPaletteBlock/b(PacketDataSerializer)", """
                this.b(packetdataserializer, null, 0);
            }
            // Paper end

            public void writeBlocks(PacketDataSerializer packetDataSerializer, PacketPlayOutMapChunkInfo packetPlayOutMapChunkInfo, int chunkSectionIndex) { this.b(packetDataSerializer, packetPlayOutMapChunkInfo, chunkSectionIndex); } // Paper - Anti-Xray - OBFHELPER
            public void b(PacketDataSerializer packetdataserializer, PacketPlayOutMapChunkInfo packetPlayOutMapChunkInfo, int chunkSectionIndex) { // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("after DataPaletteBlock/b(PacketDataSerializer)/call b", """

                // Paper start - Anti-Xray - Add chunk packet info
                if (packetPlayOutMapChunkInfo != null) {
                    packetPlayOutMapChunkInfo.setBitsPerValue(chunkSectionIndex, this.getBitsPerValue());
                    packetPlayOutMapChunkInfo.setDataPalette(chunkSectionIndex, this.getDataPalette());
                    packetPlayOutMapChunkInfo.setDataBitsIndex(chunkSectionIndex, packetdataserializer.writerIndex() + PacketDataSerializer.countBytes(this.getDataBits().getDataBits().length));
                    packetPlayOutMapChunkInfo.setPredefinedBlockData(chunkSectionIndex, this.predefinedBlockData);
                }
                // Paper end

        """);
        source.replace("DataPaletteBlock/a(byte[], NibbleArray, NibbleArray)/type_cast", """
                    // CraftBukkit start - fix blocks with random data values (caused by plugins)
                    IBlockData data = Block.REGISTRY_ID.fromId(j1);
                    if (data == null) {
                        Block block = Block.getById(j1 >> 4);
                        if (block != null) {
                            try {
                                data = block.fromLegacyData(j1 & 0xF);
                            } catch (Exception ignored) {
                                data = block.getBlockData();
                            }
                        }
                    }
                    this.setBlockIndex(i, data);
                    // this.setBlockIndex(i, (IBlockData) Block.REGISTRY_ID.fromId(j1));
                    // CraftBukkit end
        """);
    }
}
