package dev.euphoria.utils.render.notifications;

import dev.euphoria.Euphoria;
import dev.euphoria.managers.impl.NotificationManager;
import dev.euphoria.utils.misc.IMinecraft;
import dev.euphoria.utils.render.FontUtils;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.StringUtils;

import java.awt.*;

public final class NotificationRenderer implements IMinecraft {

    private static final int RED = new Color(255, 80, 80).getRGB();
    private static final int GREEN = new Color(135, 227, 49).getRGB();
    private static final int ORANGE = new Color(255, 215, 100).getRGB();
    private static final int WHITE = new Color(255, 255, 255).getRGB();

    private static final NotificationManager notificationManager = Euphoria.INSTANCE.getNotificationManager();

    public static void draw() {
        ScaledResolution resolution = new ScaledResolution(mc);

        if (!notificationManager.getNotifications().isEmpty()) {
            notificationManager.update();
        }

        for (Notification notification : notificationManager.getNotifications()) {
            renderNotification(notification, resolution);
        }
    }

    private static void renderNotification(Notification notification, ScaledResolution resolution) {
        double x = notification.getX();
        double y = resolution.getScaledHeight() - notification.getY() + 20;
        boolean hasIconOffset = notification.getNotificationType() == NotificationType.WARNING
                || notification.getNotificationType() == NotificationType.SUCCESS
                || notification.getNotificationType() == NotificationType.INFO;

        String callReason = notification.getCallReason() == null
                ? StringUtils.capitalize(notification.getType().toString())
                : notification.getCallReason();
        String message = notification.getMessage();
        String formatted = String.format("(%.1fs) ", (notification.getDelay() - notification.getCount()) / 1000.0);

        Gui.drawRect(
                (int) (resolution.getScaledWidth() - x - (hasIconOffset ? 2 : 0)),
                (int) y,
                resolution.getScaledWidth(),
                (int) (y + 24),
                new Color(0, 0, 0, 110).getRGB());

        FontUtils.getFont("sf", 18).drawStringWithShadow(callReason, (float) (resolution.getScaledWidth() - x + 25), (float) y + 2, Color.WHITE.getRGB());
        FontUtils.getFont("sf", 18).drawStringWithShadow(message + " " + formatted, (float) (resolution.getScaledWidth() - x + 25), (float) y + 12.5F, Color.GRAY.getRGB());

        drawIcon(notification, resolution, x, y);

        double percentage = notification.getCount();
        Gui.drawRect(
                (int) (resolution.getScaledWidth() - x - (hasIconOffset ? 2 : 0)),
                (int) (y + 23),
                (int) (resolution.getScaledWidth() - x + percentage),
                (int) (y + 24),
                getColorForType(notification.getType()));
    }

    private static void drawIcon(Notification notification, ScaledResolution resolution, double x, double y) {
        switch (notification.getType()) {
            case ERROR:
                FontUtils.getFont("icons", 50).drawString("I", (float) (resolution.getScaledWidth() - x + 1.5), (float) y + 2, RED);
                break;
            case WARNING:
                FontUtils.getFont("icons", 50).drawString("J", (float) (resolution.getScaledWidth() - x - 0.5F), (float) y + 2, ORANGE);
                break;
            case SUCCESS:
                FontUtils.getFont("icons", 50).drawString("H", (float) (resolution.getScaledWidth() - x - 1), (float) y + 2, GREEN);
                break;
            case INFO:
                FontUtils.getFont("icons", 50).drawString("K", (float) (resolution.getScaledWidth() - x), (float) y + 2, WHITE);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + notification.getType());
        }
    }

    private static int getColorForType(NotificationType type) {
        switch (type) {
            case SUCCESS:
                return GREEN;
            case ERROR:
                return RED;
            case WARNING:
                return ORANGE;
            case INFO:
                return WHITE;
            default:
                return 0;
        }
    }
}