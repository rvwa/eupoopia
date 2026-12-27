package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;

import dev.euphoria.api.gui.EuphoriaTextField;
import dev.euphoria.api.gui.chat.ChatSuggestionHandler;
import dev.euphoria.utils.render.FontUtils;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import net.minecraft.client.renderer.GlStateManager;

public class GuiChat extends GuiScreen
{
    private static final Logger logger = LogManager.getLogger();
    private String historyBuffer = "";
    private int sentHistoryCursor = -1;
    private boolean playerNamesFound;
    private boolean waitingOnAutocomplete;
    private int autocompleteIndex;
    private List<String> foundPlayerNames = Lists.<String>newArrayList();
    protected EuphoriaTextField inputField;
    private String defaultInputFieldText = "";

    private long openTime;
    private static final long SLIDE_ANIMATION_DURATION = 150L; // ms, keep it snappy
    private static final int BAR_HEIGHT = 13;
    private static final int SLIDE_DISTANCE = BAR_HEIGHT + 6; // a little extra travel feels nicer than exactly the bar height

    private final ChatSuggestionHandler chatSuggestionHandler = new ChatSuggestionHandler(this::requestLiveServerCompletion);
    private boolean liveSuggestionRequestPending;
    private static final int SUGGESTION_ROW_HEIGHT = 12;

    public GuiChat()
    {
    }

    public GuiChat(String defaultText)
    {
        this.defaultInputFieldText = defaultText;
    }

    public void initGui()
    {
        Keyboard.enableRepeatEvents(true);
        this.openTime = System.currentTimeMillis();
        this.chatSuggestionHandler.reset();
        this.sentHistoryCursor = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
        this.inputField = new EuphoriaTextField(0, FontUtils.getFont("sf", 18), 4, this.height - 12, this.width - 4, 12);
        this.inputField.setMaxStringLength(100);
        this.inputField.setEnableBackgroundDrawing(false);
        this.inputField.setFocused(true);
        this.inputField.setText(this.defaultInputFieldText);
        this.inputField.setCanLoseFocus(false);
    }

    public void onGuiClosed()
    {
        Keyboard.enableRepeatEvents(false);
        this.mc.ingameGUI.getChatGUI().resetScroll();
    }

    public void updateScreen()
    {
        this.inputField.updateCursorCounter();
        this.chatSuggestionHandler.tick();
    }

    protected void keyTyped(char typedChar, int keyCode) throws IOException
    {
        this.waitingOnAutocomplete = false;

        // Suggestion dropdown takes priority over the old player-name autocomplete
        // and chat-history navigation whenever it has something to show.
        if (this.chatSuggestionHandler.hasSuggestions())
        {
            if (keyCode == 200) // Up
            {
                this.chatSuggestionHandler.navigate(1);
                return;
            }
            else if (keyCode == 208) // Down
            {
                this.chatSuggestionHandler.navigate(-1);
                return;
            }
            else if (keyCode == 15) // Tab
            {
                this.applySuggestion();
                return;
            }
        }

        if (keyCode == 15)
        {
            this.autocompletePlayerNames();
        }
        else
        {
            this.playerNamesFound = false;
        }

        if (keyCode == 1)
        {
            this.mc.displayGuiScreen((GuiScreen)null);
        }
        else if (keyCode != 28 && keyCode != 156)
        {
            if (keyCode == 200)
            {
                this.getSentHistory(-1);
            }
            else if (keyCode == 208)
            {
                this.getSentHistory(1);
            }
            else if (keyCode == 201)
            {
                this.mc.ingameGUI.getChatGUI().scroll(this.mc.ingameGUI.getChatGUI().getLineCount() - 1);
            }
            else if (keyCode == 209)
            {
                this.mc.ingameGUI.getChatGUI().scroll(-this.mc.ingameGUI.getChatGUI().getLineCount() + 1);
            }
            else
            {
                this.inputField.textboxKeyTyped(typedChar, keyCode);
            }
        }
        else
        {
            String s = this.inputField.getText().trim();

            if (s.length() > 0)
            {
                if (!this.chatSuggestionHandler.handleSend(s))
                {
                    this.sendChatMessage(s);
                }
                else
                {
                    this.mc.ingameGUI.getChatGUI().addToSentMessages(s);
                }
            }

            this.mc.displayGuiScreen((GuiScreen)null);
        }

        this.chatSuggestionHandler.onInputChanged(this.inputField.getText(), this.inputField.getCursorPosition());
    }

