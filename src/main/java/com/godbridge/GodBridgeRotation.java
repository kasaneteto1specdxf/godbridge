package com.godbridge;

/** Pure angle math. Yaw 0 = south (+Z), 90 = west (-X). */
final class GodBridgeRotation {
    /** S + D moves at yaw + 135, S + A at yaw - 135. */
    static float stanceYaw(float bridgeHeading, boolean useD) {
        return wrap(bridgeHeading + (useD ? -135F : 135F));
    }

    static float wrap(float a) {
        a %= 360F;
        if (a >= 180F) a -= 360F;
        if (a < -180F) a += 360F;
        return a;
    }

    /** Unit movement vector {x, z}; same formula as Entity.moveFlying. strafe: +1 = A, -1 = D. */
    static double[] movement(float yaw, int forward, int strafe) {
        double r = Math.toRadians(yaw), len = Math.sqrt(forward * forward + strafe * strafe);
        return new double[] {
            (strafe * Math.cos(r) - forward * Math.sin(r)) / len,
            (forward * Math.cos(r) + strafe * Math.sin(r)) / len };
    }

    /** Pitch that aims just below the top edge of the face. */
    static float aimPitch(double eyeAboveTop, double overhang, float min, float max) {
        double p = Math.toDegrees(Math.atan2(eyeAboveTop + 0.08, overhang * Math.sqrt(2)));
        return (float) Math.max(min, Math.min(max, p));
    }
}
