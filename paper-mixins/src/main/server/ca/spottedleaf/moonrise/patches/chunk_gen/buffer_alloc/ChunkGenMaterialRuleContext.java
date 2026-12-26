package ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc;

public interface ChunkGenMaterialRuleContext {

    public void moonrise$setDensityBufferAllocator(final ThreadLocalFixedDensityBufferCache allocator);

    //? if >= 26.4.1 {
    public ThreadLocalFixedDensityBufferCache moonrise$getDensityBufferAllocator();

    //?}
    public ThreadLocalFixedDensityBufferCache moonrise$removeDensityBufferAllocator();
}
