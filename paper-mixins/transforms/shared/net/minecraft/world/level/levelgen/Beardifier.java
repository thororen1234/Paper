package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Beardifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Beardifier/annotation", """
            // Paper start - optimise chunk generation
            private final Beardifier.Rigid[] piecesArray;
            private final JigsawJunction[] junctionsArray;
            // Paper end - optimise chunk generation
        """);
        source.insert("before Beardifier/<init>(List<Beardifier.Rigid>, List<JigsawJunction>, BoundingBox)/use affectedBox", """
                // Paper start - optimise chunk generation
                this.piecesArray = pieces.toArray(new Beardifier.Rigid[0]);
                this.junctionsArray = junctions.toArray(new JigsawJunction[0]);
                // Paper end - optimise chunk generation
        """);
        source.insert("before Beardifier/sampleValueUnchecked(int, int, int)", """
            // Paper start - optimise chunk generation
            // Avoid indirection through the list iterator and use arrays
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Beardifier/sampleValueUnchecked(int, int, int)/rigid", "after Beardifier/sampleValueUnchecked(int, int, int)/plus_assignment [1/2]", """
                    for (final Beardifier.Rigid rigid : this.piecesArray) {
                        final BoundingBox box = rigid.box();
                        final int groundLevelDelta = rigid.groundLevelDelta();
                        final int dx = Math.max(0, Math.max(box.minX() - blockX, blockX - box.maxX()));
                        final int dz = Math.max(0, Math.max(box.minZ() - blockZ, blockZ - box.maxZ()));
                        final int groundY = box.minY() + groundLevelDelta;
                        final int dyToGround = blockY - groundY;

                        switch (rigid.terrainAdjustment()) {
                            case NONE: {
                                continue;
                            }
                            case BURY: {
                                noiseValue += getBuryContribution((float)dx, (float)dyToGround / 2.0f, (float)dz);
                                continue;
                            }
                            case BEARD_THIN: {
                                noiseValue += getBeardContribution(dx, dyToGround, dz, dyToGround) * 0.8F;
                                continue;
                            }
                            case BEARD_BOX: {
                                final int dy = Math.max(0, Math.max(groundY - blockY, blockY - box.maxY()));
                                noiseValue += getBeardContribution(dx, dy, dz, dyToGround) * 0.8F;
                                continue;
                            }
                            case ENCAPSULATE: {
                                final int dy = Math.max(0, Math.max(box.minY() - blockY, blockY - box.maxY()));
                                noiseValue += getBuryContribution((float)dx / 2.0f, (float)dy / 2.0f, (float)dz / 2.0f) * 0.8F;
                                continue;
                            }

                            default: {
                                throw new IllegalStateException();
                            }
                        }
            """);
            source.replace("before Beardifier/sampleValueUnchecked(int, int, int)/junction", "after Beardifier/sampleValueUnchecked(int, int, int)/call getSourceZ", """
                    for (final JigsawJunction junction : this.junctionsArray) {
                        final int dx = blockX - junction.getSourceX();
                        final int dy = blockY - junction.getSourceGroundY();
                        final int dz = blockZ - junction.getSourceZ();
            """);
        } else {
            source.replace("before Beardifier/sampleValueUnchecked(int, int, int)/piecesSize", "after Beardifier/sampleValueUnchecked(int, int, int)/for_loop [1/2]", "");
            source.replace("Beardifier/sampleValueUnchecked(int, int, int)/junctionsSize", """
                    for (final Beardifier.Rigid rigid : this.piecesArray) {
                        final BoundingBox box = rigid.box();
                        final int groundLevelDelta = rigid.groundLevelDelta();
                        final int dx = Math.max(0, Math.max(box.minX() - blockX, blockX - box.maxX()));
                        final int dz = Math.max(0, Math.max(box.minZ() - blockZ, blockZ - box.maxZ()));
                        final int groundY = box.minY() + groundLevelDelta;
                        final int dyToGround = blockY - groundY;

                        switch (rigid.terrainAdjustment()) {
                            case NONE: {
                                continue;
                            }
                            case BURY: {
                                noiseValue += getBuryContribution((float)dx, (float)dyToGround / 2.0f, (float)dz);
                                continue;
                            }
                            case BEARD_THIN: {
                                noiseValue += getBeardContribution(dx, dyToGround, dz, dyToGround) * 0.8F;
                                continue;
                            }
                            case BEARD_BOX: {
                                final int dy = Math.max(0, Math.max(groundY - blockY, blockY - box.maxY()));
                                noiseValue += getBeardContribution(dx, dy, dz, dyToGround) * 0.8F;
                                continue;
                            }
                            case ENCAPSULATE: {
                                final int dy = Math.max(0, Math.max(box.minY() - blockY, blockY - box.maxY()));
                                noiseValue += getBuryContribution((float)dx / 2.0f, (float)dy / 2.0f, (float)dz / 2.0f) * 0.8F;
                                continue;
                            }

                            default: {
                                throw new IllegalStateException();
                            }
                        }
                    }
            """);
            source.replace("before Beardifier/sampleValueUnchecked(int, int, int)/use junctionsSize", "after Beardifier/sampleValueUnchecked(int, int, int)/call getSourceZ", """
                    for (final JigsawJunction junction : this.junctionsArray) {
                        final int dx = blockX - junction.getSourceX();
                        final int dy = blockY - junction.getSourceGroundY();
                        final int dz = blockZ - junction.getSourceZ();
            """);
        }
        source.insert("after Beardifier/sampleValueUnchecked(int, int, int)", "    // Paper end - optimise chunk generation\n");
    }
}
