package net.minecraft.client.gui;

import dev.euphoria.api.gui.GuiTheme;
import dev.euphoria.utils.render.FontUtils;
import dev.euphoria.utils.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.awt.*;

import static dev.euphoria.utils.render.RenderUtils.delta;

public class GuiButton extends Gui
{
    protected static final ResourceLocation buttonTextures = new ResourceLocation("textures/gui/widgets.png");
    protected int width;
    protected int height;
    public int xPosition;
    public int yPosition;
    public String displayString;
    public int id;
    public boolean enabled;
    public boolean visible;
    public float hoverAnim;
    protected boolean hovered;

    private static final Color MUTED = new Color(196, 199, 199);
    private static final Color OUTLINE = new Color(0x444444);
    private static final Color FILL = new Color(0x1C1C1C);

    public GuiButton(int buttonId, int x, int y, String buttonText)
    {
        this(buttonId, x, y, 200, 20, buttonText);
    }

    public GuiButton(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText)
    {
        this.width = 200;
        this.height = 20;
        this.enabled = true;
        this.visible = true;
        this.id = buttonId;
        this.xPosition = x;
        this.yPosition = y;
        this.width = widthIn;
        this.height = heightIn;
        this.displayString = buttonText;
    }

    protected int getHoverState(boolean mouseOver)
    {
        int i = 1;

        if (!this.enabled)
        {
            i = 0;
        }
        else if (mouseOver)
        {
            i = 2;
        }

        return i;
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY)
    {
        if (this.visible) {

            this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            float target = hovered ? 1.00f : 0.00f;
            float speed = 12f/1000;
            hoverAnim += (target - hoverAnim) * (1f - (float)Math.exp(-speed * delta));

            float outline = 0.5f;

            Gui.drawRect2(this.xPosition, this.yPosition, this.width, this.height, OUTLINE.getRGB());

            if (this.hoverAnim > 0.01f) {

                float ease = 1f - (1f - this.hoverAnim) * (1f - this.hoverAnim);
                float half = (this.width / 2f) * ease;
                float mid = this.xPosition + this.width / 2f;

                Gui.drawRect(mid - half, this.yPosition, mid + half, this.yPosition + outline, GuiTheme.getAccent().getRGB());
            }

            Gui.drawRect2(this.xPosition + outline, this.yPosition + outline, this.width - (outline * 2), this.height - (outline * 2), FILL.getRGB());
            this.mouseDragged(mc, mouseX, mouseY);

            FontRenderer fontrenderer = mc.fontRendererObj;
            int j = RenderUtils.interpolateColor(MUTED, GuiTheme.getAccent(), hoverAnim);
            FontUtils.getFont("sf", 18).drawCenteredString(this.displayString, this.xPosition + (float) this.width / 2, this.yPosition + (float) (this.height - 8) / 2, j);
        }
    }

    protected void mouseDragged(Minecraft mc, int mouseX, int mouseY)
    {
    }

    public void mouseReleased(int mouseX, int mouseY)
    {
    }

    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY)
    {
        return this.enabled && this.visible && mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
    }

    public boolean isMouseOver()
    {
        return this.hovered;
    }

    public void drawButtonForegroundLayer(int mouseX, int mouseY)
    {
    }

    public void playPressSound(SoundHandler soundHandlerIn)
    {
        soundHandlerIn.playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
    }

    public int getButtonWidth()
    {
        return this.width;
    }

    public void setWidth(int width)
    {
        this.width = width;
    }
}
