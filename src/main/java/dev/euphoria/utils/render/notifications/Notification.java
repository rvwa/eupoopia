package dev.euphoria.utils.render.notifications;

import dev.euphoria.utils.misc.Timer;
import lombok.Setter;
import net.minecraft.util.MathHelper;

public final class Notification {

    /* fields */
    private final NotificationType notificationType;
    private final String message;

    final Timer timer = new Timer();
    @Setter
    boolean extending;
    public final int delay;
    private String callReason;
    @Setter
    public double x;
    @Setter
    public double y;

    /* constructors */
    public Notification(String message, int delay, NotificationType notificationType) {
        this.message = message;
        this.notificationType = notificationType;
        this.x = 0;
        this.y = 50;
        this.delay = delay;
        this.extending = false;
    }

    public Notification(String callReason, String message, int delay, NotificationType notificationType) {
        this.message = message;
        this.notificationType = notificationType;
        this.x = 0;
        this.y = 50;
        this.delay = delay;
        this.extending = false;
        this.callReason = callReason;
    }

    /* methods */
    //region Lombok
    public NotificationType getType() {
        return this.notificationType;
    }

    public String getMessage() {
        return this.message;
    }

    public Timer getTimer() {
        return timer;
    }

    public int getDelay() {
        return delay;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public boolean isExtending() {
        return extending;
    }

    public double getCount() {
        return MathHelper.clamp_float(System.currentTimeMillis() - getTimer().getTime(), 0, (float) getDelay());
    }

    public String getCallReason() {
        return callReason;
    }

    //endregion

}