package com.maxenonyme.fabrik.client.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class IKDebugRenderer {

    public static boolean enabled = true;

    private static final List<DebugLine> LINES = new ArrayList<>();

    public static void addLine(Vec3 start, Vec3 end, float r, float g, float b) {
        if (!enabled) return;
        LINES.add(new DebugLine(start, end, r, g, b));
    }

    public static void addCross(Vec3 center, float size, float r, float g, float b) {
        if (!enabled) return;
        addLine(center.add(-size, 0,     0    ), center.add(size,  0,     0    ), r, g, b);
        addLine(center.add(0,    -size,  0    ), center.add(0,     size,  0    ), r, g, b);
        addLine(center.add(0,     0,    -size ), center.add(0,     0,     size ), r, g, b);
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (!enabled) return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        if (LINES.isEmpty()) return;

        PoseStack poseStack = event.getPoseStack();
        Vec3 camPos = event.getCamera().getPosition();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        MultiBufferSource.BufferSource bufferSource =
            Minecraft.getInstance().renderBuffers().bufferSource();

        VertexConsumer buffer = bufferSource.getBuffer(RenderType.lines());
        Matrix4f matrix = poseStack.last().pose();
        PoseStack.Pose pose = poseStack.last();

        for (DebugLine line : LINES) {
            double dx = line.end.x - line.start.x;
            double dy = line.end.y - line.start.y;
            double dz = line.end.z - line.start.z;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 1e-6) continue;

            float nx = (float)(dx / len);
            float ny = (float)(dy / len);
            float nz = (float)(dz / len);

            buffer.addVertex(matrix, (float) line.start.x, (float) line.start.y, (float) line.start.z)
                  .setColor(line.r, line.g, line.b, 1.0f)
                  .setNormal(pose, nx, ny, nz);

            buffer.addVertex(matrix, (float) line.end.x, (float) line.end.y, (float) line.end.z)
                  .setColor(line.r, line.g, line.b, 1.0f)
                  .setNormal(pose, nx, ny, nz);
        }

        bufferSource.endBatch(RenderType.lines());
        poseStack.popPose();
        LINES.clear();
    }

    private record DebugLine(Vec3 start, Vec3 end, float r, float g, float b) {}
}
