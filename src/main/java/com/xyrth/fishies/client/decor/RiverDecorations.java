package com.xyrth.fishies.client.decor;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.xyrth.fishies.Config;
import com.xyrth.fishies.Config.Decor;
import com.xyrth.fishies.spawn.FreshwaterHabitat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * River decorations: plants and objects drawn on the client only, nothing is added to the world.
 *
 * <p>
 * Like Better Foliage, they ride along with the block under the water: when a ground block is drawn into a chunk (see
 * MixinRenderBlocks), this checks the water above it and may draw something there too. It becomes part of the chunk's
 * mesh, so it costs nothing per frame, is lit like a block, and works the same with or without Angelica.
 *
 * <ul>
 * <li>Shoreline plants: 1-deep fresh water with air above, within 2 blocks of a bank, not on gravel. 2 blocks tall: a
 * stem in the water and the plant above it. Which ones grow depends on the climate: cold (sedge, horsetails),
 * temperate (cattails, bulrushes, sedge, pickerelweed) or tropical (papyrus, pickerelweed).</li>
 * <li>Underwater plants on the bottom of water 2+ deep: eelgrass (fresh, 2-4 deep), pondweed (fresh, 2-4 deep, lakes
 * only), algae (anywhere).</li>
 * <li>On the bottom: pebbles (dirt, sand, gravel, clay), algae patches on stone, rare sunken driftwood (2+ deep),
 * and medium rocks (about 1/3 block): lumps of 2-3 stone boxes, about a third with a mossy top. Pebbles
 * can share a spot with a plant; driftwood and rocks take the whole spot.</li>
 * </ul>
 *
 * <p>
 * Climate comes from the biome at the spot itself (chunk building can't look far away): a plain river counts as
 * temperate, a frozen river as cold.
 *
 * <p>
 * Which spots get something, and how it looks, comes from a hash of the block position: the same on every client and
 * every visit. Each decoration's population (0-64) is how many of every 64 suitable spots get one.
 *
 * <p>
 * Called from chunk building, which Angelica runs on worker threads: this only reads the block access it's given and
 * keeps no shared state while drawing.
 */
public final class RiverDecorations {

    private static final int VARIANTS = 3;
    /** How far (blocks) a shoreline plant can be from the bank. Both chunk builders can read this far. */
    private static final int SHORE_DISTANCE = 2;

    private static final int COLD = 1;
    private static final int TEMPERATE = 2;
    private static final int TROPICAL = 4;

    /** A two-part shoreline plant: stem texture in the water, plant texture above it. */
    private enum Shore {

        CATTAIL(Config.REEDS, "reed", TEMPERATE, 0.45D, 0.75D, 1.0D),
        BULRUSH(Config.BULRUSHES, "bulrush", TEMPERATE, 0.4D, 0.9D, 1.2D),
        SEDGE(Config.SEDGE, "sedge", COLD | TEMPERATE, 0.45D, 0.5D, 0.75D),
        PICKERELWEED(Config.PICKERELWEED, "pickerelweed", TEMPERATE | TROPICAL, 0.45D, 0.6D, 0.85D),
        HORSETAIL(Config.HORSETAILS, "horsetail", COLD, 0.4D, 0.6D, 0.9D),
        PAPYRUS(Config.PAPYRUS, "papyrus", TROPICAL, 0.5D, 1.0D, 1.35D);

        final Decor config;
        final String texture;
        final int climates;
        final double halfWidth;
        final double topMin;
        final double topMax;
        IIcon[] bottom;
        IIcon[] top;

        Shore(Decor config, String texture, int climates, double halfWidth, double topMin, double topMax) {
            this.config = config;
            this.texture = texture;
            this.climates = climates;
            this.halfWidth = halfWidth;
            this.topMin = topMin;
            this.topMax = topMax;
        }
    }

    private static IIcon[] eelgrass;
    private static IIcon[] pondweed;
    private static IIcon[] algae;
    private static IIcon[] stoneAlgae;
    private static boolean texturesReady;

    /** Register an instance on the Forge event bus (client) for the texture registration. */
    public RiverDecorations() {}

    /** Registers the textures in the block texture atlas. */
    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        TextureMap map = event.map;
        if (map.getTextureType() != 0) {
            return;
        }
        for (Shore plant : Shore.values()) {
            plant.bottom = register(map, plant.texture + "_bottom");
            plant.top = register(map, plant.texture + "_top");
        }
        eelgrass = register(map, "eelgrass");
        pondweed = register(map, "pondweed");
        algae = register(map, "algae");
        stoneAlgae = register(map, "stone_algae");
        texturesReady = true;
    }

    private static IIcon[] register(TextureMap map, String name) {
        IIcon[] icons = new IIcon[VARIANTS];
        for (int i = 0; i < VARIANTS; ++i) {
            icons[i] = map.registerIcon("fishies:decor/" + name + "_" + i);
        }
        return icons;
    }

    // ---------------------------------------------------------------- deciding

    /**
     * Called after a block is drawn into a chunk. Draws decorations above it if it's suitable ground under water and
     * the spot is picked. Returns true if anything was drawn.
     */
    public static boolean render(RenderBlocks renderer, Block ground, int x, int y, int z) {
        if (!Config.decorationsEnabled || !texturesReady || renderer.hasOverrideBlockTexture()) {
            return false; // all off, textures not loaded yet, or this is the block-breaking crack overlay
        }
        IBlockAccess world = renderer.blockAccess;
        // Only under a water source block: never under running water (the spread from a placed bucket, say).
        if (world == null || !isWater(world, x, y + 1, z) || world.getBlockMetadata(x, y + 1, z) != 0) {
            return false;
        }
        Material material = ground.getMaterial();
        boolean soft = material == Material.ground || material == Material.grass
            || material == Material.sand
            || material == Material.clay;
        boolean rock = material == Material.rock;
        if (!soft && !rock) {
            return false;
        }

        // How deep is the water, and is there open air above it?
        int depth = 1;
        while (depth < 6 && isWater(world, x, y + 1 + depth, z)) {
            ++depth;
        }
        int surfaceY = y + 1 + depth;
        boolean airAbove = world.getBlock(x, surfaceY, z)
            .isAir(world, x, surfaceY, z);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        boolean saltWater = biome != null && (is(biome, Type.OCEAN) || is(biome, Type.BEACH));

        int hash = hash(x, y, z);
        boolean drew = false;

        if (rock) {
            if (roll(hash, 4, Config.STONE_ALGAE)) {
                drawStoneAlgae(world, ground, x, y, z, hash);
                drew = true;
            }
            return drew;
        }

        // Things lying on the bottom
        if (roll(hash, 26, Config.PEBBLES)) {
            drawPebbles(world, ground, x, y, z, hash);
            drew = true;
        }
        if (depth >= 2 && roll(hash, 20, Config.DRIFTWOOD)) {
            drawDriftwood(world, ground, x, y, z, hash);
            return true; // the log takes the whole spot
        }
        if (roll(hash, 16, Config.MEDIUM_ROCKS)) {
            drawRock(world, ground, x, y, z, hash, 0.17D);
            return true;
        }

        // Plants
        if (depth == 1) {
            if (airAbove && !saltWater && ground != Blocks.gravel) {
                Shore plant = pickShorePlant(climateOf(biome), hash);
                if (plant != null && roll(hash, 4, plant.config) && nearShore(world, x, y + 1, z)) {
                    drawShorePlant(world, ground, x, y, z, plant, hash);
                    drew = true;
                }
            }
            return drew;
        }

        boolean fresh = !saltWater && depth <= 4;
        boolean lake = biome == null || !is(biome, Type.RIVER);
        Decor[] options = new Decor[3];
        int count = 0;
        if (fresh && Config.EELGRASS.enabled) {
            options[count++] = Config.EELGRASS;
        }
        if (fresh && lake && Config.PONDWEED.enabled) {
            options[count++] = Config.PONDWEED;
        }
        if (Config.ALGAE.enabled) {
            options[count++] = Config.ALGAE;
        }
        if (count == 0) {
            return drew;
        }
        Decor pick = options[((hash >>> 12) & 0xFF) % count];
        if (roll(hash, 4, pick)) {
            IIcon[] icons = pick == Config.EELGRASS ? eelgrass : pick == Config.PONDWEED ? pondweed : algae;
            drawUnderwaterPlant(world, ground, x, y, z, depth, icons, pick == Config.ALGAE, hash);
            drew = true;
        }
        return drew;
    }

    /** One of the enabled shoreline plants for this climate, picked by the spot's hash; null if none. */
    private static Shore pickShorePlant(int climate, int hash) {
        Shore[] options = new Shore[Shore.values().length];
        int count = 0;
        for (Shore plant : Shore.values()) {
            if ((plant.climates & climate) != 0 && plant.config.enabled) {
                options[count++] = plant;
            }
        }
        return count == 0 ? null : options[((hash >>> 12) & 0xFF) % count];
    }

    /** True if land (anything solid at water level) is within 2 blocks, so the plant is on a bank, not mid-river. */
    private static boolean nearShore(IBlockAccess world, int x, int waterY, int z) {
        for (int dx = -SHORE_DISTANCE; dx <= SHORE_DISTANCE; ++dx) {
            for (int dz = -SHORE_DISTANCE; dz <= SHORE_DISTANCE; ++dz) {
                if ((dx != 0 || dz != 0) && world.getBlock(x + dx, waterY, z + dz)
                    .getMaterial()
                    .isSolid()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int climateOf(BiomeGenBase biome) {
        if (biome == null) {
            return TEMPERATE;
        }
        if (is(biome, Type.SNOWY) || is(biome, Type.COLD) || is(biome, Type.CONIFEROUS) || is(biome, Type.MOUNTAIN)) {
            return COLD;
        }
        if (is(biome, Type.JUNGLE) || is(biome, Type.SAVANNA) || (is(biome, Type.HOT) && !is(biome, Type.DRY))) {
            return TROPICAL;
        }
        return TEMPERATE;
    }

    private static boolean is(BiomeGenBase biome, Type type) {
        return BiomeDictionary.isBiomeOfType(biome, type);
    }

    /** Vanilla water only: other mods' liquids that use the water material (BuildCraft oil, say) don't count. */
    private static boolean isWater(IBlockAccess world, int x, int y, int z) {
        return FreshwaterHabitat.isVanillaWater(world, x, y, z);
    }

    /**
     * True if this spot is picked for a decoration with this population (0-64). Different shifts = independent rolls.
     */
    private static boolean roll(int hash, int shift, Decor decor) {
        return decor.enabled && ((hash >>> shift) & 63) < decor.population;
    }

    // ---------------------------------------------------------------- plants

    private static void drawShorePlant(IBlockAccess world, Block ground, int x, int y, int z, Shore plant, int hash) {
        int variant = variant(hash);
        double cx = x + 0.5D + offset(hash, 8);
        double cz = z + 0.5D + offset(hash, 14);
        double angle = angle(hash);
        double topHeight = plant.topMin + ((hash >>> 20) & 15) / 15.0D * (plant.topMax - plant.topMin);
        Tessellator t = Tessellator.instance;
        AngelicaShaderCompat.beginGrass();
        try {
            light(t, world, ground, x, y + 1, z, shade(hash));
            tuft(t, plant.bottom[variant], cx, y + 1.0D, cz, plant.halfWidth, 1.0D, angle);
            light(t, world, ground, x, y + 2, z, shade(hash));
            tuft(t, plant.top[variant], cx, y + 2.0D, cz, plant.halfWidth, topHeight, angle);
        } finally {
            AngelicaShaderCompat.end();
        }
    }

    /**
     * Eelgrass and pondweed reach up to just under the surface; algae stays short. Only algae gets the shader sway:
     * eelgrass and pondweed ripple through their animated textures instead.
     */
    private static void drawUnderwaterPlant(IBlockAccess world, Block ground, int x, int y, int z, int depth,
        IIcon[] icons, boolean shortTuft, int hash) {
        double height = shortTuft ? 0.4D + ((hash >>> 20) & 7) / 14.0D
            : Math.min(0.9D + ((hash >>> 20) & 15) / 16.0D, depth - 0.3D);
        Tessellator t = Tessellator.instance;
        boolean sway = shortTuft;
        if (sway) {
            AngelicaShaderCompat.beginGrass();
        }
        try {
            light(t, world, ground, x, y + 1, z, shade(hash));
            tuft(
                t,
                icons[variant(hash)],
                x + 0.5D + offset(hash, 8),
                y + 1.0D,
                z + 0.5D + offset(hash, 14),
                shortTuft ? 0.42D : 0.4D,
                height,
                angle(hash));
        } finally {
            if (sway) {
                AngelicaShaderCompat.end();
            }
        }
    }

    // ---------------------------------------------------------------- on the bottom

    /** A thin layer of green algae patches just above the stone's top face. */
    private static void drawStoneAlgae(IBlockAccess world, Block ground, int x, int y, int z, int hash) {
        Tessellator t = Tessellator.instance;
        light(t, world, ground, x, y + 1, z, shade(hash));
        IIcon icon = stoneAlgae[variant(hash)];
        double top = y + 1.005D;
        // Turned a random quarter so neighbouring stones don't repeat
        double[][] uv = { { icon.getMinU(), icon.getMinV() }, { icon.getMinU(), icon.getMaxV() },
            { icon.getMaxU(), icon.getMaxV() }, { icon.getMaxU(), icon.getMinV() } };
        int turn = (hash >>> 22) & 3;
        double[][] corners = { { x, z }, { x, z + 1.0D }, { x + 1.0D, z + 1.0D }, { x + 1.0D, z } };
        for (int i = 0; i < 4; ++i) {
            double[] c = corners[i];
            double[] u = uv[(i + turn) & 3];
            t.addVertexWithUV(c[0], top, c[1], u[0], u[1]);
        }
    }

    /** 3-5 small flat stones scattered on the bottom. */
    private static void drawPebbles(IBlockAccess world, Block ground, int x, int y, int z, int hash) {
        Tessellator t = Tessellator.instance;
        IIcon icon = Blocks.stone.getIcon(1, 0);
        int count = 3 + ((hash >>> 10) & 1) + ((hash >>> 11) & 1);
        int h = hash;
        for (int i = 0; i < count; ++i) {
            h = h * 1103515245 + 12345;
            double px = x + 0.15D + ((h >>> 8) & 255) / 255.0D * 0.7D;
            double pz = z + 0.15D + ((h >>> 16) & 255) / 255.0D * 0.7D;
            double size = 0.05D + ((h >>> 4) & 15) / 15.0D * 0.06D;
            double tone = 0.6D + ((h >>> 24) & 7) * 0.05D;
            box(
                t,
                world,
                ground,
                x,
                y + 1,
                z,
                icon,
                null,
                px,
                y + 1.0D + size * 0.35D,
                pz,
                size,
                size * 0.35D,
                size * 0.8D,
                ((h >>> 2) & 63) / 64.0D * Math.PI,
                (float) tone);
        }
    }

    /** A short waterlogged log piece lying on its side, at a random angle. */
    private static void drawDriftwood(IBlockAccess world, Block ground, int x, int y, int z, int hash) {
        Tessellator t = Tessellator.instance;
        boolean birch = ((hash >>> 9) & 3) == 0;
        IIcon bark = Blocks.log.getIcon(2, birch ? 2 : 0);
        double radius = 0.13D + ((hash >>> 10) & 3) * 0.02D;
        double length = 0.45D + ((hash >>> 12) & 3) * 0.05D;
        box(
            t,
            world,
            ground,
            x,
            y + 1,
            z,
            bark,
            null,
            x + 0.5D + offset(hash, 14) * 0.5D,
            y + 1.0D + radius,
            z + 0.5D + offset(hash, 18) * 0.5D,
            length,
            radius,
            radius,
            angle(hash) * 4.0D,
            0.5F);
    }

    /**
     * A rock: a main lump plus 1-2 smaller lumps against it, sitting slightly sunk into the bottom. size is the main
     * lump's half-width (0.17 for medium rocks). About a third get a mossy top.
     */
    private static void drawRock(IBlockAccess world, Block ground, int x, int y, int z, int hash, double size) {
        Tessellator t = Tessellator.instance;
        IIcon stone = Blocks.stone.getIcon(1, 0);
        IIcon top = ((hash >>> 6) & 0xFF) % 3 == 0 ? Blocks.mossy_cobblestone.getIcon(1, 0) : stone;
        double cx = x + 0.5D + offset(hash, 14) * (1.0D - size * 2.0D);
        double cz = z + 0.5D + offset(hash, 18) * (1.0D - size * 2.0D);
        double yaw = angle(hash) * 4.0D;
        float tone = 0.75F + ((hash >>> 24) & 3) * 0.05F;
        double hy = size * 0.7D;
        box(
            t,
            world,
            ground,
            x,
            y + 1,
            z,
            stone,
            top,
            cx,
            y + 1.0D + hy * 0.85D,
            cz,
            size,
            hy,
            size * 0.85D,
            yaw,
            tone);

        int lumps = 1 + ((hash >>> 26) & 1);
        int h = hash;
        for (int i = 0; i < lumps; ++i) {
            h = h * 1103515245 + 12345;
            double a = yaw + ((h >>> 8) & 255) / 255.0D * Math.PI * 2.0D;
            double s = size * (0.5D + ((h >>> 16) & 7) / 28.0D);
            double lx = cx + Math.cos(a) * size * 0.8D;
            double lz = cz + Math.sin(a) * size * 0.8D;
            double ly = s * 0.65D;
            box(
                t,
                world,
                ground,
                x,
                y + 1,
                z,
                stone,
                top,
                lx,
                y + 1.0D + ly * 0.8D,
                lz,
                s,
                ly,
                s * 0.9D,
                a,
                tone * 0.95F);
        }
    }

    // ---------------------------------------------------------------- drawing

    /** Lighting for the block the decoration sits in, with a shade multiplier. */
    private static void light(Tessellator t, IBlockAccess world, Block ground, int x, int y, int z, float shade) {
        t.setBrightness(ground.getMixedBrightnessForBlock(world, x, y, z));
        t.setColorOpaque_F(shade, shade, shade);
    }

    /**
     * Two crossed planes (like tall grass), each drawn from both sides, standing on (cx, bottom, cz). halfWidth is
     * half of each plane's width; angle turns the pair.
     */
    private static void tuft(Tessellator t, IIcon icon, double cx, double bottom, double cz, double halfWidth,
        double height, double angle) {
        double top = bottom + height;
        double u0 = icon.getMinU();
        double u1 = icon.getMaxU();
        double v0 = icon.getMinV();
        double v1 = icon.getMaxV();
        for (int plane = 0; plane < 2; ++plane) {
            double a = angle + plane * Math.PI / 2.0D;
            double dx = Math.cos(a) * halfWidth;
            double dz = Math.sin(a) * halfWidth;
            // front
            t.addVertexWithUV(cx - dx, bottom, cz - dz, u0, v1);
            t.addVertexWithUV(cx - dx, top, cz - dz, u0, v0);
            t.addVertexWithUV(cx + dx, top, cz + dz, u1, v0);
            t.addVertexWithUV(cx + dx, bottom, cz + dz, u1, v1);
            // back
            t.addVertexWithUV(cx + dx, bottom, cz + dz, u1, v1);
            t.addVertexWithUV(cx + dx, top, cz + dz, u1, v0);
            t.addVertexWithUV(cx - dx, top, cz - dz, u0, v0);
            t.addVertexWithUV(cx - dx, bottom, cz - dz, u0, v1);
        }
    }

    /**
     * A box centred on (cx, cy, cz), half-sizes hx (along its length), hy (up) and hz, turned by yaw. Faces are shaded
     * like a block (top brightest), times tone. The texture is cropped to the box's size so it isn't squashed.
     */
    private static void box(Tessellator t, IBlockAccess world, Block ground, int bx, int by, int bz, IIcon icon,
        IIcon topIcon, double cx, double cy, double cz, double hx, double hy, double hz, double yaw, float tone) {
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double[][] c = new double[8][];
        for (int i = 0; i < 8; ++i) {
            double lx = (i & 1) == 0 ? -hx : hx;
            double ly = (i & 2) == 0 ? -hy : hy;
            double lz = (i & 4) == 0 ? -hz : hz;
            c[i] = new double[] { cx + lx * cos - lz * sin, cy + ly, cz + lx * sin + lz * cos };
        }
        t.setBrightness(ground.getMixedBrightnessForBlock(world, bx, by, bz));
        // corner indices per face, wound counter-clockwise seen from outside
        int[][] faces = { { 2, 6, 7, 3 }, { 0, 1, 5, 4 }, { 0, 2, 3, 1 }, { 4, 5, 7, 6 }, { 0, 4, 6, 2 },
            { 1, 3, 7, 5 } };
        float[] faceShade = { 1.0F, 0.5F, 0.8F, 0.8F, 0.6F, 0.6F };
        for (int f = 0; f < faces.length; ++f) {
            IIcon faceIcon = f == 0 && topIcon != null ? topIcon : icon;
            double u0 = faceIcon.getMinU();
            double v0 = faceIcon.getMinV();
            double du = (faceIcon.getMaxU() - u0) * Math.min(1.0D, hx * 2.0D);
            double dv = (faceIcon.getMaxV() - v0) * Math.min(1.0D, (f == 0 ? hz : hy) * 4.0D);
            float s = faceShade[f] * tone;
            t.setColorOpaque_F(s, s, s);
            int[] q = faces[f];
            t.addVertexWithUV(c[q[0]][0], c[q[0]][1], c[q[0]][2], u0, v0);
            t.addVertexWithUV(c[q[1]][0], c[q[1]][1], c[q[1]][2], u0, v0 + dv);
            t.addVertexWithUV(c[q[2]][0], c[q[2]][1], c[q[2]][2], u0 + du, v0 + dv);
            t.addVertexWithUV(c[q[3]][0], c[q[3]][1], c[q[3]][2], u0 + du, v0);
        }
    }

    // ---------------------------------------------------------------- per-position randomness

    /** A fixed pseudo-random number for a block position (the same everywhere, every time). */
    static int hash(int x, int y, int z) {
        long h = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
        h = h * h * 42317861L + h * 11L;
        h ^= h >>> 29;
        return (int) (h >> 16);
    }

    private static int variant(int hash) {
        return ((hash >>> 24) & 0x7F) % VARIANTS;
    }

    /** Sideways nudge of up to +/-0.2 blocks. */
    private static double offset(int hash, int shift) {
        return (((hash >>> shift) & 15) / 15.0D - 0.5D) * 0.4D;
    }

    private static double angle(int hash) {
        return ((hash >>> 2) & 31) / 32.0D * Math.PI / 2.0D;
    }

    private static float shade(int hash) {
        return 0.85F + ((hash >>> 16) & 3) * 0.05F;
    }
}
