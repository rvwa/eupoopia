package dev.euphoria.api.events.impl.render;

import dev.euphoria.api.events.Event;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public final class Render2DEvent implements Event {
    public final float partialTicks;
}
