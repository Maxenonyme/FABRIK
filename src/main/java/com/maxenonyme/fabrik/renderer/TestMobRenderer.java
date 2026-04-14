package com.maxenonyme.fabrik.renderer;

import com.maxenonyme.fabrik.entity.TestMobEntity;
import com.maxenonyme.fabrik.model.TestMobModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TestMobRenderer extends GeoEntityRenderer<TestMobEntity> {

    public TestMobRenderer(EntityRendererProvider.Context context) {
        super(context, new TestMobModel());
    }
}
