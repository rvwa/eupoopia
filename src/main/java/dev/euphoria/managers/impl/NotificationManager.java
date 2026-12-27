package dev.euphoria.managers.impl;

import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import dev.euphoria.api.font.CustomFontRenderer;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.notifications.Notification;
import dev.euphoria.utils.render.notifications.NotificationType;
import net.minecraft.util.MathHelper;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import static dev.euphoria.utils.misc.IMinecraft.mc;

public final class NotificationManager {

    private final int DEFAULT_DELAY = 2_000;

    private final List<Notification> NOTIFICATIONS = new CopyOnWriteArrayList<>();

    public void update() {
        int fps = Math.max(mc.getDebugFPS(), 1);

        for (Notification notification : NOTIFICATIONS) {
            int i = NOTIFICATIONS.indexOf(notification) * 37;

            double speed = 5000.0 / fps;

            if (notification.getY() < 50 + i)
                notification.setY(MathHelper.clamp_double(
                        notification.getY() + 0.5 * speed,
                        0,
                        50 + i
                ));

            if (notification.getY() > 50 + i)
                notification.setY(MathHelper.clamp_double(
                        notification.getY() - 0.25 * speed,
                        50 + i,
                        99999
                ));

            CustomFontRenderer fontRendererObj = FontUtils.getFont("sf", 18);

            double secondsValue = notification.getDelay() / 1000.0;
            String s = " (" + String.format("%.1f", secondsValue) + "s) ";

            double maxWidth = Math.max(
                    fontRendererObj.getStringWidth(notification.getMessage() + s),
                    fontRendererObj.getStringWidth(notification.getCallReason())
            ) + 36;

            if (notification.isExtending() && notification.getX() < maxWidth) {
                notification.setX(MathHelper.clamp_double(
                        notification.getX() + 0.25 * speed,
                        0,
                        maxWidth
                ));
                notification.getTimer().reset();
            } else {
                notification.setExtending(false);
            }

            if (!notification.isExtending()
                    && notification.getTimer().hasTimeElapsed(notification.getDelay() + 150)
                    && notification.getX() > 0) {

                notification.setX(notification.getX() - 0.5 * speed);
            }

            if (notification.getX() <= 0) remove(notification);
        }
    }

    public void pop(@NonNull String message, int delay, @Nullable NotificationType type) {
        Notification notification = new Notification(message, delay, type != null ? type : NotificationType.SUCCESS);

        for (Notification prevNotification : NOTIFICATIONS) {
            if (notification.getMessage().equalsIgnoreCase(prevNotification.getMessage())) {
                prevNotification.getTimer().reset();
                return;
            }
        }

        notification.setExtending(true);
        notification.getTimer().reset();

        add(notification);
    }

    public void pop(@NonNull String callReason, @NonNull String message, int delay, @Nullable NotificationType type) {
        Notification notification = new Notification(callReason, message, delay, type != null ? type : NotificationType.SUCCESS);

        for (Notification prevNotification : NOTIFICATIONS) {
            if (notification.getMessage().equalsIgnoreCase(prevNotification.getMessage())) {
                prevNotification.getTimer().reset();
                return;
            }
        }

        notification.setExtending(true);
        notification.getTimer().reset();

        add(notification);
    }

    public void pop(@NonNull String message, @Nullable NotificationType type) {
        pop(message, DEFAULT_DELAY, type);
    }

    public void pop(@NonNull String callReason, @NonNull String message, @Nullable NotificationType type) {
        pop(callReason, message, DEFAULT_DELAY, type);
    }

    public void add(@NonNull Notification notification) {
        notification.setExtending(true);
        notification.getTimer().reset();

        NOTIFICATIONS.add(notification);
    }

    public void remove(@Nullable Notification notification) {
        NOTIFICATIONS.remove(notification);
    }

    public List<Notification> getNotifications() {
        return NOTIFICATIONS;
    }

}