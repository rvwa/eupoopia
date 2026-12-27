package dev.euphoria.api.gui.chat;

import dev.euphoria.api.commands.Command;
import dev.euphoria.managers.impl.CommandManager;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Drives the live chat-suggestion overlay: merges client-side command
 * suggestions (from {@link CommandManager}) with live server/plugin tab-complete
 * results into a single navigable dropdown. Rendering happens in GuiChat itself
 * (1.8.9 has no DrawContext abstraction, so it stays consistent with the rest
 * of GuiChat's immediate-mode drawing) — this class only tracks state.
 */
public class ChatSuggestionHandler
{
    public enum SuggestionType { CLIENT, SERVER }

    public static class Suggestion
    {
        @Getter private final int replaceStart;
        @Getter private final String insertText;
        @Getter private final String displayText;
        @Getter private final SuggestionType type;

        public Suggestion(int replaceStart, String insertText, String displayText, SuggestionType type)
        {
            this.replaceStart = replaceStart;
            this.insertText = insertText;
            this.displayText = displayText;
            this.type = type;
        }
    }

    /**
     * Called by GuiChat to fire off a live server tab-complete request
     * (text passed is everything before the cursor, same convention as
     * the existing C14PacketTabComplete flow).
     */
    public interface ServerCompletionRequester
    {
        void request(String textBeforeCursor);
    }

    private static final String CLIENT_PREFIX = ".";
    private static final long SERVER_DEBOUNCE_MS = 150L;
    private static final int MAX_VISIBLE_SUGGESTIONS = 6;

    private final ServerCompletionRequester requester;

    private List<Suggestion> suggestions = Collections.emptyList();
    private int suggestionIndex = 0;
    private int scrollOffset = 0;
    private String lastInput = "";

    private boolean serverRequestDirty = false;
    private String pendingServerInput = "";
    private long lastServerRequestTime = 0L;

    public ChatSuggestionHandler(ServerCompletionRequester requester)
    {
        this.requester = requester;
    }

    /**
     * Call whenever the input field's text changes (every key press is fine —
     * it's cheap and no-ops if the text is unchanged).
     */
    public void onInputChanged(String fullText, int cursorPos)
    {
        if (fullText.equals(this.lastInput))
        {
            return;
        }

        this.lastInput = fullText;
        this.suggestionIndex = 0;
        this.scrollOffset = 0;

        if (fullText.startsWith(CLIENT_PREFIX))
        {
            this.suggestions = buildClientSuggestions(fullText);
            this.serverRequestDirty = false;
        }
        else if (fullText.startsWith("/"))
        {
            // Keep whatever's currently shown (slightly stale) until the debounced
            // request resolves — avoids the dropdown flickering empty every keystroke.
            // But prune anything that no longer fits the current text, or a fast
            // backspace/retype can leave a suggestion pointing past the end of the
            // (now shorter) string and crash on render.
            pruneStaleSuggestions(fullText);
            this.pendingServerInput = fullText.substring(0, cursorPos);
            this.serverRequestDirty = true;
        }
        else
        {
            this.suggestions = Collections.emptyList();
            this.serverRequestDirty = false;
        }
    }

    /**
     * Call once per client tick (GuiChat.updateScreen) to flush the debounced
     * server completion request.
     */
    public void tick()
    {
        if (this.serverRequestDirty && System.currentTimeMillis() - this.lastServerRequestTime >= SERVER_DEBOUNCE_MS)
        {
            this.serverRequestDirty = false;
            this.lastServerRequestTime = System.currentTimeMillis();

            if (this.requester != null)
            {
                this.requester.request(this.pendingServerInput);
            }
        }
    }

    /**
     * Call when the server replies to a live tab-complete request fired by this handler.
     * GuiChat must pass the *current* input text (not whatever was sent in the request) —
     * a little staleness is fine, same as vanilla tab-complete.
     */
    public void onServerCompletionsReceived(String currentFullText, String[] completions)
    {
        if (!currentFullText.startsWith("/"))
        {
            return; // user backspaced out of command mode before the reply came back
        }

        int replaceStart = findLastTokenStart(currentFullText);
        List<Suggestion> result = new ArrayList<>();

        for (String completion : completions)
        {
            if (completion != null && completion.length() > 0)
            {
                result.add(new Suggestion(replaceStart, completion, completion, SuggestionType.SERVER));
            }
        }

        this.suggestions = result;
        if (this.suggestionIndex >= result.size())
        {
            this.suggestionIndex = 0;
            this.scrollOffset = 0;
        }
    }

    public boolean hasSuggestions()
    {
        return !this.suggestions.isEmpty();
    }

    public List<Suggestion> getSuggestions()
    {
        int from = Math.min(this.scrollOffset, this.suggestions.size());
        int to = Math.min(from + MAX_VISIBLE_SUGGESTIONS, this.suggestions.size());
        return Collections.unmodifiableList(this.suggestions.subList(from, to));
    }

    public int getTotalSuggestionCount()
    {
        return this.suggestions.size();
    }

    public int getSelectedIndex()
    {
        return this.suggestionIndex;
    }

    /**
     * Index of the selected row WITHIN the currently visible window
     * (i.e. relative to {@link #getSuggestions()}) — use this for highlighting
     * dropdown rows. {@link #getSelectedIndex()} is the absolute index into
     * the full list and is meant for things like a "12 / 47" counter.
     */
    public int getSelectedVisibleIndex()
    {
        return this.suggestionIndex - this.scrollOffset;
    }

    public Suggestion getSelected()
    {
        if (this.suggestions.isEmpty())
        {
            return null;
        }

        return this.suggestions.get(this.suggestionIndex);
    }

    public void navigate(int direction)
    {
        if (this.suggestions.isEmpty())
        {
            return;
        }

        int size = this.suggestions.size();
        this.suggestionIndex = ((this.suggestionIndex + direction) % size + size) % size;

        // Slide the visible window so the selection is always on-screen instead
        // of just clamping — this is what actually makes long lists scroll.
        if (this.suggestionIndex < this.scrollOffset)
        {
            this.scrollOffset = this.suggestionIndex;
        }
        else if (this.suggestionIndex >= this.scrollOffset + MAX_VISIBLE_SUGGESTIONS)
        {
            this.scrollOffset = this.suggestionIndex - MAX_VISIBLE_SUGGESTIONS + 1;
        }

        // Wrapping around to the very top/bottom should snap the window there
        // immediately rather than creeping one row at a time.
        if (this.suggestionIndex == 0)
        {
            this.scrollOffset = 0;
        }
        else if (this.suggestionIndex == size - 1)
        {
            this.scrollOffset = Math.max(0, size - MAX_VISIBLE_SUGGESTIONS);
        }
    }

    /**
     * Returns true if the message was handled as a client command (i.e. GuiChat
     * should NOT forward it to the server as a normal chat packet).
     */
    public boolean handleSend(String fullText)
    {
        boolean handled = CommandManager.INSTANCE.handleMessages(fullText);

        if (handled)
        {
            reset();
        }

        return handled;
    }

    public void reset()
    {
        this.suggestions = Collections.emptyList();
        this.suggestionIndex = 0;
        this.scrollOffset = 0;
        this.lastInput = "";
        this.serverRequestDirty = false;
    }

    private List<Suggestion> buildClientSuggestions(String fullText)
    {
        String withoutPrefix = fullText.substring(CLIENT_PREFIX.length());
        int firstSpaceIdx = withoutPrefix.indexOf(' ');
        List<Suggestion> result = new ArrayList<>();

        if (firstSpaceIdx == -1)
        {
            // Still typing the command name itself
            String partial = withoutPrefix;
            int replaceStart = CLIENT_PREFIX.length();

            for (Command cmd : CommandManager.INSTANCE.getCommands().values())
            {
                if (matchesPartial(cmd, partial))
                {
                    String display = CLIENT_PREFIX + cmd.getName() + " - " + cmd.getDescription();
                    result.add(new Suggestion(replaceStart, cmd.getName(), display, SuggestionType.CLIENT));
                }
            }
        }
        else
        {
            // Command name is complete — look for argument suggestions
            String commandName = withoutPrefix.substring(0, firstSpaceIdx);
            Command match = null;

            for (Command cmd : CommandManager.INSTANCE.getCommands().values())
            {
                if (cmd.matches(commandName))
                {
                    match = cmd;
                    break;
                }
            }

            if (match != null)
            {
                String argsText = withoutPrefix.substring(firstSpaceIdx + 1);
                String[] args = argsText.trim().isEmpty() ? new String[0] : argsText.trim().split("\\s+");

                // A trailing space means the player finished the previous token and
                // is now starting a new (currently empty) argument slot. Without this,
                // ".config save " still reports args.length == 1 and command code has
                // no way to tell "still typing arg 1" apart from "arg 1 done, space hit".
                if (argsText.isEmpty() || argsText.endsWith(" "))
                {
                    String[] extended = new String[args.length + 1];
                    System.arraycopy(args, 0, extended, 0, args.length);
                    extended[args.length] = "";
                    args = extended;
                }

                String lastArg = args.length == 0 ? "" : args[args.length - 1];
                int replaceStart = fullText.length() - lastArg.length();

                for (String suggestion : match.getArgumentSuggestions(args))
                {
                    if (suggestion.toLowerCase().startsWith(lastArg.toLowerCase()))
                    {
                        result.add(new Suggestion(replaceStart, suggestion, suggestion, SuggestionType.CLIENT));
                    }
                }
            }
        }

        return result;
    }

    private boolean matchesPartial(Command cmd, String partial)
    {
        if (partial.isEmpty())
        {
            return true;
        }

        if (cmd.getName().toLowerCase().startsWith(partial.toLowerCase()))
        {
            return true;
        }

        String alias = cmd.getAlias();
        return alias != null && alias.toLowerCase().startsWith(partial.toLowerCase());
    }

    private void pruneStaleSuggestions(String currentText)
    {
        if (this.suggestions.isEmpty())
        {
            return;
        }

        List<Suggestion> valid = new ArrayList<>();

        for (Suggestion suggestion : this.suggestions)
        {
            if (suggestion.getReplaceStart() >= 0 && suggestion.getReplaceStart() <= currentText.length())
            {
                valid.add(suggestion);
            }
        }

        this.suggestions = valid;

        if (this.suggestionIndex >= valid.size())
        {
            this.suggestionIndex = 0;
            this.scrollOffset = 0;
        }
    }

    private int findLastTokenStart(String text)
    {
        int idx = text.length();

        while (idx > 0 && !Character.isWhitespace(text.charAt(idx - 1)))
        {
            idx--;
        }

        return idx;
    }
}