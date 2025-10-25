package lykavii.xyz;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public class Notification {
    public final String title;
    public final String distanceText;
    public final long explosionTimeMs;
    public final int tntEntityId;

    public double currentX;
    public double currentY;
    public double targetY;
    private double targetX;
    public double currentScale;

    public boolean markedForRemoval = false;
    private long removalTime = 0;
    private final long startTime;

    public Notification(String title, String distanceText, long explosionTimeMs, int tntEntityId) {
        this.title = title;
        this.distanceText = distanceText;
        this.explosionTimeMs = explosionTimeMs;
        this.tntEntityId = tntEntityId;
        this.startTime = System.currentTimeMillis();

        int screenWidth = MinecraftClient.getInstance().getWindow().getScaledWidth();
        this.currentX = screenWidth + 50.0;
        this.targetX = -1;
        this.currentY = -1;
        this.targetY = -1;
        this.currentScale = 0.0;
    }

    public long getAge() {
        return System.currentTimeMillis() - startTime;
    }

    public long getRemovalAge() {
        if (!markedForRemoval) return 0;
        return System.currentTimeMillis() - removalTime;
    }

    public boolean isExpired() {
        return !markedForRemoval && (System.currentTimeMillis() >= explosionTimeMs);
    }

    public double getRemainingSeconds() {
        double remainingMs = this.explosionTimeMs - System.currentTimeMillis();
        return Math.max(0.0, remainingMs / 1000.0);
    }

    public void markForRemoval() {
        if (markedForRemoval) return;
        this.markedForRemoval = true;
        this.removalTime = System.currentTimeMillis();
    }

    public static double easeOutBack(double x) {
        final double c1 = 1.70158;
        final double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(x - 1.0, 3.0) + c1 * Math.pow(x - 1.0, 2.0);
    }

    public static double easeOutCubic(double x) {
        return 1.0 - Math.pow(1.0 - x, 3.0);
    }

    public void updateHorizontalAnimation(double finalTargetX, double animInMs, double animOutMs) {
        int screenWidth = MinecraftClient.getInstance().getWindow().getScaledWidth();

        if (this.targetX == -1) {
            this.targetX = finalTargetX;
        }

        if (!markedForRemoval) {
            double progress = MathHelper.clamp(getAge() / animInMs, 0.0, 1.0);

            if (progress >= 1.0) {
                this.currentX = this.targetX;
                this.currentScale = 1.0;
            } else {
                double easeProgressX = easeOutBack(progress);
                double easeProgressScale = easeOutCubic(progress);
                this.currentX = MathHelper.lerp(easeProgressX, screenWidth + 50.0, this.targetX);
                this.currentScale = MathHelper.lerp(easeProgressScale, 0.0, 1.0);
            }
        } else {
            double removalProgress = MathHelper.clamp(getRemovalAge() / animOutMs, 0.0, 1.0);
            double easeProgressX = easeOutCubic(removalProgress);

            this.currentX = MathHelper.lerp(easeProgressX, this.targetX, screenWidth + 50.0);
            this.currentScale = 1.0;
        }
    }

    public void updateVerticalAnimation(float interpolationSpeed) {
        if (this.currentY == -1) {
            this.currentY = this.targetY;
        }

        this.currentY = MathHelper.lerp(interpolationSpeed, this.currentY, this.targetY);
    }
}