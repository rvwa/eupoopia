package dev.euphoria.api.gui.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.*;

import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;

public final class ShaderManager {

    private static final Minecraft mc = Minecraft.getMinecraft();

    private static final ConcurrentHashMap<String, Shader> shaderCache = new ConcurrentHashMap<>();

    static Shader currentShader;

    private static boolean isInitialized = false;

    private static final java.nio.FloatBuffer vertexBuffer = GLAllocation.createDirectFloatBuffer(32);

    private static Shader lineShader;
    private static Shader roundedRectShader;
    private static Shader outlinedRectShader;
    private static Shader customRoundedRectShader;
    private static Shader customOutlinedRectShader;

    static {
        init();
    }

    public static void init() {
        if (isInitialized) return;

        try {
            lineShader = createShader("line", LINE_VERTEX, LINE_FRAGMENT);
            roundedRectShader = createShader("rounded_rect", ROUNDED_RECT_VERTEX, ROUNDED_RECT_FRAGMENT);
            outlinedRectShader = createShader("outlined_rect", OUTLINED_RECT_VERTEX, OUTLINED_RECT_FRAGMENT);
            customRoundedRectShader = createShader("custom_rounded_rect", CUSTOM_ROUNDED_RECT_VERTEX, CUSTOM_ROUNDED_RECT_FRAGMENT);
            customOutlinedRectShader = createShader("custom_outlined_rect", CUSTOM_OUTLINED_RECT_VERTEX, CUSTOM_OUTLINED_RECT_FRAGMENT);

            isInitialized = true;
            //System.out.println("[ShaderManager] Initialized successfully");
        } catch (Exception e) {
            //System.out.println("[ShaderManager] Init failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Shader createShader(String name, String vertex, String fragment) {
        Shader existing = shaderCache.get(name);
        if (existing != null) return existing;

        Shader shader = new Shader(name, vertex, fragment);
        shaderCache.put(name, shader);
        return shader;
    }


    public static void drawLine(float x1, float y1, float x2, float y2, float thickness, Color color) {
        if (!isInitialized) return;

        net.minecraft.client.gui.ScaledResolution sr =
                new net.minecraft.client.gui.ScaledResolution(mc);
        float scale = sr.getScaleFactor();

        lineShader.use();

        lineShader.setUniform("u_start", x1 * scale, mc.displayHeight - y1 * scale);
        lineShader.setUniform("u_end", x2 * scale, mc.displayHeight - y2 * scale);
        lineShader.setUniform("u_thickness", thickness * scale);

        lineShader.setUniform("u_color",
                color.getRed() / 255f,
                color.getGreen() / 255f,
                color.getBlue() / 255f,
                color.getAlpha() / 255f
        );

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();

        float pad = thickness + 1f;
        float minX = Math.min(x1, x2) - pad;
        float minY = Math.min(y1, y2) - pad;
        float maxX = Math.max(x1, x2) + pad;
        float maxY = Math.max(y1, y2) + pad;

        drawQuad(minX, minY, maxX - minX, maxY - minY);

        GlStateManager.enableTexture2D();
        GlStateManager.enableCull();

        lineShader.release();
    }

    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        if (!isInitialized) return;

        ScaledResolution sr = new ScaledResolution(mc);
        float scale = sr.getScaleFactor();

        roundedRectShader.use();

        roundedRectShader.setUniform("u_resolution", mc.displayWidth, mc.displayHeight);
        roundedRectShader.setUniform("u_position",
                x * scale,
                mc.displayHeight - (y + height) * scale
        );
        roundedRectShader.setUniform("u_size", width * scale, height * scale);
        roundedRectShader.setUniform("u_radius", radius * scale);

        roundedRectShader.setUniform("u_color",
                color.getRed() / 255f,
                color.getGreen() / 255f,
                color.getBlue() / 255f,
                color.getAlpha() / 255f
        );

        setupGL();
        drawQuad(x, y, width, height);
        restoreGL();

        roundedRectShader.release();
    }

