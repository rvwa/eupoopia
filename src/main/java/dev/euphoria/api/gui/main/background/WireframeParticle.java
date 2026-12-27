package dev.euphoria.api.gui.main.background;

import net.minecraft.client.gui.ScaledResolution;

import java.util.Random;

public class WireframeParticle {

    private static final Random random = new Random();

    public float x, y;
    public float vx, vy;
    public float size;

    public WireframeParticle(ScaledResolution sr) {
        reset(sr);
    }

    public void reset(ScaledResolution sr) {

        x = random.nextFloat() * sr.getScaledWidth();
        y = random.nextFloat() * sr.getScaledHeight();

        vx = (random.nextFloat() - 0.5f) * 0.25f;
        vy = (random.nextFloat() - 0.5f) * 0.25f;

        size = 0.6f + random.nextFloat() * 0.7f;
    }

    public void update(ScaledResolution sr, float delta) {

        float scale = delta / 16f;
        x += vx * scale;
        y += vy * scale;

        if (x < 0 || x > sr.getScaledWidth()) vx *= -1;
        if (y < 0 || y > sr.getScaledHeight()) vy *= -1;

        x = Math.max(0, Math.min(sr.getScaledWidth(), x));
        y = Math.max(0, Math.min(sr.getScaledHeight(), y));
    }
}