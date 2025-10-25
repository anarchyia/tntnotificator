package lykavii.xyz;

import net.minecraft.util.math.MathHelper;

public class Config {

    private static double detectionDistance = 5.0;
    public static double detectionDistanceSquared = detectionDistance * detectionDistance;

    public static double getDetectionDistance() {
        return detectionDistance;
    }

    public static void setDetectionDistance(double distance) {
        detectionDistance = MathHelper.clamp(distance, 0.0, 20.0);
        detectionDistanceSquared = detectionDistance * detectionDistance;
    }
}