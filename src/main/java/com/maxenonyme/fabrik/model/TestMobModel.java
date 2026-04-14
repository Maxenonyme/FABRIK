package com.maxenonyme.fabrik.model;

import com.maxenonyme.fabrik.Fabrik;
import com.maxenonyme.fabrik.entity.TestMobEntity;
import com.maxenonyme.fabrik.entity.ik.IKController;
import com.maxenonyme.fabrik.entity.ik.IKLeg;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

import java.util.Optional;

public class TestMobModel extends GeoModel<TestMobEntity> {

    private static final ResourceLocation MODEL_LOC =
        ResourceLocation.fromNamespaceAndPath(Fabrik.MODID, "geo/test.geo.json");

    private static final ResourceLocation TEXTURE_LOC =
        ResourceLocation.fromNamespaceAndPath(Fabrik.MODID, "texture/texture.png");

    private static final ResourceLocation ANIMATION_LOC =
        ResourceLocation.fromNamespaceAndPath(Fabrik.MODID, "animations/test.animation.json");

    public static boolean DEBUG_FORCE_ROT = true;

    private boolean warnedBones = false;

    @Override
    public ResourceLocation getModelResource(TestMobEntity animatable) { return MODEL_LOC; }

    @Override
    public ResourceLocation getTextureResource(TestMobEntity animatable) { return TEXTURE_LOC; }

    @Override
    public ResourceLocation getAnimationResource(TestMobEntity animatable) { return ANIMATION_LOC; }

    @Override
    public void setCustomAnimations(TestMobEntity animatable,
                                    long instanceId,
                                    AnimationState<TestMobEntity> animationState) {
        if (!animatable.level().isClientSide()) return;

        IKController ikController = animatable.getIKController();
        ikController.update(animatable, animationState.getPartialTick());

        for (IKLeg leg : ikController.getLegs()) {
            Optional<GeoBone> thighOpt = getBone(leg.thighBoneName);
            Optional<GeoBone> calfOpt  = getBone(leg.calfBoneName);

            if (!warnedBones) {
                if (thighOpt.isEmpty())
                    Fabrik.LOGGER.warn("[FABRIK IK] Bone not found: '{}'", leg.thighBoneName);
                if (calfOpt.isEmpty())
                    Fabrik.LOGGER.warn("[FABRIK IK] Bone not found: '{}'", leg.calfBoneName);
            }

            if (DEBUG_FORCE_ROT) {
                thighOpt.ifPresent(b -> b.setRotX(0.5f));
                calfOpt.ifPresent(b  -> b.setRotX(-0.5f));
            } else {
                thighOpt.ifPresent(b -> b.setRotX(leg.computedThighAngle));
                calfOpt.ifPresent(b  -> b.setRotX(leg.computedCalfAngle));
            }
        }

        warnedBones = true;
    }
}
