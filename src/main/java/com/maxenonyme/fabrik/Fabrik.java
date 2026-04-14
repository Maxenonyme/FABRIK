package com.maxenonyme.fabrik;

import com.maxenonyme.fabrik.client.ClientEvents;
import com.maxenonyme.fabrik.entity.ModEntities;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(Fabrik.MODID)
public class Fabrik {
    public static final String MODID = "fabrik";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Fabrik(IEventBus modEventBus) {
        // Register entity types
        ModEntities.register(modEventBus);

        // Register common (both-sides) events directly on the mod bus
        modEventBus.addListener(CommonEvents::onAttributeCreation);

        // Register client-only events only when running on the client,
        // preventing ClassNotFound errors on dedicated servers
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEvents.register(modEventBus);
        }

        LOGGER.info("FABRIK Mod Initialized!");
    }
}