    public static void drawOutlinedRoundedRect(float x, float y, float width, float height,
                                               float radius, Color fill, Color outline, float outlineWidth) {

        if (!isInitialized) return;

        ScaledResolution sr = new ScaledResolution(mc);
        float scale = sr.getScaleFactor();

        outlinedRectShader.use();

        outlinedRectShader.setUniform("u_resolution", mc.displayWidth, mc.displayHeight);
        outlinedRectShader.setUniform("u_position",
                x * scale,
                mc.displayHeight - (y + height) * scale
        );
        outlinedRectShader.setUniform("u_size", width * scale, height * scale);
        outlinedRectShader.setUniform("u_radius", radius * scale);
        outlinedRectShader.setUniform("u_outlineWidth", outlineWidth * scale);

        outlinedRectShader.setUniform("u_fillColor",
                fill.getRed() / 255f,
                fill.getGreen() / 255f,
                fill.getBlue() / 255f,
                fill.getAlpha() / 255f
        );

        outlinedRectShader.setUniform("u_outlineColor",
                outline.getRed() / 255f,
                outline.getGreen() / 255f,
                outline.getBlue() / 255f,
                outline.getAlpha() / 255f
        );

        setupGL();
        drawQuad(x, y, width, height);
        restoreGL();

        outlinedRectShader.release();
    }

    public static void drawCustomRoundedRect(float x, float y, float width, float height,
                                             float tl, float tr, float bl, float br, Color color) {

        if (!isInitialized) return;

        ScaledResolution sr = new ScaledResolution(mc);
        float scale = sr.getScaleFactor();

        customRoundedRectShader.use();

        customRoundedRectShader.setUniform("u_resolution", mc.displayWidth, mc.displayHeight);
        customRoundedRectShader.setUniform("u_position",
                x * scale,
                mc.displayHeight - (y + height) * scale
        );
        customRoundedRectShader.setUniform("u_size", width * scale, height * scale);

        customRoundedRectShader.setUniform("u_radii",
                tl * scale, tr * scale, bl * scale, br * scale
        );

        customRoundedRectShader.setUniform("u_color",
                color.getRed() / 255f,
                color.getGreen() / 255f,
                color.getBlue() / 255f,
                color.getAlpha() / 255f
        );

        setupGL();
        drawQuad(x, y, width, height);
        restoreGL();

        customRoundedRectShader.release();
    }

    public static void drawCustomOutlinedRoundedRect(float x, float y, float width, float height,
                                                     float tl, float tr, float bl, float br,
                                                     Color fill, Color outline, float outlineWidth) {

        if (!isInitialized) return;

        ScaledResolution sr = new ScaledResolution(mc);
        float scale = sr.getScaleFactor();

        customOutlinedRectShader.use();

        customOutlinedRectShader.setUniform("u_resolution", mc.displayWidth, mc.displayHeight);
        customOutlinedRectShader.setUniform("u_position",
                x * scale,
                mc.displayHeight - (y + height) * scale
        );
        customOutlinedRectShader.setUniform("u_size", width * scale, height * scale);

        customOutlinedRectShader.setUniform("u_radii",
                tl * scale, tr * scale, bl * scale, br * scale
        );

        customOutlinedRectShader.setUniform("u_outlineWidth", outlineWidth * scale);

        customOutlinedRectShader.setUniform("u_fillColor",
                fill.getRed() / 255f,
                fill.getGreen() / 255f,
                fill.getBlue() / 255f,
                fill.getAlpha() / 255f
        );

        customOutlinedRectShader.setUniform("u_outlineColor",
                outline.getRed() / 255f,
                outline.getGreen() / 255f,
                outline.getBlue() / 255f,
                outline.getAlpha() / 255f
        );

        setupGL();
        drawQuad(x, y, width, height);
        restoreGL();

        customOutlinedRectShader.release();
    }

    private static void setupGL() {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableTexture2D();
        GlStateManager.disableCull();
    }

    private static void restoreGL() {
        GlStateManager.enableTexture2D();
        GlStateManager.enableCull();
    }

    private static void drawQuad(float x, float y, float width, float height) {
        Tessellator t = Tessellator.getInstance();
        net.minecraft.client.renderer.WorldRenderer wr = t.getWorldRenderer();

        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);

        wr.pos(x, y + height, 0).endVertex();
        wr.pos(x + width, y + height, 0).endVertex();
        wr.pos(x + width, y, 0).endVertex();
        wr.pos(x, y, 0).endVertex();

