package dev.euphoria.api.events.impl.player;

import dev.euphoria.api.events.CancellableEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class StepEvent extends CancellableEvent {
    private double height;
}
