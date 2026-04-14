package com.maxenonyme.fabrik.entity.ik;

import net.minecraft.world.phys.Vec3;

public class IKLeg {
    public final String thighBoneName;
    public final String calfBoneName;
    public final float thighLength;
    public final float calfLength;
    public final Vec3 attachmentOffset;
    public final float swingPhaseOffset;

    public float computedThighAngle = 0f;
    public float computedCalfAngle  = 0f;
    public boolean hasGroundContact  = false;

    public IKLeg(String thighBoneName, String calfBoneName,
                 float thighLength, float calfLength,
                 Vec3 attachmentOffset, float swingPhaseOffset) {
        this.thighBoneName    = thighBoneName;
        this.calfBoneName     = calfBoneName;
        this.thighLength      = thighLength;
        this.calfLength       = calfLength;
        this.attachmentOffset = attachmentOffset;
        this.swingPhaseOffset = swingPhaseOffset;
    }
}
