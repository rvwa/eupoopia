package dev.euphoria.api.gui.main.background;

import net.minecraft.client.gui.ScaledResolution;

import java.util.Random;

public class SnowParticle {

    private static final Random random = new Random();

    public float x, y;
    public float size;
    public float speedY;
    public float speedX;
    public float alpha;

    public SnowParticle(ScaledResolution sr) {
        reset(sr, false);
    }

    public void reset(ScaledResolution sr, boolean fallingIn) {

        x = random.nextFloat() * sr.getScaledWidth();

        if (fallingIn) {
            // respawn above
            y = -10;
        } else {
            // initial fill
            y = random.nextFloat() * sr.getScaledHeight();
        }

        size = 1f + random.nextFloat() * 2f;

        speedY = 0.5f + random.nextFloat() * 1.2f;
        speedX = (random.nextFloat() - 0.5f) * 0.35f;

        alpha = 0.3f + random.nextFloat() * 0.5f;
    }

    public void update(ScaledResolution sr, float mouseX, float mouseY, float delta) {

        float dx = x - mouseX;
        float dy = y - mouseY;

        float dist = (float)Math.sqrt(dx * dx + dy * dy);

        float vx = speedX;
        float vy = speedY;

        if (dist < 120) {

            float force = (120 - dist) / 120f;

            vx += (dx / dist) * force * 2.5f;
            vy += (dy / dist) * force * 2.5f;
        }

        float scale = delta / 16f;
        x += vx * scale;
        y += vy * scale;


        if (y > sr.getScaledHeight() + 10)
            reset(sr, true);

        if (x < 0)
            x = sr.getScaledWidth();

        if (x > sr.getScaledWidth())
            x = 0;
    }
}