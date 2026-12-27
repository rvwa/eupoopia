package dev.euphoria.api.gui.shader;

import java.awt.Color;

public final class ShaderRenderer {

    public ShaderRenderer() {}

    public static void drawLine(float x1, float y1, float x2, float y2, float thickness, Color color) {
        ShaderManager.drawLine(x1, y1, x2, y2, thickness, color);
    }

    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        ShaderManager.drawRoundedRect(x, y, width, height, radius, color);
    }

    public static void drawOutlinedRoundedRect(
            float x, float y, float width, float height,
            float radius, Color fillColor, Color outlineColor, float outlineWidth
    ) {
        ShaderManager.drawOutlinedRoundedRect(
                x, y, width, height,
                radius, fillColor, outlineColor, outlineWidth
        );
    }

    public static void drawCustomRoundedRect(
            float x, float y, float width, float height,
            float topLeftRadius, float topRightRadius,
            float bottomLeftRadius, float bottomRightRadius,
            Color color
    ) {
        ShaderManager.drawCustomRoundedRect(
                x, y, width, height,
                bottomLeftRadius, bottomRightRadius, topLeftRadius, topRightRadius,
                color
        );
    }

    public static void drawCustomOutlinedRoundedRect(
            float x, float y, float width, float height,
            float topLeftRadius, float topRightRadius,
            float bottomLeftRadius, float bottomRightRadius,
            Color fillColor, Color outlineColor, float outlineWidth
    ) {
        ShaderManager.drawCustomOutlinedRoundedRect(
                x, y, width, height,
                bottomLeftRadius, bottomRightRadius, topLeftRadius, topRightRadius,
                fillColor, outlineColor, outlineWidth
        );
    }

    public static void drawRoundedRect(float x, float y, float width, float height, float radius) {
        drawRoundedRect(x, y, width, height, radius, new Color(129, 81, 255, 200));
    }

    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color, int alpha) {
        Color c = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        drawRoundedRect(x, y, width, height, radius, c);
    }

    public static void drawOutlinedRoundedRect(float x, float y, float width, float height, float radius, float outlineWidth) {
        Color fillColor = new Color(129, 81, 255, 100);
        Color outlineColor = new Color(129, 81, 255, 255);

        drawOutlinedRoundedRect(x, y, width, height, radius, fillColor, outlineColor, outlineWidth);
    }

    public static void drawCircle(float x, float y, float radius, Color color) {
        ShaderManager.drawRoundedRect(
                x - radius,
                y - radius,
                radius * 2f,
                radius * 2f,
                radius,
                color
        );
    }

    public static void drawOutlinedCircle(
            float x, float y, float radius,
            Color fill, Color outline, float outlineWidth
    ) {
        ShaderManager.drawOutlinedRoundedRect(
                x - radius,
                y - radius,
                radius * 2f,
                radius * 2f,
                radius,
                fill,
                outline,
                outlineWidth
        );
    }

    public static void drawButton(float x, float y, float width, float height, boolean hovered, float radius) {
        Color base = new Color(129, 81, 255);

        Color fill = hovered
                ? new Color(base.getRed(), base.getGreen(), base.getBlue(), 180)
                : new Color(base.getRed(), base.getGreen(), base.getBlue(), 120);

        Color outline = hovered
                ? new Color(base.getRed(), base.getGreen(), base.getBlue(), 255)
                : new Color(base.getRed(), base.getGreen(), base.getBlue(), 200);

        drawOutlinedRoundedRect(x, y, width, height, radius, fill, outline, 1f);
    }

    public static void drawPanel(float x, float y, float width, float height, float radius) {
        drawOutlinedRoundedRect(
                x, y, width, height, radius,
                new Color(20, 20, 20, 180),
                new Color(60, 60, 60, 255),
                1f
        );
    }

    public static void drawToggle(float x, float y, float width, float height, boolean enabled) {
        float radius = height / 2f;

        Color bg = enabled
                ? new Color(129, 81, 255, 200)
                : new Color(60, 60, 60, 200);

        Color outline = enabled
                ? new Color(129, 81, 255, 255)
                : new Color(100, 100, 100, 255);

        drawOutlinedRoundedRect(x, y, width, height, radius, bg, outline, 1f);

        float circleRadius = height * 0.35f;

        float circleX = enabled
                ? x + width - circleRadius - 3f
                : x + circleRadius + 3f;

        float circleY = y + height / 2f - circleRadius;

        drawRoundedRect(circleX, circleY, circleRadius * 2f, circleRadius * 2f, circleRadius, Color.WHITE);
    }

    public static void drawSlider(float x, float y, float width, float height, float progress) {
        float radius = height / 2f;

        drawOutlinedRoundedRect(
                x, y, width, height, radius,
                new Color(60, 60, 60, 200),
                new Color(100, 100, 100, 255),
                1f
        );

        progress = clamp(progress);

        if (progress > 0f) {
            float pw = width * progress;
            drawRoundedRect(x, y, pw, height, radius, new Color(129, 81, 255, 200));
        }

        float handleSize = height * 1.2f;
        float handleX = x + (width - handleSize) * progress;
        float handleY = y - (handleSize - height) / 2f;

        drawOutlinedRoundedRect(
                handleX, handleY, handleSize, handleSize,
                handleSize / 2f,
                Color.WHITE,
                new Color(129, 81, 255),
                2f
        );
    }

    public static void drawDropdown(float x, float y, float width, float height) {
        drawOutlinedRoundedRect(
                x, y, width, height, 5f,
                new Color(25, 25, 25, 240),
                new Color(129, 81, 255, 255),
                1f
        );
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}