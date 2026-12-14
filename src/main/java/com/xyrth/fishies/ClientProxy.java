package com.xyrth.fishies;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Keyboard;

import com.xyrth.fishies.client.BaitTooltip;
import com.xyrth.fishies.client.SunglassesGlow;
import com.xyrth.fishies.client.decor.RiverDecorations;
import com.xyrth.fishies.client.gui.FightHud;
import com.xyrth.fishies.client.gui.GuiFishingLog;
import com.xyrth.fishies.client.gui.GuiTacklebox;
import com.xyrth.fishies.client.gui.GuiTourneyStart;
import com.xyrth.fishies.client.gui.ServerBestNotice;
import com.xyrth.fishies.client.gui.TourneyHud;
import com.xyrth.fishies.client.log.ClientFishingLog;
import com.xyrth.fishies.client.log.ClientServerRecords;
import com.xyrth.fishies.client.model.ModelAfricanLungfish;
import com.xyrth.fishies.client.model.ModelAlligatorGar;
import com.xyrth.fishies.client.model.ModelArapaima;
import com.xyrth.fishies.client.model.ModelBlazeEel;
import com.xyrth.fishies.client.model.ModelBlindCavefish;
import com.xyrth.fishies.client.model.ModelBullShark;
import com.xyrth.fishies.client.model.ModelCarp;
import com.xyrth.fishies.client.model.ModelCatfish;
import com.xyrth.fishies.client.model.ModelCaveCrayfish;
import com.xyrth.fishies.client.model.ModelCaveEel;
import com.xyrth.fishies.client.model.ModelChainPickerel;
import com.xyrth.fishies.client.model.ModelCinderCarp;
import com.xyrth.fishies.client.model.ModelClotfish;
import com.xyrth.fishies.client.model.ModelCrawfish;
import com.xyrth.fishies.client.model.ModelElectricEel;
import com.xyrth.fishies.client.model.ModelGhastGar;
import com.xyrth.fishies.client.model.ModelGiantRiverPrawn;
import com.xyrth.fishies.client.model.ModelGlassShrimp;
import com.xyrth.fishies.client.model.ModelGlowfin;
import com.xyrth.fishies.client.model.ModelGoliathTigerfish;
import com.xyrth.fishies.client.model.ModelGolomyanka;
import com.xyrth.fishies.client.model.ModelHeartfish;
import com.xyrth.fishies.client.model.ModelLeechLamprey;
import com.xyrth.fishies.client.model.ModelLenok;
import com.xyrth.fishies.client.model.ModelMagmaMinnow;
import com.xyrth.fishies.client.model.ModelMarrowEel;
import com.xyrth.fishies.client.model.ModelMittenCrab;
import com.xyrth.fishies.client.model.ModelMoltenLeviathan;
import com.xyrth.fishies.client.model.ModelObsidianRay;
import com.xyrth.fishies.client.model.ModelOctopus;
import com.xyrth.fishies.client.model.ModelOlm;
import com.xyrth.fishies.client.model.ModelOzarkCavefish;
import com.xyrth.fishies.client.model.ModelPaddlefish;
import com.xyrth.fishies.client.model.ModelPanfish;
import com.xyrth.fishies.client.model.ModelPike;
import com.xyrth.fishies.client.model.ModelPiranha;
import com.xyrth.fishies.client.model.ModelPufferfish;
import com.xyrth.fishies.client.model.ModelPumicePuffer;
import com.xyrth.fishies.client.model.ModelRedBelliedPacu;
import com.xyrth.fishies.client.model.ModelRiverFish;
import com.xyrth.fishies.client.model.ModelSawfish;
import com.xyrth.fishies.client.model.ModelSiberianSturgeon;
import com.xyrth.fishies.client.model.ModelSturgeon;
import com.xyrth.fishies.client.model.ModelTadpoleShrimp;
import com.xyrth.fishies.client.model.ModelVeinWorm;
import com.xyrth.fishies.client.model.ModelVisceralAngler;
import com.xyrth.fishies.client.model.ModelZander;
import com.xyrth.fishies.client.render.RenderCrawfish;
import com.xyrth.fishies.client.render.RenderCrustacean;
import com.xyrth.fishies.client.render.RenderJellyfish;
import com.xyrth.fishies.client.render.RenderStingray;
import com.xyrth.fishies.client.render.RenderSwimmingFish;
import com.xyrth.fishies.client.render.RenderWaterSpit;
import com.xyrth.fishies.client.sound.BlueCrawfishSounds;
import com.xyrth.fishies.client.tourney.ClientTourneys;
import com.xyrth.fishies.compat.NEICompat;
import com.xyrth.fishies.entity.EntityAfricanLungfish;
import com.xyrth.fishies.entity.EntityAlligatorGar;
import com.xyrth.fishies.entity.EntityAmericanShad;
import com.xyrth.fishies.entity.EntityArapaima;
import com.xyrth.fishies.entity.EntityArcherfish;
import com.xyrth.fishies.entity.EntityArcticChar;
import com.xyrth.fishies.entity.EntityArcticGrayling;
import com.xyrth.fishies.entity.EntityBalaShark;
import com.xyrth.fishies.entity.EntityBarbel;
import com.xyrth.fishies.entity.EntityBlackCrappie;
import com.xyrth.fishies.entity.EntityBlackPiranha;
import com.xyrth.fishies.entity.EntityBlazeEel;
import com.xyrth.fishies.entity.EntityBlindCaveEel;
import com.xyrth.fishies.entity.EntityBlindCavefish;
import com.xyrth.fishies.entity.EntityBluegill;
import com.xyrth.fishies.entity.EntityBowfin;
import com.xyrth.fishies.entity.EntityBullShark;
import com.xyrth.fishies.entity.EntityBullTrout;
import com.xyrth.fishies.entity.EntityBurbot;
import com.xyrth.fishies.entity.EntityCarp;
import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCaveCrayfish;
import com.xyrth.fishies.entity.EntityCaveOctopus;
import com.xyrth.fishies.entity.EntityChainPickerel;
import com.xyrth.fishies.entity.EntityChub;
import com.xyrth.fishies.entity.EntityCinderCarp;
import com.xyrth.fishies.entity.EntityClotfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntityElectricEel;
import com.xyrth.fishies.entity.EntityFreshwaterDrum;
import com.xyrth.fishies.entity.EntityFreshwaterJellyfish;
import com.xyrth.fishies.entity.EntityGhastGar;
import com.xyrth.fishies.entity.EntityGiantFreshwaterStingray;
import com.xyrth.fishies.entity.EntityGiantRiverPrawn;
import com.xyrth.fishies.entity.EntityGlassShrimp;
import com.xyrth.fishies.entity.EntityGlowfin;
import com.xyrth.fishies.entity.EntityGoliathTigerfish;
import com.xyrth.fishies.entity.EntityGolomyanka;
import com.xyrth.fishies.entity.EntityHeartfish;
import com.xyrth.fishies.entity.EntityLakeSturgeon;
import com.xyrth.fishies.entity.EntityLakeTrout;
import com.xyrth.fishies.entity.EntityLakeWhitefish;
import com.xyrth.fishies.entity.EntityLargemouthBass;
import com.xyrth.fishies.entity.EntityLargetoothSawfish;
import com.xyrth.fishies.entity.EntityLeechLamprey;
import com.xyrth.fishies.entity.EntityLenok;
import com.xyrth.fishies.entity.EntityMagmaMinnow;
import com.xyrth.fishies.entity.EntityMarrowEel;
import com.xyrth.fishies.entity.EntityMbuPufferfish;
import com.xyrth.fishies.entity.EntityMittenCrab;
import com.xyrth.fishies.entity.EntityMoltenLeviathan;
import com.xyrth.fishies.entity.EntityMotoroStingray;
import com.xyrth.fishies.entity.EntityMuskellunge;
import com.xyrth.fishies.entity.EntityNorthernPike;
import com.xyrth.fishies.entity.EntityObsidianRay;
import com.xyrth.fishies.entity.EntityOlm;
import com.xyrth.fishies.entity.EntityOzarkCavefish;
import com.xyrth.fishies.entity.EntityPaddlefish;
import com.xyrth.fishies.entity.EntityPeacockBass;
import com.xyrth.fishies.entity.EntityPumicePuffer;
import com.xyrth.fishies.entity.EntityPumpkinseed;
import com.xyrth.fishies.entity.EntityRainbowSmelt;
import com.xyrth.fishies.entity.EntityRedBelliedPacu;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntitySheefish;
import com.xyrth.fishies.entity.EntityShortheadRedhorse;
import com.xyrth.fishies.entity.EntitySiberianSturgeon;
import com.xyrth.fishies.entity.EntitySignalCrayfish;
import com.xyrth.fishies.entity.EntitySlimySculpin;
import com.xyrth.fishies.entity.EntitySmallmouthBass;
import com.xyrth.fishies.entity.EntityTadpoleShrimp;
import com.xyrth.fishies.entity.EntityTaimen;
import com.xyrth.fishies.entity.EntityTench;
import com.xyrth.fishies.entity.EntityTrout;
import com.xyrth.fishies.entity.EntityVeinWorm;
import com.xyrth.fishies.entity.EntityVisceralAngler;
import com.xyrth.fishies.entity.EntityWalleye;
import com.xyrth.fishies.entity.EntityWaterSpit;
import com.xyrth.fishies.entity.EntityWelsCatfish;
import com.xyrth.fishies.entity.EntityYellowPerch;
import com.xyrth.fishies.entity.EntityZander;
import com.xyrth.fishies.item.FishiesFood;
import com.xyrth.fishies.log.ServerRecords;
import com.xyrth.fishies.network.MessageCatch;
import com.xyrth.fishies.network.MessageFight;
import com.xyrth.fishies.network.MessageServerBest;
import com.xyrth.fishies.tackle.InventoryTacklebox;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