    /**
     * Applies the currently-selected suggestion, replacing only the relevant
     * token (command name, or last argument) rather than the whole input.
     */
    private void applySuggestion()
    {
        ChatSuggestionHandler.Suggestion suggestion = this.chatSuggestionHandler.getSelected();

        if (suggestion == null)
        {
            return;
        }

        String currentText = this.inputField.getText();
        int cursorPos = this.inputField.getCursorPosition();
        int replaceStart = MathHelper.clamp_int(suggestion.getReplaceStart(), 0, currentText.length());
        cursorPos = MathHelper.clamp_int(cursorPos, replaceStart, currentText.length());

        String before = currentText.substring(0, replaceStart);
        String after = currentText.substring(cursorPos);

        String newText = before + suggestion.getInsertText() + " " + after;
        this.inputField.setText(newText);
        this.inputField.setCursorPosition(before.length() + suggestion.getInsertText().length() + 1);

        this.chatSuggestionHandler.onInputChanged(this.inputField.getText(), this.inputField.getCursorPosition());
    }

    /**
     * Fires a live (debounced) tab-complete request to the server for command
     * suggestions while the player types — same packet the old Tab-triggered
     * autocomplete uses, just routed back to the suggestion dropdown instead.
     */
    private void requestLiveServerCompletion(String textBeforeCursor)
    {
        if (textBeforeCursor.length() < 1)
        {
            return;
        }

        BlockPos blockpos = null;

        if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK)
        {
            blockpos = this.mc.objectMouseOver.getBlockPos();
        }

