package com.destroystokyo.paper.antixray;

//? if >= 1.15.2 {
public final class DataBitsReader {
//?} else {
/*public class DataBitsReader {
*///?}

    private byte[] dataBits;
    //? if >= 1.13.2 {
    private int bitsPerObject;
    //?} else {
    /*private int bitsPerValue;
    *///?}
    private int mask;
    private int longInDataBitsIndex;
    private int bitInLongIndex;
    private long current;

    public void setDataBits(byte[] dataBits) {
        this.dataBits = dataBits;
    }

    //? if >= 1.13.2 {
    public void setBitsPerObject(int bitsPerObject) {
        this.bitsPerObject = bitsPerObject;
        mask = (1 << bitsPerObject) - 1;
    //?} else {
    /*public void setBitsPerValue(int bitsPerValue) {
        this.bitsPerValue = bitsPerValue;
        mask = (1 << bitsPerValue) - 1;
    *///?}
    }

    public void setIndex(int index) {
        this.longInDataBitsIndex = index;
        bitInLongIndex = 0;
        init();
    }

    private void init() {
        if (dataBits.length > longInDataBitsIndex + 7) {
            current = ((((long) dataBits[longInDataBitsIndex]) << 56)
                    | (((long) dataBits[longInDataBitsIndex + 1] & 0xff) << 48)
                    | (((long) dataBits[longInDataBitsIndex + 2] & 0xff) << 40)
                    | (((long) dataBits[longInDataBitsIndex + 3] & 0xff) << 32)
                    | (((long) dataBits[longInDataBitsIndex + 4] & 0xff) << 24)
                    | (((long) dataBits[longInDataBitsIndex + 5] & 0xff) << 16)
                    | (((long) dataBits[longInDataBitsIndex + 6] & 0xff) << 8)
                    | (((long) dataBits[longInDataBitsIndex + 7] & 0xff)));
        }
    }

    public int read() {
        int value = (int) (current >>> bitInLongIndex) & mask;
        //? if >= 1.13.2 {
        bitInLongIndex += bitsPerObject;
        //?} else {
        /*bitInLongIndex += bitsPerValue;
        *///?}

        if (bitInLongIndex > 63) {
            bitInLongIndex -= 64;
            longInDataBitsIndex += 8;
            init();

            if (bitInLongIndex > 0) {
                //? if >= 1.13.2 {
                value |= current << bitsPerObject - bitInLongIndex & mask;
                //?} else {
                /*value |= current << bitsPerValue - bitInLongIndex & mask;
                *///?}
            }
        }

        return value;
    }
}
