package com.maxenonyme.fabrik.entity.ik;

public class IKMath {

    public static float[] solve(float L1, float L2, float verticalDist, float horizontalDist) {
        float D = (float) Math.sqrt(verticalDist * verticalDist + horizontalDist * horizontalDist);

        float minReach = Math.abs(L1 - L2) + 0.001f;
        float maxReach = L1 + L2 - 0.001f;
        D = Math.max(minReach, Math.min(D, maxReach));

        float cosKnee = (L1 * L1 + L2 * L2 - D * D) / (2f * L1 * L2);
        cosKnee = Math.max(-1f, Math.min(1f, cosKnee));
        float kneeAngle = (float) Math.acos(cosKnee);

        float cosHip = (L1 * L1 + D * D - L2 * L2) / (2f * L1 * D);
        cosHip = Math.max(-1f, Math.min(1f, cosHip));
        float hipAngle = (float) Math.acos(cosHip);

        float thighRotX = (float) Math.atan2(horizontalDist, verticalDist) + hipAngle;
        float calfRotX  = -(float)(Math.PI - kneeAngle);

        return new float[]{ thighRotX, calfRotX };
    }
}