public class ClientProxy extends CommonProxy {

    /** Opens the Fishing Log. F by default; players can change it in Controls. */
    public static KeyBinding logKey;

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        // Salmon and trout share a body shape; each has its own texture and size.
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySalmon.class,
            new RenderSwimmingFish(new ModelRiverFish(), "salmon", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityTrout.class,
            new RenderSwimmingFish(new ModelRiverFish(), "trout", 0.65F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCatfish.class,
            new RenderSwimmingFish(new ModelCatfish(), "catfish", 1.0F));
        // Lake fish. Bass, perch, walleye and peacock bass share the salmon/trout body.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLargemouthBass.class,
            new RenderSwimmingFish(new ModelRiverFish(), "largemouth_bass", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityYellowPerch.class,
            new RenderSwimmingFish(new ModelRiverFish(), "yellow_perch", 0.55F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityWalleye.class,
            new RenderSwimmingFish(new ModelRiverFish(), "walleye", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityPeacockBass.class,
            new RenderSwimmingFish(new ModelRiverFish(), "peacock_bass", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBluegill.class,
            new RenderSwimmingFish(new ModelPanfish(), "bluegill", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityArcherfish.class,
            new RenderSwimmingFish(new ModelPanfish(), "archerfish", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(EntityWaterSpit.class, new RenderWaterSpit());
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMbuPufferfish.class,
            new RenderSwimmingFish(new ModelPufferfish(), "mbu_pufferfish", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBlackPiranha.class,
            new RenderSwimmingFish(new ModelPiranha(), "black_piranha", 0.65F));
        RenderingRegistry.registerEntityRenderingHandler(EntityFreshwaterJellyfish.class, new RenderJellyfish());
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBullShark.class,
            new RenderSwimmingFish(new ModelBullShark(), "bull_shark", 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLargetoothSawfish.class,
            new RenderSwimmingFish(new ModelSawfish(), "largetooth_sawfish", 0.9F));
        // The bala shark shares the salmon and trout body shape.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBalaShark.class,
            new RenderSwimmingFish(new ModelRiverFish(), "bala_shark", 0.45F));
        // Both stingrays share one model, drawn at very different sizes.
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMotoroStingray.class, new RenderStingray("motoro_stingray", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGiantFreshwaterStingray.class,
            new RenderStingray("giant_freshwater_stingray", 1.8F));
        // Cold-water fish: most share the salmon/trout body (the grayling with a sail fin); the burbot and sculpin
        // share
        // the catfish body.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityArcticGrayling.class,
            new RenderSwimmingFish(new ModelRiverFish(true), "arctic_grayling", 0.55F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityTaimen.class,
            new RenderSwimmingFish(new ModelRiverFish(), "taimen", 1.3F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySiberianSturgeon.class,
            new RenderSwimmingFish(new ModelSiberianSturgeon(), "siberian_sturgeon", 0.8F));
        // Rare fish, two found only in each habitat
        RenderingRegistry
            .registerEntityRenderingHandler(EntityLenok.class, new RenderSwimmingFish(new ModelLenok(), "lenok", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGolomyanka.class,
            new RenderSwimmingFish(new ModelGolomyanka(), "golomyanka", 0.35F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityPaddlefish.class,
            new RenderSwimmingFish(new ModelPaddlefish(), "paddlefish", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityZander.class,
            new RenderSwimmingFish(new ModelZander(), "zander", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityChainPickerel.class,
            new RenderSwimmingFish(new ModelChainPickerel(), "chain_pickerel", 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityElectricEel.class,
            new RenderSwimmingFish(new ModelElectricEel(), "electric_eel", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityAfricanLungfish.class,
            new RenderSwimmingFish(new ModelAfricanLungfish(), "african_lungfish", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGoliathTigerfish.class,
            new RenderSwimmingFish(new ModelGoliathTigerfish(), "goliath_tigerfish", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityRedBelliedPacu.class,
            new RenderSwimmingFish(new ModelRedBelliedPacu(), "red_bellied_pacu", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityPumicePuffer.class,
            new RenderSwimmingFish(new ModelPumicePuffer(), "pumice_puffer", 0.55F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMarrowEel.class,
            new RenderSwimmingFish(new ModelMarrowEel(), "marrow_eel", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBullTrout.class,
            new RenderSwimmingFish(new ModelRiverFish(), "bull_trout", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySheefish.class,
            new RenderSwimmingFish(new ModelRiverFish(), "sheefish", 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySlimySculpin.class,
            new RenderSwimmingFish(new ModelCatfish(), "slimy_sculpin", 0.35F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLakeTrout.class,
            new RenderSwimmingFish(new ModelRiverFish(), "lake_trout", 0.95F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityArcticChar.class,
            new RenderSwimmingFish(new ModelRiverFish(), "arctic_char", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLakeWhitefish.class,
            new RenderSwimmingFish(new ModelRiverFish(), "lake_whitefish", 0.65F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBurbot.class,
            new RenderSwimmingFish(new ModelCatfish(), "burbot", 0.85F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityRainbowSmelt.class,
            new RenderSwimmingFish(new ModelRiverFish(), "rainbow_smelt", 0.35F));
        // Temperate-water fish, on the existing bodies: river fish, catfish (wels, bowfin), pike (muskie), panfish
        // (crappie, pumpkinseed) and carp (tench).
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySmallmouthBass.class,
            new RenderSwimmingFish(new ModelRiverFish(), "smallmouth_bass", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBarbel.class,
            new RenderSwimmingFish(new ModelRiverFish(), "barbel", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityChub.class,
            new RenderSwimmingFish(new ModelRiverFish(), "chub", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityShortheadRedhorse.class,
            new RenderSwimmingFish(new ModelRiverFish(), "shorthead_redhorse", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityWelsCatfish.class,
            new RenderSwimmingFish(new ModelCatfish(), "wels_catfish", 1.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMuskellunge.class,
            new RenderSwimmingFish(new ModelPike(), "muskellunge", 1.2F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBlackCrappie.class,
            new RenderSwimmingFish(new ModelPanfish(), "black_crappie", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityPumpkinseed.class,
            new RenderSwimmingFish(new ModelPanfish(), "pumpkinseed", 0.5F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityTench.class, new RenderSwimmingFish(new ModelCarp(), "tench", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBowfin.class,
            new RenderSwimmingFish(new ModelCatfish(), "bowfin", 0.9F));
        // Cave creatures: each has its own model.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCaveOctopus.class,
            new RenderSwimmingFish(new ModelOctopus(), "cave_octopus", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBlindCavefish.class,
            new RenderSwimmingFish(new ModelBlindCavefish(), "blind_cavefish", 0.35F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityOzarkCavefish.class,
            new RenderSwimmingFish(new ModelOzarkCavefish(), "ozark_cavefish", 0.38F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBlindCaveEel.class,
            new RenderSwimmingFish(new ModelCaveEel(), "blind_cave_eel", 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGlowfin.class,
            new RenderSwimmingFish(new ModelGlowfin(), "glowfin", 0.5F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityOlm.class, new RenderSwimmingFish(new ModelOlm(), "olm", 0.55F));

        // Lava Lakes and Blood Pools
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMagmaMinnow.class,
            new RenderSwimmingFish(new ModelMagmaMinnow(), "magma_minnow", 0.4F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCinderCarp.class,
            new RenderSwimmingFish(new ModelCinderCarp(), "cinder_carp", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBlazeEel.class,
            new RenderSwimmingFish(new ModelBlazeEel(), "blaze_eel", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityObsidianRay.class,
            new RenderStingray(new ModelObsidianRay(), "obsidian_ray", 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGhastGar.class,
            new RenderSwimmingFish(new ModelGhastGar(), "ghast_gar", 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMoltenLeviathan.class,
            new RenderSwimmingFish(new ModelMoltenLeviathan(), "molten_leviathan", 1.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLeechLamprey.class,
            new RenderSwimmingFish(new ModelLeechLamprey(), "leech_lamprey", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityClotfish.class,
            new RenderSwimmingFish(new ModelClotfish(), "clotfish", 0.65F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityVeinWorm.class,
            new RenderSwimmingFish(new ModelVeinWorm(), "vein_worm", 0.55F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityHeartfish.class,
            new RenderSwimmingFish(new ModelHeartfish(), "heartfish", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityVisceralAngler.class,
            new RenderSwimmingFish(new ModelVisceralAngler(), "visceral_angler", 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCaveCrayfish.class,
            new RenderCrustacean(new ModelCaveCrayfish(), "cave_crayfish", 0.6F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityCarp.class, new RenderSwimmingFish(new ModelCarp(), "carp", 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityNorthernPike.class,
            new RenderSwimmingFish(new ModelPike(), "northern_pike", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityArapaima.class,
            new RenderSwimmingFish(new ModelArapaima(), "arapaima", 1.0F));

        // River fish added later. Shad shares the salmon/trout body; the drum shares the carp body.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityAmericanShad.class,
            new RenderSwimmingFish(new ModelRiverFish(), "american_shad", 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityFreshwaterDrum.class,
            new RenderSwimmingFish(new ModelCarp(), "freshwater_drum", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLakeSturgeon.class,
            new RenderSwimmingFish(new ModelSturgeon(), "lake_sturgeon", 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityAlligatorGar.class,
            new RenderSwimmingFish(new ModelAlligatorGar(), "alligator_gar", 0.9F));

        // Crustaceans. The signal crayfish shares the crawfish body; the glass shrimp swims and is see-through.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMittenCrab.class,
            new RenderCrustacean(new ModelMittenCrab(), "mitten_crab", 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGiantRiverPrawn.class,
            new RenderCrustacean(new ModelGiantRiverPrawn(), "giant_river_prawn", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityTadpoleShrimp.class,
            new RenderCrustacean(new ModelTadpoleShrimp(), "tadpole_shrimp", 0.45F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySignalCrayfish.class,
            new RenderCrustacean(new ModelCrawfish(), "signal_crayfish", 0.6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGlassShrimp.class,
            new RenderSwimmingFish(new ModelGlassShrimp(), "glass_shrimp", 0.4F, true));

        RenderingRegistry.registerEntityRenderingHandler(
            EntityCrawfish.class,
            new RenderCrawfish(new ModelCrawfish(), new ModelCrawfish()));

        // Looping sound for blue crawfish near the player.
        FMLCommonHandler.instance()
            .bus()
            .register(new BlueCrawfishSounds());

        // Fishing Log key
        logKey = new KeyBinding("key.fishies.log", Keyboard.KEY_F, "key.categories.fishies");
        ClientRegistry.registerKeyBinding(logKey);
        FMLCommonHandler.instance()
            .bus()
            .register(this);

        // River decorations: their textures (the drawing itself is hooked in by MixinRenderBlocks)
        MinecraftForge.EVENT_BUS.register(new RiverDecorations());

        // Tension fishing: the line bar over the hotbar while fighting a fish
        FightHud fightHud = new FightHud();
        MinecraftForge.EVENT_BUS.register(fightHud);
        FMLCommonHandler.instance()
            .bus()
            .register(fightHud);

        // "Fishing Bait" line on bait items
        MinecraftForge.EVENT_BUS.register(new BaitTooltip());

        // Polarized Sunglasses: lava fish glow through the lava while they're worn
        MinecraftForge.EVENT_BUS.register(new SunglassesGlow());

        // Fishing Tourneys: the standings box while you're in one
        MinecraftForge.EVENT_BUS.register(new TourneyHud());
        // With NEI: drag items from its panel onto the Start a Fishing Tourney window's slots
        if (Loader.isModLoaded("NotEnoughItems")) {
            NEICompat.register();
        }

        // Server Biggest / Smallest announcement: drawn over the game (Forge bus), its fish animated each tick (FML
        // bus)
        ServerBestNotice notice = new ServerBestNotice();
        MinecraftForge.EVENT_BUS.register(notice);
        FMLCommonHandler.instance()
            .bus()
            .register(notice);
    }

    /**
     * Settings changed in the Mod Options screen: re-read them, save, and rebuild the visible chunks so decoration
     * changes show straight away.
     */
    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!Fishies.MODID.equals(event.modID)) {
            return;
        }
        Config.load();
        if (Config.configuration.hasChanged()) {
            Config.configuration.save();
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.renderGlobal != null && mc.theWorld != null) {
            mc.renderGlobal.loadRenderers();
        }
    }

    /** Opens the Fishing Log when its key is pressed in game (not while another screen is open). */
    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (logKey.isPressed() && mc.currentScreen == null && mc.thePlayer != null) {
            mc.displayGuiScreen(new GuiFishingLog());
        }
    }

    /** The server sent the whole log (on login). Network thread, so hand it to the game thread. */
    @Override
    public void receiveFishingLog(final NBTTagCompound log) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    ClientFishingLog.LOG.readFromNBT(log);
                }
            });
    }

    /** Client: the GUI for an item window (see FishiesGuiHandler). */
    @Override
    public Object clientGui(int id, EntityPlayer player, int x) {
        if (id == FishiesGuiHandler.TACKLEBOX) {
            return new GuiTacklebox(player.inventory, new InventoryTacklebox(player, x));
        }
        return null;
    }

    /** This player's view of the Fishing Tourneys arrived. */
    @Override
    public void receiveTourneys(final NBTTagCompound data) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    ClientTourneys.read(data);
                }
            });
    }

    /** /fishies tourney start: open the Start a Fishing Tourney window. */
    @Override
    public void openTourneyStart() {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer != null) {
                        mc.displayGuiScreen(new GuiTourneyStart(mc.thePlayer));
                    }
                }
            });
    }

    @Override
    public void openTourneyStop() {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer != null) {
                        mc.displayGuiScreen(GuiFishingLog.stopWindow());
                    }
                }
            });
    }

    /** The server's records arrived (on login, or someone set a new one). */
    @Override
    public void receiveServerRecords(final NBTTagCompound records) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    ClientServerRecords.read(records);
                }
            });
    }

    /** The state of this player's tension fight, for the line bar. */
    @Override
    public void receiveFight(final MessageFight message) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    FightHud.receive(message);
                }
            });
    }

    /**
     * Someone set a new Server Biggest or Server Smallest: a gold chat line for everyone (in their own units) and,
     * unless turned off, the big on-screen announcement. Both only where records are shown (a server or a world opened
     * to LAN).
     */
    @Override
    public void receiveServerBest(final MessageServerBest message) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer == null || !ClientServerRecords.shown()) {
                        return;
                    }
                    FishiesFood food = FishiesFood.byDamage(message.food);
                    ServerRecords.Kind kind = ServerRecords.Kind.values()[message.kind];
                    ChatComponentTranslation chat = new ChatComponentTranslation(
                        kind == ServerRecords.Kind.SMALLEST ? "fishies.notice.chat.smallest"
                            : "fishies.notice.chat.biggest",
                        message.name,
                        ClientFishingLog.formatWeight(message.weight),
                        ClientFishingLog.speciesName(food));
                    chat.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD));
                    mc.thePlayer.addChatMessage(chat);
                    if (Config.serverBestNotice) {
                        ServerBestNotice.show(kind, food, message.name, message.weight);
                    }
                }
            });
    }

    /**
     * The player landed a fish: add it to the log copy and tell them, in chat, its length and weight in their units,
     * and whether it's a new personal best.
     */
    @Override
    public void receiveCatch(final MessageCatch message) {
        Minecraft.getMinecraft()
            .func_152344_a(new Runnable() {

                @Override
                public void run() {
                    FishiesFood food = FishiesFood.byDamage(message.food);
                    ClientFishingLog.LOG.record(food, message.length, message.weight, message.date, message.shiny);
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer == null) {
                        return;
                    }
                    ChatComponentTranslation chat = new ChatComponentTranslation(
                        "fishies.catch",
                        ClientFishingLog.speciesName(food),
                        ClientFishingLog.formatLength(message.length),
                        ClientFishingLog.formatWeight(message.weight));
                    chat.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.AQUA));
                    if (message.newBest) {
                        ChatComponentTranslation best = new ChatComponentTranslation("fishies.catch.best");
                        best.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD));
                        chat.appendSibling(new ChatComponentText(" "))
                            .appendSibling(best);
                    }
                    mc.thePlayer.addChatMessage(chat);
                    if (message.shiny) {
                        ChatComponentTranslation shiny = new ChatComponentTranslation("fishies.catch.shiny");
                        shiny.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD));
                        mc.thePlayer.addChatMessage(shiny);
                    }
                }
            });
    }
}
