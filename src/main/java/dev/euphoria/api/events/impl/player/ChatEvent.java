package dev.euphoria.api.events.impl.player;

import dev.euphoria.api.events.CancellableEvent;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public final class ChatEvent extends CancellableEvent {
    public String message;
}
