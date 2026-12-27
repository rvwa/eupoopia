package net.minecraft.client.gui;

import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import dev.euphoria.Euphoria;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.impl.render.ClientInfoModule;
import dev.euphoria.utils.render.FontUtils;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiNewChat extends Gui {
    private static final Logger logger = LogManager.getLogger();
    private final Minecraft mc;
    @Getter
    private final List<String> sentMessages = Lists.newArrayList();
    private final List<ChatLine> chatLines = Lists.newArrayList();
    private final List<ChatLine> drawnChatLines = Lists.newArrayList();
    private int scrollPos;
    private boolean isScrolled;

    private float smoothScrollOffset = 0.0f;
    private final Map<ChatLine, AnimationState> animationStates = new HashMap<>();
    private long lastScrollTime = 0L;

    private static final int BASE_TRANSLATE_Y = 20;
    private static final int SUGGESTION_GAP = 6; // small breathing room above the dropdown
    private static final int CLIENT_INFO_GAP = 4; // small breathing room above the Client Info HUD

    private static class AnimationState {
        float yOffset;
        float targetY;
        float opacity;
        long startTime;
        long startTime2;
        boolean isNewMessage;
        float lastY;  // New field to track previous position

        AnimationState(boolean isNew) {
            this.yOffset = isNew ? 20f : 0f;
            this.opacity = isNew ? 0f : 1f;
            this.startTime = System.currentTimeMillis();
            this.startTime2 = System.currentTimeMillis();
            this.isNewMessage = isNew;
            this.targetY = 0f;
            this.lastY = 0f;
        }

        void updateTarget(float newTarget) {
            this.lastY = this.targetY;  // Store the last position
            if (!isNewMessage) {
                this.yOffset = this.lastY - newTarget;
                this.startTime = System.currentTimeMillis();
            }
            this.targetY = newTarget;
        }

        float getCurrentY(long currentTime) {
            float progress = Math.min(1.0f, (currentTime - startTime2) / 300.0f);
            float easedProgress = 1 - (float)Math.pow(1 - progress, 3);
            return targetY + (yOffset * (1 - easedProgress));
        }
    }

    public GuiNewChat(Minecraft mcIn) {
        this.mc = mcIn;
    }

    public void drawChat(int updateCounter) {
        if (this.mc.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN) {
            int i = this.getLineCount();
            boolean flag = false;
            int j = 0;
            int k = this.drawnChatLines.size();
            float f = this.mc.gameSettings.chatOpacity * 0.9F + 0.1F;

            // Improved smooth scrolling
            if (mc.gameSettings.chatSmooth) {
                long currentTime = System.currentTimeMillis();
                float deltaTime = Math.min(0.07f, (currentTime - lastScrollTime) / 1000.0f);
                lastScrollTime = currentTime;

                float scrollDiff = this.scrollPos - this.smoothScrollOffset;
                float scrollSpeed = Math.abs(scrollDiff) * 10.0f;  // Increase speed based on distance
                float movement = scrollDiff * Math.min(1.0f, deltaTime * scrollSpeed);

                this.smoothScrollOffset += movement;
            } else {
                this.smoothScrollOffset = this.scrollPos;
            }

            if (k > 0) {
                if (this.getChatOpen()) {
                    flag = true;
                }

                float f1 = this.getChatScale();
                int l = MathHelper.ceiling_float_int((float)this.getChatWidth() / f1);
                GlStateManager.pushMatrix();

                // Push chat history up so it clears (a) the live suggestion dropdown
                // above the chat input, and (b) the Client Info HUD once it's tall
                // enough (2+ toggles) to actually reach up into chat's space.
                // NOTE: if this pushes the wrong direction visually, flip this to
                // "BASE_TRANSLATE_Y + renderOffset" instead.
                float renderOffset = getSuggestionRenderOffset() + getClientInfoRenderOffset();
                GlStateManager.translate(2.0F, BASE_TRANSLATE_Y - renderOffset, 0.0F);
                GlStateManager.scale(f1, f1, 1.0F);

                float currentScroll = mc.gameSettings.chatSmooth ? smoothScrollOffset : scrollPos;
                long currentTime = System.currentTimeMillis();

                for (int i1 = 0; i1 + currentScroll < this.drawnChatLines.size() && i1 < i; ++i1) {
                    ChatLine chatline = this.drawnChatLines.get((int)(i1 + currentScroll));

                    if (chatline != null) {
                        int j1 = updateCounter - chatline.getUpdatedCounter();

                        if (j1 < 200 || flag) {
                            double d0 = (double)j1 / 200.0D;
                            d0 = 1.0D - d0;
                            d0 = d0 * 10.0D;
                            d0 = MathHelper.clamp_double(d0, 0.0D, 1.0D);
                            d0 = d0 * d0;
                            int l1 = (int)(255.0D * d0);

                            if (flag) {
                                l1 = 255;
                            }

                            l1 = (int)((float)l1 * f);
                            ++j;

                            if (l1 > 3) {
                                int i2 = 0;
                                float baseY = -i1 * 9;

                                // Get or create animation state with improved handling
                                AnimationState anim = animationStates.computeIfAbsent(chatline, k1 -> new AnimationState(true));

                                // Update target Y position if it changed
                                if (Math.abs(anim.targetY - baseY) > 0.01f) {
                                    anim.updateTarget(baseY);
                                }

                                // Calculate current position with improved interpolation
                                float currentY = anim.getCurrentY(currentTime);
                                float currentOpacity = anim.isNewMessage ?
                                        l1 * Math.min(1.0f, (currentTime - anim.startTime) / 200.0f) :
                                        l1;

                                if (mc.gameSettings.chatBackground) {
                                    drawRect(i2, (int)currentY - 9, i2 + l + 4, (int)currentY, (int)(currentOpacity / 2) << 24);
                                }

                                String s = chatline.getChatComponent().getFormattedText();
                                GlStateManager.enableBlend();
                                FontUtils.getFont("sf", 18).drawStringWithShadow(s, (float)i2, currentY - 8, 16777215 + ((int)currentOpacity << 24));
                                GlStateManager.disableAlpha();
                                GlStateManager.disableBlend();
                            }
                        }
                    }
                }

                GlStateManager.popMatrix();
            }
        }
    }

    /**
     * Extra upward offset to clear the live command-suggestion dropdown above
     * the chat input, sized to whatever it's actually showing right now.
     */
    private float getSuggestionRenderOffset() {
        if (this.mc.currentScreen instanceof GuiChat) {
            GuiChat chatScreen = (GuiChat) this.mc.currentScreen;

            if (chatScreen.hasActiveSuggestions()) {
                return chatScreen.getSuggestionDropdownHeight() - SUGGESTION_GAP;
            }
        }

        return 0f;
    }

    /**
     * Extra upward offset to clear the Client Info HUD, but only once it's
     * actually tall enough (2 or more of its 3 toggles on) to reach into
     * chat's space — with 0-1 lines showing, no offset is applied.
     */
    private float getClientInfoRenderOffset() {
        for (Module module : Euphoria.INSTANCE.getModuleManager().getModules()) {
            if (module instanceof ClientInfoModule) {
                ClientInfoModule clientInfo = (ClientInfoModule) module;

                if (clientInfo.needsChatRenderOffset()) {
                    return clientInfo.getRenderedHeight();
                }

                break;
            }
        }

        return 0f;
    }


    public void clearChatMessages() {
        this.drawnChatLines.clear();
        this.chatLines.clear();
        this.sentMessages.clear();
        this.animationStates.clear();
    }

    public void printChatMessage(IChatComponent chatComponent) {
        this.printChatMessageWithOptionalDeletion(chatComponent, 0);
    }

    public void printChatMessageWithOptionalDeletion(IChatComponent chatComponent, int chatLineId) {
        this.setChatLine(chatComponent, chatLineId, this.mc.ingameGUI.getUpdateCounter(), false);
        logger.info("[CHAT] " + chatComponent.getUnformattedText());
    }

    private void setChatLine(IChatComponent chatComponent, int chatLineId, int updateCounter, boolean displayOnly) {
        if (chatLineId != 0) {
            this.deleteChatLine(chatLineId);
        }

        int i = MathHelper.floor_float((float)this.getChatWidth() / this.getChatScale());
        List<IChatComponent> list = GuiUtilRenderComponents.splitText(chatComponent, i, this.mc.fontRendererObj, false, false);
        boolean flag = this.getChatOpen();

        // Update existing message animations
        float offset = 9.0f * list.size(); // Height of new messages
        for (ChatLine existingLine : this.drawnChatLines) {
            AnimationState state = animationStates.get(existingLine);
            if (state != null) {
                state.updateTarget(state.targetY - offset);
            }
        }

        // Add new messages
        for (IChatComponent ichatcomponent : list) {
            if (flag && this.scrollPos > 0) {
                this.isScrolled = true;
                this.scroll(1);
            }

            ChatLine newLine = new ChatLine(updateCounter, ichatcomponent, chatLineId);
            this.drawnChatLines.add(0, newLine);
            animationStates.put(newLine, new AnimationState(true));
        }

        // Cleanup
        while (this.drawnChatLines.size() > 100) {
            ChatLine removed = this.drawnChatLines.remove(this.drawnChatLines.size() - 1);
            animationStates.remove(removed);
        }

        if (!displayOnly) {
            this.chatLines.add(0, new ChatLine(updateCounter, chatComponent, chatLineId));
            while (this.chatLines.size() > 100) {
                this.chatLines.remove(this.chatLines.size() - 1);
            }
        }
    }

    public void refreshChat() {
        this.drawnChatLines.clear();
        this.resetScroll();

        for (int i = this.chatLines.size() - 1; i >= 0; --i) {
            ChatLine chatline = this.chatLines.get(i);
            this.setChatLine(chatline.getChatComponent(), chatline.getChatLineID(), chatline.getUpdatedCounter(), true);
        }
    }

    public void addToSentMessages(String message) {
        if (this.sentMessages.isEmpty() || !this.sentMessages.get(this.sentMessages.size() - 1).equals(message)) {
            this.sentMessages.add(message);
        }
    }

    public void resetScroll() {
        this.scrollPos = 0;
        this.smoothScrollOffset = 0;
        this.isScrolled = false;
    }

    public void scroll(int amount) {
        int prevScroll = this.scrollPos;
        this.scrollPos += amount;

        int totalLines = this.drawnChatLines.size();
        int maxScroll = Math.max(0, totalLines - this.getLineCount());
        this.scrollPos = MathHelper.clamp_int(this.scrollPos, 0, maxScroll);

        if (prevScroll != this.scrollPos && mc.gameSettings.chatSmooth) {
            long currentTime = System.currentTimeMillis();
            for (Map.Entry<ChatLine, AnimationState> entry : animationStates.entrySet()) {
                AnimationState state = entry.getValue();
                state.startTime2 = currentTime;
            }
        }

        if (prevScroll != this.scrollPos) {
            this.isScrolled = true;
        }
    }

    public IChatComponent getChatComponent(int mouseX, int mouseY) {
        if (!this.getChatOpen()) {
            return null;
        } else {
            ScaledResolution scaledresolution = new ScaledResolution(this.mc);
            int i = scaledresolution.getScaleFactor();
            float f = this.getChatScale();
            int j = mouseX / i - 3;
            int k = mouseY / i - 27;
            j = MathHelper.floor_float((float) j / f);
            k = MathHelper.floor_float((float) k / f);

            if (j >= 0 && k >= 0) {
                int l = Math.min(this.getLineCount(), this.drawnChatLines.size());

                if (j <= MathHelper.floor_float((float) this.getChatWidth() / this.getChatScale()) && k < this.mc.fontRendererObj.FONT_HEIGHT * l + l) {
                    int i1 = k / this.mc.fontRendererObj.FONT_HEIGHT + this.scrollPos;

                    if (i1 >= 0 && i1 < this.drawnChatLines.size()) {
                        ChatLine chatline = this.drawnChatLines.get(i1);
                        int j1 = 0;

                        for (IChatComponent ichatcomponent : chatline.getChatComponent()) {
                            if (ichatcomponent instanceof ChatComponentText) {
                                j1 += this.mc.fontRendererObj.getStringWidth(GuiUtilRenderComponents.func_178909_a(((ChatComponentText) ichatcomponent).getChatComponentText_TextValue(), false));

                                if (j1 > j) {
                                    return ichatcomponent;
                                }
                            }
                        }
                    }

                    return null;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
    }

    public boolean getChatOpen() {
        return this.mc.currentScreen instanceof GuiChat;
    }

    public void deleteChatLine(int id) {
        Iterator<ChatLine> iterator = this.drawnChatLines.iterator();

        while (iterator.hasNext()) {
            ChatLine chatline = iterator.next();

            if (chatline.getChatLineID() == id) {
                iterator.remove();
            }
        }

        iterator = this.chatLines.iterator();

        while (iterator.hasNext()) {
            ChatLine chatline1 = iterator.next();

            if (chatline1.getChatLineID() == id) {
                iterator.remove();
                break;
            }
        }
    }

    public int getChatWidth() {
        return calculateChatboxWidth(this.mc.gameSettings.chatWidth);
    }

    public int getChatHeight() {
        return calculateChatboxHeight(this.getChatOpen() ? this.mc.gameSettings.chatHeightFocused : this.mc.gameSettings.chatHeightUnfocused);
    }

    public float getChatScale() {
        return this.mc.gameSettings.chatScale;
    }

    public static int calculateChatboxWidth(float scale) {
        int i = 320;
        int j = 40;
        return MathHelper.floor_float(scale * (float) (i - j) + (float) j);
    }

    public static int calculateChatboxHeight(float scale) {
        int i = 180;
        int j = 20;
        return MathHelper.floor_float(scale * (float) (i - j) + (float) j);
    }

    public int getLineCount() {
        return this.getChatHeight() / 9;
    }
}