        this.mc.thePlayer.sendQueue.addToSendQueue(new C14PacketTabComplete(textBeforeCursor, blockpos));
        this.liveSuggestionRequestPending = true;
    }

    public void handleMouseInput() throws IOException
    {
        super.handleMouseInput();
        int i = Mouse.getEventDWheel();

        if (i != 0)
        {
            if (i > 1)
            {
                i = 1;
            }

            if (i < -1)
            {
                i = -1;
            }

            if (!isShiftKeyDown())
            {
                i *= 7;
            }

            this.mc.ingameGUI.getChatGUI().scroll(i);
        }
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException
    {
        if (mouseButton == 0)
        {
            IChatComponent ichatcomponent = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());

            if (this.handleComponentClick(ichatcomponent))
            {
                return;
            }
        }

        this.inputField.mouseClicked(mouseX, mouseY, mouseButton);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    protected void setText(String newChatText, boolean shouldOverwrite)
    {
        if (shouldOverwrite)
        {
            this.inputField.setText(newChatText);
        }
        else
        {
            this.inputField.writeText(newChatText);
        }
    }

    public void autocompletePlayerNames()
    {
        if (this.playerNamesFound)
        {
            this.inputField.deleteFromCursor(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());

            if (this.autocompleteIndex >= this.foundPlayerNames.size())
            {
                this.autocompleteIndex = 0;
            }
        }
        else
        {
            int i = this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false);
            this.foundPlayerNames.clear();
            this.autocompleteIndex = 0;
            String s = this.inputField.getText().substring(i).toLowerCase();
            String s1 = this.inputField.getText().substring(0, this.inputField.getCursorPosition());
            this.sendAutocompleteRequest(s1, s);

            if (this.foundPlayerNames.isEmpty())
            {
                return;
            }

            this.playerNamesFound = true;
            this.inputField.deleteFromCursor(i - this.inputField.getCursorPosition());
        }

        if (this.foundPlayerNames.size() > 1)
        {
            StringBuilder stringbuilder = new StringBuilder();

            for (String s2 : this.foundPlayerNames)
            {
                if (stringbuilder.length() > 0)
                {
                    stringbuilder.append(", ");
                }

                stringbuilder.append(s2);
            }

            this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new ChatComponentText(stringbuilder.toString()), 1);
        }

        this.inputField.writeText((String)this.foundPlayerNames.get(this.autocompleteIndex++));
    }

    private void sendAutocompleteRequest(String p_146405_1_, String p_146405_2_)
    {
        if (p_146405_1_.length() >= 1)
        {
            BlockPos blockpos = null;

            if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK)
            {
                blockpos = this.mc.objectMouseOver.getBlockPos();
            }

            this.mc.thePlayer.sendQueue.addToSendQueue(new C14PacketTabComplete(p_146405_1_, blockpos));
            this.waitingOnAutocomplete = true;
        }
    }

    public void getSentHistory(int msgPos)
    {
        int i = this.sentHistoryCursor + msgPos;
        int j = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
        i = MathHelper.clamp_int(i, 0, j);

        if (i != this.sentHistoryCursor)
        {
            if (i == j)
            {
                this.sentHistoryCursor = j;
                this.inputField.setText(this.historyBuffer);
            }
            else
            {
                if (this.sentHistoryCursor == j)
                {
                    this.historyBuffer = this.inputField.getText();
                }

                this.inputField.setText((String)this.mc.ingameGUI.getChatGUI().getSentMessages().get(i));
                this.sentHistoryCursor = i;
            }
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks)
    {
        float progress = MathHelper.clamp_float((float)(System.currentTimeMillis() - this.openTime) / (float)SLIDE_ANIMATION_DURATION, 0.0F, 1.0F);
        float eased = easeOutCubic(progress);

        int slideOffset = (int)((1.0F - eased) * SLIDE_DISTANCE);
        int alpha = (int)(0x76 * eased) << 24;

        drawRect(1, this.height - 14 + slideOffset, this.width - 1, this.height - 1 + slideOffset, alpha);

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.6F);

        this.inputField.drawTextBox();

        if (this.chatSuggestionHandler.hasSuggestions())
        {
            this.renderGhostText();
            this.renderSuggestionDropdown();
        }

        IChatComponent ichatcomponent = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());

        if (ichatcomponent != null && ichatcomponent.getChatStyle().getChatHoverEvent() != null)
        {
            this.handleComponentHover(ichatcomponent, mouseX, mouseY);
        }

        GlStateManager.popMatrix();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    public void onAutocompleteResponse(String[] p_146406_1_)
    {
        if (this.liveSuggestionRequestPending)
        {
            this.liveSuggestionRequestPending = false;
            this.chatSuggestionHandler.onServerCompletionsReceived(this.inputField.getText(), p_146406_1_);
            return;
        }

        if (this.waitingOnAutocomplete)
        {
            this.playerNamesFound = false;
            this.foundPlayerNames.clear();

            for (String s : p_146406_1_)
            {
                if (s.length() > 0)
                {
                    this.foundPlayerNames.add(s);
                }
            }

            String s1 = this.inputField.getText().substring(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false));
            String s2 = StringUtils.getCommonPrefix(p_146406_1_);

            if (s2.length() > 0 && !s1.equalsIgnoreCase(s2))
            {
                this.inputField.deleteFromCursor(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
                this.inputField.writeText(s2);
            }
            else if (this.foundPlayerNames.size() > 0)
            {
                this.playerNamesFound = true;
                this.autocompletePlayerNames();
            }
        }
    }

    /**
     * Greyed-out preview of the highlighted suggestion's remaining characters,
     * drawn right after the typed text. Only shown when the cursor is at the
     * very end of the input, to avoid weird overlap when editing mid-string.
     */
    private void renderGhostText()
    {
        ChatSuggestionHandler.Suggestion suggestion = this.chatSuggestionHandler.getSelected();

        if (suggestion == null)
        {
            return;
        }

        String text = this.inputField.getText();
        int cursorPos = this.inputField.getCursorPosition();

        if (cursorPos != text.length())
        {
            return;
        }

        int replaceStart = suggestion.getReplaceStart();

        if (replaceStart < 0 || replaceStart > text.length())
        {
            return; // suggestion is stale relative to the current text — skip this frame
        }

        String typedToken = text.substring(replaceStart);
        String full = suggestion.getInsertText();

        if (full.length() <= typedToken.length() || !full.toLowerCase().startsWith(typedToken.toLowerCase()))
        {
            return;
        }

        String ghost = full.substring(typedToken.length());
        int x = 4 + FontUtils.getFont("sf", 18).getStringWidth(text);
        int y = this.height - 12;

        FontUtils.getFont("sf", 18).drawStringWithShadow(ghost, (float)x, (float)y, 0x88AAAAAA);
    }

    /**
     * Floating list of suggestions above the input field, navigable with Up/Down,
     * applied with Tab. Client commands and server/plugin completions get distinct
     * colors so it's obvious at a glance which is which.
     */
    private void renderSuggestionDropdown()
    {
        List<ChatSuggestionHandler.Suggestion> suggestions = this.chatSuggestionHandler.getSuggestions();
        int selectedVisibleIndex = this.chatSuggestionHandler.getSelectedVisibleIndex();
        int totalCount = this.chatSuggestionHandler.getTotalSuggestionCount();
        boolean hasOverflow = totalCount > suggestions.size();

        int rowHeight = SUGGESTION_ROW_HEIGHT;
        int dropdownX = 2;
        int dropdownBottom = this.height - 16;

        int maxWidth = 0;

        for (ChatSuggestionHandler.Suggestion suggestion : suggestions)
        {
            maxWidth = Math.max(maxWidth, FontUtils.getFont("sf", 18).getStringWidth(suggestion.getDisplayText()));
        }

        String counterText = (this.chatSuggestionHandler.getSelectedIndex() + 1) + " / " + totalCount;

        if (hasOverflow)
        {
            maxWidth = Math.max(maxWidth, FontUtils.getFont("sf", 18).getStringWidth(counterText));
        }

        maxWidth += 5;

        for (int i = 0; i < suggestions.size(); i++)
        {
            ChatSuggestionHandler.Suggestion suggestion = suggestions.get(i);
            int rowY = dropdownBottom - (i + 1) * rowHeight;
            boolean selected = i == selectedVisibleIndex;

            boolean isClient = suggestion.getType() == ChatSuggestionHandler.SuggestionType.CLIENT;

            int bgColor = (selected ? 0x99000000 : 0x76000000);

            int textColor = isClient
                    ? (selected ? 0xFFBDA4BD : 0xFFAAAAAA) // client
                    : (selected ? 0xFF9CE9FF : 0xFFAAAAAA); // server

            drawRect(dropdownX, rowY, dropdownX + maxWidth, rowY + rowHeight, bgColor);
            FontUtils.getFont("sf", 18).drawStringWithShadow(suggestion.getDisplayText(), (float)(dropdownX + 2), (float)(rowY + 2), textColor);
        }

        // Small "12 / 47" indicator above the window so it's obvious there's
        // more to scroll to with Up/Down even though only ~6 rows are shown.
        if (hasOverflow)
        {
            int indicatorY = dropdownBottom - (suggestions.size() + 1) * rowHeight;
            drawRect(dropdownX, indicatorY, dropdownX + maxWidth, indicatorY + rowHeight, 0x99000000);
            FontUtils.getFont("sf", 18).drawStringWithShadow(counterText, (float)(dropdownX + 2), (float)(indicatorY + 2), 0xFF888888);
        }
    }

    public boolean hasActiveSuggestions()
    {
        return this.chatSuggestionHandler.hasSuggestions();
    }

    /**
     * Actual current pixel height of the suggestion dropdown (0 if it's not
     * showing), including the overflow counter row when present. Used by
     * GuiNewChat to push chat history up just enough to clear it — no more,
     * no less, so a 2-row dropdown doesn't shove chat up as far as a full one.
     */
    public int getSuggestionDropdownHeight()
    {
        if (!this.chatSuggestionHandler.hasSuggestions())
        {
            return 0;
        }

        int rowCount = this.chatSuggestionHandler.getSuggestions().size();
        boolean hasOverflow = this.chatSuggestionHandler.getTotalSuggestionCount() > rowCount;

        return (rowCount + (hasOverflow ? 1 : 0)) * SUGGESTION_ROW_HEIGHT;
    }

    public boolean doesGuiPauseGame()
    {
        return false;
    }

    /**
     * Fast start, soft landing — feels "swift" without overshooting.
     */
    private static float easeOutCubic(float t)
    {
        float f = 1.0F - t;
        return 1.0F - f * f * f;
    }
}