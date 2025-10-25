package lykavii.xyz;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationManager {

    private static final List<Notification> activeNotifications = new CopyOnWriteArrayList<>();

    private static final int ANIM_IN_MS = 800;
    private static final int ANIM_OUT_MS = 500;
    private static final float Y_INTERPOLATION_SPEED = 0.15f;



    public static void show(String title, String distanceText, long explosionTimeMs, int tntId) {
        for (Notification notify : activeNotifications) {
            if (notify.tntEntityId == tntId) {
                return;
            }
        }
        activeNotifications.add(new Notification(title, distanceText, explosionTimeMs, tntId));
    }

    public static void tick() {
        for (Notification notify : activeNotifications) {
            if (notify.isExpired()) {
                notify.markForRemoval();
            }
        }

        activeNotifications.removeIf(notify ->
                notify.markedForRemoval && notify.getRemovalAge() > ANIM_OUT_MS
        );
    }



    private static void drawFakedRoundedRect(DrawContext context, int x, int y, int width, int height, int color) {

        context.fill(x + 1, y, x + width - 1, y + height, color);

        context.fill(x, y + 1, x + width, y + height - 1, color);
    }


    public static void render(DrawContext context, float tickDelta) {

        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int padding = 5;

        for (int i = 0; i < activeNotifications.size(); i++) {
            Notification notify = activeNotifications.get(i);

            double remainingSeconds = notify.getRemainingSeconds();
            String dynamicMessage = String.format("%s Detonation in %.1fs.", notify.distanceText, remainingSeconds);

            int notifyWidth = Math.max(textRenderer.getWidth(notify.title), textRenderer.getWidth(dynamicMessage)) + (padding * 2);
            int notifyHeight = (textRenderer.fontHeight * 2) + (padding * 3);

            int targetX = screenWidth - notifyWidth - padding;
            int targetY = screenHeight - (notifyHeight + padding) * (i + 1);

            notify.targetY = targetY;

            notify.updateHorizontalAnimation(targetX, ANIM_IN_MS, ANIM_OUT_MS);
            notify.updateVerticalAnimation(Y_INTERPOLATION_SPEED);

            if (notify.currentScale <= 0.0) continue;

            int baseAlpha = 200;

            if (notify.markedForRemoval) {
                double fadeProgress = MathHelper.clamp(notify.getRemovalAge() / (double) ANIM_OUT_MS, 0.0, 1.0);
                baseAlpha = (int) (MathHelper.lerp(1.0 - fadeProgress, 200.0, 0.0));
            }

            baseAlpha = Math.max(0, baseAlpha);
            if (baseAlpha <= 0) continue;

            int bgColor = (baseAlpha << 24) | 0x000000;
            int titleColor = (baseAlpha << 24) | 0xFF5555;
            int msgColor = (baseAlpha << 24) | 0xFFFFFF;

            int x = (int) Math.round(notify.currentX);
            int y = (int) Math.round(notify.currentY);

            context.getMatrices().push();

            double pivotX = x + (notifyWidth / 2.0);
            double pivotY = y + (notifyHeight / 2.0);

            context.getMatrices().translate(pivotX, pivotY, 0.0);
            context.getMatrices().scale((float) notify.currentScale, (float) notify.currentScale, 1.0f);
            context.getMatrices().translate(-pivotX, -pivotY, 0.0);


            drawFakedRoundedRect(context, x, y, notifyWidth, notifyHeight, bgColor);
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);

            context.drawText(
                    textRenderer,
                    notify.title,
                    x + padding,
                    y + padding,
                    titleColor,
                    true
            );

            context.drawText(
                    textRenderer,
                    dynamicMessage,
                    x + padding,
                    y + padding + textRenderer.fontHeight + padding,
                    msgColor,
                    true
            );

            context.getMatrices().pop();
        }
    }
}