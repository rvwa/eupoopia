package dev.euphoria.modules.impl.misc;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.world.WorldJoinEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.api.properties.impl.DescriptorProperty;
import dev.euphoria.api.properties.impl.NumberProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.network.play.client.C01PacketChatMessage;

// SHUT UP

public final class SpammerModule extends Module {

    public SpammerModule() {
        super("Spammer", "Spams useful messages into the chat", ModuleCategory.MISC);
    }

    private final NumberProperty delay = new NumberProperty("Delay", 20, 0, 200, 1);
    private final Property<Boolean> autoDisable = new Property<>("Auto Disable", true);
    private final Property<Boolean> bypass = new Property<>("Bypass", true);
    private final NumberProperty bypassLength = new NumberProperty("Bypass Length", 16, 1, 256, 1, ()-> !bypass.getValue());

    private final DescriptorProperty helpMEEE = new DescriptorProperty("Add commas for a new message");
    private final Property<String> message = new Property<>("Message", "message 1,message 2");

    @EventHook
    public void onWorldJoin(WorldJoinEvent event) {
        if (mc.thePlayer == null) return;

        if (autoDisable.getValue()) {
            toggle();
        }
    }

    private int timer;

    private String getMessage() {
        String value = message.getValue();

        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        String[] messages = value.split(",");

        return messages[(int) (Math.random() * messages.length)].trim();
    }

    @EventHook
    public void onTick(ClientTickEvent event) {

        if(timer <= 0) {
            String text = getMessage();

            if(bypass.getValue()) {
                String random = randomAlphabetic(bypassLength.getValue().intValue());
                text += " " + random;
            }

            if(text.length() > 256) {
                text = text.substring(0, 256);
            }

            mc.getNetHandler().addToSendQueue(
                    new C01PacketChatMessage(message.getValue())
            );
            timer = delay.getValue().intValue();
        } else {
            timer--;
        }
    }

    private String randomAlphabetic(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }

        return sb.toString();
    }
}