        t.draw();
    }

    public static void cleanup() {
        for (Shader s : shaderCache.values()) {
            s.cleanup();
        }
        shaderCache.clear();
        isInitialized = false;
    }

    // Line vertex shader
    private static final String LINE_VERTEX =
            "#version 120\n" +
                    "void main() {\n" +
                    "    gl_Position = ftransform();\n" +
                    "}";

    // Line fragment shader
    private static final String LINE_FRAGMENT =
            "#version 120\n" +
                    "\n" +
                    "uniform vec2 u_start;\n" +
                    "uniform vec2 u_end;\n" +
                    "uniform float u_thickness;\n" +
                    "uniform vec4 u_color;\n" +
                    "uniform vec2 u_resolution;\n" +
                    "\n" +
                    "// distance from point p to segment a-b\n" +
                    "float sdSegment(vec2 p, vec2 a, vec2 b) {\n" +
                    "    vec2 pa = p - a;\n" +
                    "    vec2 ba = b - a;\n" +
                    "    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n" +
                    "    return length(pa - ba * h);\n" +
                    "}\n" +
                    "\n" +
                    "void main() {\n" +
                    "    vec2 uv = gl_FragCoord.xy;\n" +
                    "\n" +
                    "    float dist = sdSegment(uv, u_start, u_end);\n" +
                    "\n" +
                    "    float alpha = 1.0 - smoothstep(u_thickness, u_thickness + 1.5, dist);\n" +
                    "\n" +
                    "    gl_FragColor = vec4(u_color.rgb, u_color.a * alpha);\n" +
                    "}";

    private static final String ROUNDED_RECT_VERTEX =
            "#version 120\n" +
                    "\n" +
                    "void main() {\n" +
                    "    gl_Position = ftransform();\n" +
                    "}";

    private static final String ROUNDED_RECT_FRAGMENT =
            "#version 120\n" +
                    "\n" +
                    "uniform vec2 u_resolution;\n" +
                    "uniform vec2 u_position;\n" +
                    "uniform vec2 u_size;\n" +
                    "uniform float u_radius;\n" +
                    "uniform vec4 u_color;\n" +
                    "\n" +
                    "float roundedBoxSDF(vec2 centerPos, vec2 size, float radius) {\n" +
                    "    return length(max(abs(centerPos) - size + radius, 0.0)) - radius;\n" +
                    "}\n" +
                    "\n" +
                    "void main() {\n" +
                    "    vec2 pos = gl_FragCoord.xy - u_position - u_size * 0.5;\n" +
                    "    float distance = roundedBoxSDF(pos, u_size * 0.5, u_radius);\n" +
                    "    float alpha = 1.0 - smoothstep(-1.0, 1.0, distance);\n" +
                    "    gl_FragColor = vec4(u_color.rgb, u_color.a * alpha);\n" +
                    "}";

    private static final String OUTLINED_RECT_VERTEX =
            "#version 120\n" +
                    "\n" +
                    "void main() {\n" +
                    "    gl_Position = ftransform();\n" +
                    "}";

    // Outlined rectangle fragment shader
    private static final String OUTLINED_RECT_FRAGMENT =
            "#version 120\n" +
                    "\n" +
                    "uniform vec2 u_resolution;\n" +
                    "uniform vec2 u_position;\n" +
                    "uniform vec2 u_size;\n" +
                    "uniform float u_radius;\n" +
                    "uniform float u_outlineWidth;\n" +
                    "uniform vec4 u_fillColor;\n" +
                    "uniform vec4 u_outlineColor;\n" +
                    "\n" +
                    "float roundedBoxSDF(vec2 centerPos, vec2 size, float radius) {\n" +
                    "    return length(max(abs(centerPos) - size + radius, 0.0)) - radius;\n" +
                    "}\n" +
                    "\n" +
                    "void main() {\n" +
                    "    vec2 pos = gl_FragCoord.xy - u_position - u_size * 0.5;\n" +
                    "    float outerDistance = roundedBoxSDF(pos, u_size * 0.5, u_radius);\n" +
                    "    float innerDistance = roundedBoxSDF(pos, u_size * 0.5 - u_outlineWidth,\n" +
                    "        max(u_radius - u_outlineWidth, 0.0));\n" +
                    "\n" +
                    "    float outerAlpha = 1.0 - smoothstep(-1.0, 1.0, outerDistance);\n" +
                    "    float innerAlpha = 1.0 - smoothstep(-1.0, 1.0, innerDistance);\n" +
                    "\n" +
                    "    vec4 fillWithAlpha = vec4(u_fillColor.rgb, u_fillColor.a * innerAlpha);\n" +
                    "    vec4 outlineWithAlpha = vec4(u_outlineColor.rgb, u_outlineColor.a * (outerAlpha - innerAlpha));\n" +
                    "\n" +
                    "    gl_FragColor = fillWithAlpha + outlineWithAlpha * (1.0 - fillWithAlpha.a);\n" +
                    "}";

    private static final String CUSTOM_ROUNDED_RECT_VERTEX =
            "#version 120\n" +
                    "\n" +
                    "void main() {\n" +
                    "    gl_Position = ftransform();\n" +
                    "}";

    private static final String CUSTOM_ROUNDED_RECT_FRAGMENT =
            "#version 120\n" +
                    "\n" +
                    "uniform vec2 u_resolution;\n" +
                    "uniform vec2 u_position;\n" +
                    "uniform vec2 u_size;\n" +
                    "uniform vec4 u_radii;\n" +
                    "uniform vec4 u_color;\n" +
                    "\n" +
                    "float customRoundedBoxSDF(vec2 p, vec2 b, vec4 r) {\n" +
                    "    float radius;\n" +
                    "\n" +
                    "    if (p.x >= 0.0 && p.y <= 0.0) radius = r.y;\n" +
                    "    else if (p.x < 0.0 && p.y <= 0.0) radius = r.x;\n" +
                    "    else if (p.x < 0.0 && p.y > 0.0) radius = r.z;\n" +
                    "    else radius = r.w;\n" +
                    "\n" +
                    "    vec2 q = abs(p) - b + radius;\n" +
                    "    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;\n" +
                    "}\n" +
                    "\n" +
                    "void main() {\n" +
                    "    vec2 pos = gl_FragCoord.xy - u_position - u_size * 0.5;\n" +
                    "    float distance = customRoundedBoxSDF(pos, u_size * 0.5, u_radii);\n" +
                    "    float alpha = 1.0 - smoothstep(-1.0, 1.0, distance);\n" +
                    "    gl_FragColor = vec4(u_color.rgb, u_color.a * alpha);\n" +
                    "}";

    private static final String CUSTOM_OUTLINED_RECT_VERTEX =
            "#version 120\n" +
                    "\n" +
                    "void main() {\n" +
                    "    gl_Position = ftransform();\n" +
                    "}";

    private static final String CUSTOM_OUTLINED_RECT_FRAGMENT =
            "#version 120\n" +
                    "\n" +
                    "uniform vec2 u_resolution;\n" +
                    "uniform vec2 u_position;\n" +
                    "uniform vec2 u_size;\n" +
                    "uniform vec4 u_radii;\n" +
                    "uniform float u_outlineWidth;\n" +
                    "uniform vec4 u_fillColor;\n" +
                    "uniform vec4 u_outlineColor;\n" +
                    "\n" +
                    "float customRoundedBoxSDF(vec2 p, vec2 b, vec4 r) {\n" +
                    "    float radius;\n" +
                    "\n" +
                    "    if (p.x >= 0.0 && p.y <= 0.0) radius = r.y;\n" +
                    "    else if (p.x < 0.0 && p.y <= 0.0) radius = r.x;\n" +
                    "    else if (p.x < 0.0 && p.y > 0.0) radius = r.z;\n" +
                    "    else radius = r.w;\n" +
                    "\n" +
                    "    vec2 q = abs(p) - b + radius;\n" +
                    "    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;\n" +
                    "}\n" +
                    "\n" +
                    "void main() {\n" +
                    "    vec2 pos = gl_FragCoord.xy - u_position - u_size * 0.5;\n" +
                    "\n" +
                    "    float outerDistance = customRoundedBoxSDF(pos, u_size * 0.5, u_radii);\n" +
                    "\n" +
                    "    vec4 innerRadii = max(u_radii - u_outlineWidth, vec4(0.0));\n" +
                    "    float innerDistance = customRoundedBoxSDF(pos, u_size * 0.5 - u_outlineWidth, innerRadii);\n" +
                    "\n" +
                    "    float outerAlpha = 1.0 - smoothstep(-1.0, 1.0, outerDistance);\n" +
                    "    float innerAlpha = 1.0 - smoothstep(-1.0, 1.0, innerDistance);\n" +
                    "\n" +
                    "    vec4 fillWithAlpha = vec4(u_fillColor.rgb, u_fillColor.a * innerAlpha);\n" +
                    "    vec4 outlineWithAlpha = vec4(u_outlineColor.rgb, u_outlineColor.a * (outerAlpha - innerAlpha));\n" +
                    "\n" +
                    "    gl_FragColor = fillWithAlpha + outlineWithAlpha * (1.0 - fillWithAlpha.a);\n" +
                    "}";
}