package dev.euphoria.api.events.impl.player;

import dev.euphoria.api.events.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public final class LadderEvent implements Event {
    private double motionY;
}
