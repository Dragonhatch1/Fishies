package com.xyrth.fishies;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;

import com.xyrth.fishies.client.model.ModelAlligatorGar;
import com.xyrth.fishies.client.model.ModelArapaima;
import com.xyrth.fishies.client.model.ModelCarp;
import com.xyrth.fishies.client.model.ModelCatfish;
import com.xyrth.fishies.client.model.ModelCrawfish;
import com.xyrth.fishies.client.model.ModelGiantRiverPrawn;
import com.xyrth.fishies.client.model.ModelGlassShrimp;
import com.xyrth.fishies.client.model.ModelMittenCrab;
import com.xyrth.fishies.client.model.ModelPanfish;
import com.xyrth.fishies.client.model.ModelPike;
import com.xyrth.fishies.client.model.ModelRiverFish;
import com.xyrth.fishies.client.model.ModelSturgeon;
import com.xyrth.fishies.client.model.ModelTadpoleShrimp;
import com.xyrth.fishies.client.render.RenderCrawfish;
import com.xyrth.fishies.client.render.RenderCrustacean;
import com.xyrth.fishies.client.render.RenderSwimmingFish;
import com.xyrth.fishies.client.sound.BlueCrawfishSounds;
import com.xyrth.fishies.entity.EntityAlligatorGar;
import com.xyrth.fishies.entity.EntityAmericanShad;
import com.xyrth.fishies.entity.EntityArapaima;
import com.xyrth.fishies.entity.EntityBluegill;
import com.xyrth.fishies.entity.EntityCarp;
import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntityFreshwaterDrum;
import com.xyrth.fishies.entity.EntityGiantRiverPrawn;
import com.xyrth.fishies.entity.EntityGlassShrimp;
import com.xyrth.fishies.entity.EntityLakeSturgeon;
import com.xyrth.fishies.entity.EntityLargemouthBass;
import com.xyrth.fishies.entity.EntityMittenCrab;
import com.xyrth.fishies.entity.EntityNorthernPike;
import com.xyrth.fishies.entity.EntityPeacockBass;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntitySignalCrayfish;
import com.xyrth.fishies.entity.EntityTadpoleShrimp;
import com.xyrth.fishies.entity.EntityTrout;
import com.xyrth.fishies.entity.EntityWalleye;
import com.xyrth.fishies.entity.EntityYellowPerch;

public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        // Salmon and trout share a body shape; each has its own texture and size.
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySalmon.class, new RenderSwimmingFish(new ModelRiverFish(), "salmon", 0.75F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityTrout.class, new RenderSwimmingFish(new ModelRiverFish(), "trout", 0.65F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityCatfish.class, new RenderSwimmingFish(new ModelCatfish(), "catfish", 1.0F));
        // Lake fish. Bass, perch, walleye and peacock bass share the salmon/trout body.
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLargemouthBass.class,
            new RenderSwimmingFish(new ModelRiverFish(), "largemouth_bass", 0.8F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityYellowPerch.class,
            new RenderSwimmingFish(new ModelRiverFish(), "yellow_perch", 0.55F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityWalleye.class, new RenderSwimmingFish(new ModelRiverFish(), "walleye", 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityPeacockBass.class,
            new RenderSwimmingFish(new ModelRiverFish(), "peacock_bass", 0.8F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBluegill.class, new RenderSwimmingFish(new ModelPanfish(), "bluegill", 0.6F));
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
    }
}
