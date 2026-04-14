package com.maxenonyme.fabrik.client;

import com.maxenonyme.fabrik.client.debug.IKDebugRenderer;
import com.maxenonyme.fabrik.entity.ModEntities;
import com.maxenonyme.fabrik.renderer.TestMobRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

public class ClientEvents {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientEvents::onRegisterRenderers);
        NeoForge.EVENT_BUS.addListener(IKDebugRenderer::onRenderLevel);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TEST_MOB.get(), TestMobRenderer::new);
    }
}
