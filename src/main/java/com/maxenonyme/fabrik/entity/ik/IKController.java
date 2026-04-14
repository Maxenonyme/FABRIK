package com.maxenonyme.fabrik.entity.ik;

import com.maxenonyme.fabrik.client.debug.IKDebugRenderer;
import com.maxenonyme.fabrik.entity.TestMobEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class IKController {

    public static float SAG_OFFSET = 0.05f;
    public static float CYCLE_SPEED = 1.8f;
    public static float SWING_AMPLITUDE = 0.35f;
    public static float CALF_LIFT_FACTOR = 0.5f;

    private final List<IKLeg> legs = new ArrayList<>();

    public void addLeg(IKLeg leg) {
        legs.add(leg);
    }

    public List<IKLeg> getLegs() {
        return legs;
    }

    public void update(TestMobEntity entity, float partialTick) {
        float yawDeg = entity.getYRot();
        Vec3 entityPos = entity.position();

        float walkPhase = entity.moveDist * CYCLE_SPEED * (float) (2.0 * Math.PI);
        float speed = (float) entity.getDeltaMovement().horizontalDistance();
        float swingStrength = Math.min(speed * 8.0f, 1.0f);
        float swingAmp = SWING_AMPLITUDE * swingStrength;

        for (IKLeg leg : legs) {
            solveTerrainIK(entity, entityPos, yawDeg, leg);
            applyWalkSwing(leg, walkPhase, swingAmp);
        }
    }

    private void solveTerrainIK(TestMobEntity entity, Vec3 entityPos,
            float yawDeg, IKLeg leg) {
        Vec3 hipWorld = entityPos.add(rotateByYaw(leg.attachmentOffset, yawDeg));
        Vec3 rayStart = hipWorld;
        Vec3 rayEnd = hipWorld.add(0, -3.0, 0);

        HitResult hit = entity.level().clip(new ClipContext(
                rayStart, rayEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                entity));

        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 groundPos = hit.getLocation().add(0, SAG_OFFSET, 0);

            float vertDist = (float) (hipWorld.y - groundPos.y);
            double dx = groundPos.x - hipWorld.x;
            double dz = groundPos.z - hipWorld.z;
            float horizDist = (float) Math.sqrt(dx * dx + dz * dz);

            float[] angles = IKMath.solve(leg.thighLength, leg.calfLength,
                    vertDist, horizDist);

            leg.computedThighAngle = angles[0];
            leg.computedCalfAngle  = angles[1];
            leg.hasGroundContact   = true;

            IKDebugRenderer.addLine(rayStart, rayEnd, 1f, 0f, 0f);
            IKDebugRenderer.addLine(hipWorld, groundPos, 0f, 1f, 0f);
            IKDebugRenderer.addCross(groundPos, 0.08f, 1f, 1f, 0f);
        } else {
            leg.computedThighAngle = lerp(leg.computedThighAngle, 0f, 0.1f);
            leg.computedCalfAngle = lerp(leg.computedCalfAngle, 0f, 0.1f);
            leg.hasGroundContact = false;

            IKDebugRenderer.addLine(rayStart, rayEnd, 0.4f, 0f, 0f);
        }
    }

    private static void applyWalkSwing(IKLeg leg, float walkPhase, float swingAmp) {
        if (swingAmp < 0.001f)
            return;

        float s = (float) Math.sin(walkPhase + leg.swingPhaseOffset);

        leg.computedThighAngle += s * swingAmp;

        float liftS = Math.max(0f, s);
        leg.computedCalfAngle -= liftS * swingAmp * CALF_LIFT_FACTOR;
    }

    private static Vec3 rotateByYaw(Vec3 offset, float yawDeg) {
        float rad = (float) Math.toRadians(-yawDeg);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        return new Vec3(
                offset.x * cos - offset.z * sin,
                offset.y,
                offset.x * sin + offset.z * cos);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
