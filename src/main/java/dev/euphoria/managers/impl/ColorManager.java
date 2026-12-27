package dev.euphoria.managers.impl;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.modules.impl.render.ClickGuiModule;
import dev.euphoria.utils.misc.tuples.Pair;
import dev.euphoria.utils.render.RenderUtils;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

public class ColorManager {

    @Getter
    private final static Color euphoriaBg = new Color(68, 68, 68);
    @Getter
    private final static Color euphoriaAccent = new Color(189, 164, 189);

    @Getter
    private static Color color = new Color(255, 255, 255);
    @Getter
    public static Pair<Color, Color> colors = Pair.of(new Color(255, 255, 255), new Color(255, 255, 255));

    @Setter
    private static int speed = ClickGuiModule.colorSpeed.getValue().intValue();

    @EventHook
    public void onRender(Render2DEvent event) {
        Color first;
        Color second;

        if (ClickGuiModule.customColors.getValue()) {
            first = new Color(ClickGuiModule.primaryColor.getValue());
            second = new Color(ClickGuiModule.secondaryColor.getValue());
            colors = Pair.of(first, second);
            color = RenderUtils.interpolateColorsBackAndForth(15, 75, colors.getFirst(), colors.getSecond(), false);
        } else {
            switch (ClickGuiModule.color.getValue()) {
                case RAINBOW: {
                    float hue = (System.currentTimeMillis() % 3000) / 3000f;
                    color = Color.getHSBColor(hue, 0.55f, 0.9f);
                    colors = Pair.of(color, color);
                    break;
                }

                case ASTOLFO: {
                    colors = Pair.of(RenderUtils.astolfoColors(15, 75), RenderUtils.astolfoColors(15, 75));
                    color = RenderUtils.astolfoColors(15, 75);
                    break;
                }

                case WHITE: {
                    first = new Color(255, 255, 255);
                    second = new Color(155, 155, 155);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case EUPHORIA: {
                    first = new Color(189, 164, 189);
                    second = new Color(249, 224, 249);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case POISON: {
                    first = new Color(57, 255, 57);
                    second = new Color(14, 168, 14);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case RED: {
                    first = new Color(255, 57, 57);
                    second = new Color(168, 14, 14);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case RUBY: {
                    first = new Color(255, 0, 0);
                    second = new Color(100, 0, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case DARK_PURPLE: {
                    first = new Color(100, 0, 180);
                    second = new Color(50, 0, 130);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case PURPLE: {
                    first = new Color(199, 139, 255);
                    second = new Color(132, 26, 236);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case LAVENDER: {
                    first = new Color(194, 156, 255);
                    second = new Color(131, 101, 182);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case PINK: {
                    first = new Color(255, 90, 255);
                    second = new Color(255, 205, 255);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case HOT_PINK: {
                    first = new Color(255, 0, 255);
                    second = new Color(154, 51, 154);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case SUNSET: {
                    first = new Color(161, 82, 230);
                    second = new Color(255, 104, 69);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 20, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case TENACITY: {
                    first = new Color(236, 133, 209);
                    second = new Color(28, 167, 222);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case OCEAN: {
                    first = new Color(30, 144, 255);
                    second = new Color(0, 51, 102);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case CYAN: {
                    first = new Color(0, 255, 255);
                    second = new Color(0, 139, 139);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case TEAL: {
                    first = new Color(0, 128, 128);
                    second = new Color(0, 77, 77);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case MINT: {
                    first = new Color(152, 255, 152);
                    second = new Color(62, 180, 137);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case GOLD: {
                    first = new Color(255, 215, 0);
                    second = new Color(184, 134, 11);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case ORANGE: {
                    first = new Color(255, 165, 0);
                    second = new Color(204, 85, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case AMBER: {
                    first = new Color(255, 191, 0);
                    second = new Color(180, 120, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case CORAL: {
                    first = new Color(255, 127, 80);
                    second = new Color(205, 92, 92);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case CRIMSON: {
                    first = new Color(220, 20, 60);
                    second = new Color(139, 0, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case MAROON: {
                    first = new Color(128, 0, 0);
                    second = new Color(69, 0, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case ROSE: {
                    first = new Color(255, 0, 127);
                    second = new Color(199, 21, 133);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case MAGENTA: {
                    first = new Color(255, 0, 255);
                    second = new Color(139, 0, 139);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case VIOLET: {
                    first = new Color(138, 43, 226);
                    second = new Color(75, 0, 130);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case INDIGO: {
                    first = new Color(75, 0, 130);
                    second = new Color(40, 0, 80);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case ICE: {
                    first = new Color(224, 255, 255);
                    second = new Color(135, 206, 250);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case SKY: {
                    first = new Color(135, 206, 235);
                    second = new Color(70, 130, 180);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case NAVY: {
                    first = new Color(0, 0, 128);
                    second = new Color(0, 0, 60);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case EMERALD: {
                    first = new Color(0, 201, 87);
                    second = new Color(0, 128, 55);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case FOREST: {
                    first = new Color(34, 139, 34);
                    second = new Color(0, 100, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case LIME: {
                    first = new Color(191, 255, 0);
                    second = new Color(124, 180, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case OLIVE: {
                    first = new Color(128, 128, 0);
                    second = new Color(85, 85, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case SLATE: {
                    first = new Color(112, 128, 144);
                    second = new Color(47, 79, 79);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case SILVER: {
                    first = new Color(192, 192, 192);
                    second = new Color(128, 128, 128);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case STEEL: {
                    first = new Color(70, 130, 180);
                    second = new Color(40, 80, 120);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case BRONZE: {
                    first = new Color(205, 127, 50);
                    second = new Color(140, 90, 40);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case COPPER: {
                    first = new Color(184, 115, 51);
                    second = new Color(120, 75, 35);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case SAND: {
                    first = new Color(244, 164, 96);
                    second = new Color(210, 140, 80);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case PEACH: {
                    first = new Color(255, 218, 185);
                    second = new Color(255, 160, 122);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case SALMON: {
                    first = new Color(250, 128, 114);
                    second = new Color(233, 94, 75);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case PLUM: {
                    first = new Color(221, 160, 221);
                    second = new Color(142, 69, 133);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case ORCHID: {
                    first = new Color(218, 112, 214);
                    second = new Color(153, 50, 204);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case FUCHSIA: {
                    first = new Color(255, 0, 255);
                    second = new Color(180, 0, 180);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case CHERRY: {
                    first = new Color(222, 49, 99);
                    second = new Color(150, 20, 60);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case WINE: {
                    first = new Color(114, 47, 55);
                    second = new Color(80, 20, 30);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case MIDNIGHT: {
                    first = new Color(25, 25, 112);
                    second = new Color(10, 10, 60);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case TOXIC: {
                    first = new Color(173, 255, 47);
                    second = new Color(102, 153, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case BLOOD: {
                    first = new Color(138, 3, 3);
                    second = new Color(60, 0, 0);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }

                case GALAXY: {
                    first = new Color(75, 0, 130);
                    second = new Color(255, 0, 255);
                    colors = Pair.of(first, second);
                    color = RenderUtils.interpolateColorsBackAndForth(speed, 75, colors.getFirst(), colors.getSecond(), false);
                    break;
                }
            }
        }
    }
}