package com.xyrth.fishies;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;

import com.xyrth.fishies.client.model.ModelCatfish;
import com.xyrth.fishies.client.model.ModelCrawfish;
import com.xyrth.fishies.client.model.ModelRiverFish;
import com.xyrth.fishies.client.render.RenderCrawfish;
import com.xyrth.fishies.client.render.RenderSwimmingFish;
import com.xyrth.fishies.client.sound.BlueCrawfishSounds;
import com.xyrth.fishies.entity.EntityCatfish;
import com.xyrth.fishies.entity.EntityCrawfish;
import com.xyrth.fishies.entity.EntitySalmon;
import com.xyrth.fishies.entity.EntityTrout;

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
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCrawfish.class,
            new RenderCrawfish(new ModelCrawfish(), new ModelCrawfish()));

        // Looping sound for blue crawfish near the player.
        FMLCommonHandler.instance()
            .bus()
            .register(new BlueCrawfishSounds());
    }
}
