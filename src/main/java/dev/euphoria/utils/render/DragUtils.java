package dev.euphoria.utils.render;

import com.google.gson.JsonObject;
import dev.euphoria.api.config.Serializable;
import lombok.var;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.util.*;
import java.util.List;

public class DragUtils implements Serializable {

    public static final Map<String, DraggableComponent> components = new HashMap<>();
    private static String draggingComponent = null;
    private static double dragStartX, dragStartY;
    private static final Minecraft mc = Minecraft.getMinecraft();

    private static boolean prevLeftDown = false;
    private static boolean prevRightDown = false;
    private static boolean suppressDragUntilRelease = false;

    private static String contextTarget = null;
    private static String contextRender = null;
    private static float contextAlpha = 0f;
    private static double contextBoxX, contextBoxY;
    private static final double CONTEXT_WIDTH = 60;
    private static final double CONTEXT_HEIGHT = 16;

    private static final double SNAP_THRESHOLD = 5;
    private static final double SNAP_PREVIEW = 26;

    private static double guideAlphaLineX = 0;
    private static double guideAlphaLineY = 0;
    private static double guideAlphaBR = 0;
    private static double guideAlphaTC = 0;
    private static double guideAlphaBC = 0;

    public static class DraggableComponent {
        private double x, y, width, height;

        public DraggableComponent(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getY() { return y; }
        public void setY(double y) { this.y = y; }
        public double getWidth() { return width; }
        public void setWidth(double width) { this.width = width; }
        public double getHeight() { return height; }
        public void setHeight(double height) { this.height = height; }

        public JsonObject save() {
            JsonObject object = new JsonObject();
            object.addProperty("x", x);
            object.addProperty("y", y);
            return object;
        }

        public void load(JsonObject object) {
            if (object.has("x")) x = object.get("x").getAsDouble();
            if (object.has("y")) y = object.get("y").getAsDouble();
        }
    }

    public static void update() {
        if (mc.currentScreen instanceof GuiChat) {
            handleDragging();
        } else {
            draggingComponent = null;
            contextTarget = null;
            contextRender = null;
            contextAlpha = 0f;
            prevLeftDown = Mouse.isButtonDown(0);
            prevRightDown = Mouse.isButtonDown(1);
        }
    }

    private static void handleDragging() {
        ScaledResolution sr = new ScaledResolution(mc);
        int mouseX = Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
        int mouseY = sr.getScaledHeight() - Mouse.getY() * sr.getScaledHeight() / mc.displayHeight - 1;
        boolean isLeftMouseDown = Mouse.isButtonDown(0);
        boolean isRightMouseDown = Mouse.isButtonDown(1);
        boolean leftClicked = isLeftMouseDown && !prevLeftDown;
        boolean rightClicked = isRightMouseDown && !prevRightDown;

        for (Map.Entry<String, DraggableComponent> entry : components.entrySet()) {
            DraggableComponent component = entry.getValue();
            if (component.getWidth() <= 1 && component.getHeight() <= 1)
                continue;

            double x = component.getX();
            double y = component.getY();
            double width = component.getWidth();
            double height = component.getHeight();

            if (x > sr.getScaledWidth()) {
                component.setX(sr.getScaledWidth() - width);
            }
            if (y > sr.getScaledHeight()) {
                component.setY(sr.getScaledHeight() - height);
            }
        }

        if (rightClicked) {
            String hit = findComponentAt(mouseX, mouseY);
            if (hit != null) {
                contextTarget = hit;
                contextBoxX = clamp(mouseX + 6, 4, sr.getScaledWidth() - CONTEXT_WIDTH - 4);
                contextBoxY = clamp(mouseY + 6, 4, sr.getScaledHeight() - CONTEXT_HEIGHT - 4);
            } else {
                contextTarget = null;
            }
        }

        if (leftClicked && contextTarget != null) {
            if (isInsideContextBox(mouseX, mouseY)) {
                centerComponent(contextTarget, components.get(contextTarget), sr);
                suppressDragUntilRelease = true;
            }
            contextTarget = null;
        }

        if (draggingComponent != null) {
            if (isLeftMouseDown) {
                DraggableComponent component = components.get(draggingComponent);
                double rawX = mouseX - dragStartX;
                double rawY = mouseY - dragStartY;
                applyClamping(draggingComponent, component, rawX, rawY, sr);
            } else {
                draggingComponent = null;
            }
        } else if (isLeftMouseDown && !suppressDragUntilRelease) {
            List<Map.Entry<String, DraggableComponent>> reversed = new ArrayList<>(components.entrySet());
            Collections.reverse(reversed);
            for (Map.Entry<String, DraggableComponent> entry : reversed) {
                DraggableComponent component = entry.getValue();
                if (component.getWidth() <= 1 && component.getHeight() <= 1)
                    continue;

                double x = getVisualX(entry.getKey(), component);
                double y = component.getY();
                double width = component.getWidth();
                double height = component.getHeight();

                if (mouseX >= x - 2 && mouseX <= x + width + 2 && mouseY >= y - 2 && mouseY <= y + height + 2) {
                    draggingComponent = entry.getKey();
                    dragStartX = mouseX - component.getX();
                    dragStartY = mouseY - component.getY();
                    break;
                }
            }
        }

        if (!isLeftMouseDown) {
            suppressDragUntilRelease = false;
        }

        if (draggingComponent == null) {
            decayGuides();
            drawGuides(sr);
        }

        if (contextTarget != null) {
            contextRender = contextTarget;
        }

        float targetAlpha = contextTarget != null ? 1f : 0f;
        contextAlpha += (targetAlpha - contextAlpha) * 0.25f;

        if (contextAlpha > 0.01f && contextRender != null) {
            drawContextBox(sr, contextAlpha);
        }

        prevLeftDown = isLeftMouseDown;
        prevRightDown = isRightMouseDown;
    }

