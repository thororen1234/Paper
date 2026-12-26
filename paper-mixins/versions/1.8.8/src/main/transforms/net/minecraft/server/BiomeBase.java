package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BiomeBase/aD", "after BiomeBase/m", """
            protected static final BiomeTemperature a = new BiomeTemperature(0.1F, 0.2F);
            protected static final BiomeTemperature b = new BiomeTemperature(-0.5F, 0.0F);
            protected static final BiomeTemperature c = new BiomeTemperature(-1.0F, 0.1F);
            protected static final BiomeTemperature d = new BiomeTemperature(-1.8F, 0.1F);
            protected static final BiomeTemperature e = new BiomeTemperature(0.125F, 0.05F);
            protected static final BiomeTemperature f = new BiomeTemperature(0.2F, 0.2F);
            protected static final BiomeTemperature g = new BiomeTemperature(0.45F, 0.3F);
            protected static final BiomeTemperature h = new BiomeTemperature(1.5F, 0.025F);
            protected static final BiomeTemperature i = new BiomeTemperature(1.0F, 0.5F);
            protected static final BiomeTemperature j = new BiomeTemperature(0.0F, 0.025F);
            protected static final BiomeTemperature k = new BiomeTemperature(0.1F, 0.8F);
            protected static final BiomeTemperature l = new BiomeTemperature(0.2F, 0.3F);
            protected static final BiomeTemperature m = new BiomeTemperature(-0.2F, 0.1F);
        """);
        source.replace("after BiomeBase/as", "after BiomeBase/aw", """
            protected List<BiomeMeta> at;
            protected List<BiomeMeta> au;
            protected List<BiomeMeta> av;
            protected List<BiomeMeta> aw;
        """);
        source.replace("after BiomeBase/<init>(int)/call a", "tail BiomeBase/<init>(int)", """
                this.au.add(new BiomeMeta(EntitySheep.class, 12, 4, 4));
                this.au.add(new BiomeMeta(EntityRabbit.class, 10, 3, 3));
                this.au.add(new BiomeMeta(EntityPig.class, 10, 4, 4));
                this.au.add(new BiomeMeta(EntityChicken.class, 10, 4, 4));
                this.au.add(new BiomeMeta(EntityCow.class, 8, 4, 4));
                this.at.add(new BiomeMeta(EntitySpider.class, 100, 4, 4));
                this.at.add(new BiomeMeta(EntityZombie.class, 100, 4, 4));
                this.at.add(new BiomeMeta(EntitySkeleton.class, 100, 4, 4));
                this.at.add(new BiomeMeta(EntityCreeper.class, 100, 4, 4));
                this.at.add(new BiomeMeta(EntitySlime.class, 100, 4, 4));
                this.at.add(new BiomeMeta(EntityEnderman.class, 10, 1, 4));
                this.at.add(new BiomeMeta(EntityWitch.class, 5, 1, 1));
                this.av.add(new BiomeMeta(EntitySquid.class, 10, 4, 4));
                this.aw.add(new BiomeMeta(EntityBat.class, 10, 8, 8));
        """);
        source.replace("before BiomeBase/a(BiomeBase.BiomeTemperature)", "head BiomeBase/a(BiomeBase.BiomeTemperature)", """
            protected final BiomeBase a(BiomeTemperature biomebase_biometemperature) {
        """);
        source.replace("before BiomeBase/getMobs(EnumCreatureType)", "after BiomeBase/getMobs(EnumCreatureType)/array_access", """
            public List<BiomeMeta> getMobs(EnumCreatureType enumcreaturetype) {
                switch (SyntheticClass_1.switchMap[enumcreaturetype.ordinal()]) {
        """);
        source.replace("after BiomeBase/b(World, Random, ChunkSnapshot, int, int, double)/l1", "before BiomeBase/b(World, Random, ChunkSnapshot, int, int, double)/access BEDROCK", """
                    if (l1 <= (world.paperSpigotConfig.generateFlatBedrock ? 0 : random.nextInt(5))) { // PaperSpigot - Configurable flat bedrock
        """);
        source.replace("before BiomeBase/m()", "tail BiomeBase/m()", """
            public EnumTemperature m() {
                return (double) this.temperature < 0.2D ? EnumTemperature.COLD : ((double) this.temperature < 1.0D ? EnumTemperature.MEDIUM : EnumTemperature.WARM);
        """);
        source.replace("before BiomeBase/SyntheticClass_1/access MONSTER", "before BiomeBase/SyntheticClass_1/nosuchfielderror", """
                        SyntheticClass_1.switchMap[EnumCreatureType.MONSTER.ordinal()] = 1;
        """);
        source.replace("before BiomeBase/SyntheticClass_1/access CREATURE", "before BiomeBase/SyntheticClass_1/nosuchfielderror1", """
                        SyntheticClass_1.switchMap[EnumCreatureType.CREATURE.ordinal()] = 2;
        """);
        source.replace("before BiomeBase/SyntheticClass_1/access WATER_CREATURE", "before BiomeBase/SyntheticClass_1/nosuchfielderror2", """
                        SyntheticClass_1.switchMap[EnumCreatureType.WATER_CREATURE.ordinal()] = 3;
        """);
        source.replace("before BiomeBase/SyntheticClass_1/access AMBIENT", "before BiomeBase/SyntheticClass_1/nosuchfielderror3", """
                        SyntheticClass_1.switchMap[EnumCreatureType.AMBIENT.ordinal()] = 4;
        """);
        source.replace("before BiomeBase/BiomeTemperature/a()", "tail BiomeBase/BiomeTemperature/a()", """
                public BiomeTemperature a() {
                    return new BiomeTemperature(this.a * 0.8F, this.b * 0.6F);
        """);
    }
}