    private static String findComponentAt(double mouseX, double mouseY) {
        List<Map.Entry<String, DraggableComponent>> reversed = new ArrayList<>(components.entrySet());
        Collections.reverse(reversed);
        for (Map.Entry<String, DraggableComponent> entry : reversed) {
            DraggableComponent component = entry.getValue();
            if (component.getWidth() <= 1 && component.getHeight() <= 1)
                continue;

            double x = getVisualX(entry.getKey(), component);
            double y = component.getY();
            double width = component.getWidth();
            double height = component.getHeight();

            if (mouseX >= x - 2 && mouseX <= x + width + 2 && mouseY >= y - 2 && mouseY <= y + height + 2) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static boolean isInsideContextBox(double mouseX, double mouseY) {
        return mouseX >= contextBoxX && mouseX <= contextBoxX + CONTEXT_WIDTH
                && mouseY >= contextBoxY && mouseY <= contextBoxY + CONTEXT_HEIGHT;
    }

    private static double toVisualX(String key, double storedX, double width) {
        return "Arraylist".equals(key) ? storedX - width : storedX;
    }

    private static double fromVisualX(String key, double visualX, double width) {
        return "Arraylist".equals(key) ? visualX + width : visualX;
    }

    private static double getVisualX(String key, DraggableComponent component) {
        return toVisualX(key, component.getX(), component.getWidth());
    }

    private static void centerComponent(String key, DraggableComponent component, ScaledResolution sr) {
        double width = component.getWidth();
        double height = component.getHeight();
        double centerVisualX = (sr.getScaledWidth() - width) / 2.0;
        double centerVisualY = (sr.getScaledHeight() - height) / 2.0;
        component.setX(fromVisualX(key, centerVisualX, width));
        component.setY(centerVisualY);
    }

    private static void applyClamping(String key, DraggableComponent component, double rawX, double rawY, ScaledResolution sr) {
        double width = component.getWidth();
        double height = component.getHeight();

        double visualX = toVisualX(key, rawX, width);
        double visualY = rawY;

        double centerX = (sr.getScaledWidth() - width) / 2.0;
        double centerY = (sr.getScaledHeight() - height) / 2.0;
        double rightEdgeX = sr.getScaledWidth() - width;
        double topEdgeY = 0;
        double bottomEdgeY = sr.getScaledHeight() - height;

        double dLineX = Math.abs(visualX - centerX);
        double dLineY = Math.abs(visualY - centerY);
        double dBR = Math.max(Math.abs(visualX - rightEdgeX), Math.abs(visualY - bottomEdgeY));
        double dTC = Math.max(Math.abs(visualX - centerX), Math.abs(visualY - topEdgeY));
        double dBC = Math.max(Math.abs(visualX - centerX), Math.abs(visualY - bottomEdgeY));

        guideAlphaLineX += (proximity(dLineX) - guideAlphaLineX) * 0.3;
        guideAlphaLineY += (proximity(dLineY) - guideAlphaLineY) * 0.3;
        guideAlphaBR += (proximity(dBR) - guideAlphaBR) * 0.3;
        guideAlphaTC += (proximity(dTC) - guideAlphaTC) * 0.3;
        guideAlphaBC += (proximity(dBC) - guideAlphaBC) * 0.3;

        double finalVisualX = visualX;
        double finalVisualY = visualY;

        double bestCorner = Math.min(dBR, Math.min(dTC, dBC));
        if (bestCorner <= SNAP_THRESHOLD) {
            if (bestCorner == dBR) {
                finalVisualX = rightEdgeX;
                finalVisualY = bottomEdgeY;
            } else if (bestCorner == dTC) {
                finalVisualX = centerX;
                finalVisualY = topEdgeY;
            } else {
                finalVisualX = centerX;
                finalVisualY = bottomEdgeY;
            }
        } else {
            if (dLineX <= SNAP_THRESHOLD) finalVisualX = centerX;
            if (dLineY <= SNAP_THRESHOLD) finalVisualY = centerY;
        }

        component.setX(fromVisualX(key, finalVisualX, width));
        component.setY(finalVisualY);

        drawGuides(sr);
    }

    private static double proximity(double distance) {
        if (distance >= SNAP_PREVIEW) return 0;
        return 1.0 - (distance / SNAP_PREVIEW);
    }

    private static void decayGuides() {
        guideAlphaLineX *= 0.8;
        guideAlphaLineY *= 0.8;
        guideAlphaBR *= 0.8;
        guideAlphaTC *= 0.8;
        guideAlphaBC *= 0.8;
    }

    private static void drawGuides(ScaledResolution sr) {
        int w = sr.getScaledWidth();
        int h = sr.getScaledHeight();

        if (guideAlphaLineX > 0.01) {
            int cx = w / 2;
            int alpha = (int) (guideAlphaLineX * 70);
            Gui.drawRect(cx, 0, cx + 1, h, new Color(200, 200, 210, alpha).getRGB());
        }

        if (guideAlphaLineY > 0.01) {
            int cy = h / 2;
            int alpha = (int) (guideAlphaLineY * 70);
            Gui.drawRect(0, cy, w, cy + 1, new Color(200, 200, 210, alpha).getRGB());
        }

        drawCornerMarker(guideAlphaBR, w, h, w, h);
        drawCornerMarker(guideAlphaTC, w / 2, 0, w, h);
        drawCornerMarker(guideAlphaBC, w / 2, h, w, h);
    }

    private static void drawCornerMarker(double strength, int px, int py, int w, int h) {
        if (strength <= 0.01) return;

        int alpha = (int) (strength * 90);
        int color = new Color(200, 200, 210, alpha).getRGB();
        int size = 5;

        int left = Math.max(0, px - size);
        int right = Math.min(w, px + size);
        int top = Math.max(0, py - 1);
        int bottom = Math.min(h, py + 1);
        Gui.drawRect(left, top, right, bottom, color);

        int top2 = Math.max(0, py - size);
        int bottom2 = Math.min(h, py + size);
        int left2 = Math.max(0, px - 1);
        int right2 = Math.min(w, px + 1);
        Gui.drawRect(left2, top2, right2, bottom2, color);
    }

    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    private static void drawContextBox(ScaledResolution sr, float alpha) {
        int left = (int) contextBoxX;
        int top = (int) contextBoxY;
        int right = (int) (contextBoxX + CONTEXT_WIDTH);
        int bottom = (int) (contextBoxY + CONTEXT_HEIGHT);

        int borderA = (int) (alpha * 255);
        int fillA = (int) (alpha * 235);

        Gui.drawRect(left, top, right, bottom, new Color(68, 68, 68, borderA).getRGB());
        Gui.drawRect(left + 1, top + 1, right - 1, bottom - 1, new Color(28, 28, 28, fillA).getRGB());

        var font = FontUtils.getScaledFont("sf", 18, (float) sr.getScaleFactor() / 2);
        if (font == null) return;

        String label = "Center";
        float textWidth = font.getStringWidth(label);
        float textHeight = font.getHeight();
        float textX = (float) (contextBoxX + (CONTEXT_WIDTH - textWidth) / 2);
        float textY = (float) (contextBoxY + (CONTEXT_HEIGHT - textHeight) / 2);

        int textColor = new Color(196, 199, 199, (int) (alpha * 255)).getRGB();
        font.drawString(label, textX, textY, textColor);
    }

    @Override
    public JsonObject save() {
        JsonObject object = new JsonObject();
        for (Map.Entry<String, DraggableComponent> entry : components.entrySet()) {
            object.add(entry.getKey(), entry.getValue().save());
        }
        return object;
    }

    @Override
    public void load(JsonObject object) {
        for (Map.Entry<String, DraggableComponent> entry : components.entrySet()) {
            if (object.has(entry.getKey())) {
                entry.getValue().load(object.getAsJsonObject(entry.getKey()));
            }
        }
    }
}