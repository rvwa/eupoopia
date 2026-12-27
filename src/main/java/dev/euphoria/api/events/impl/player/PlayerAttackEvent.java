package dev.euphoria.api.events.impl.player;

import dev.euphoria.api.events.CancellableEvent;
import lombok.AllArgsConstructor;
import net.minecraft.entity.EntityLivingBase;

@AllArgsConstructor
public class PlayerAttackEvent extends CancellableEvent {
    public EntityLivingBase target;
}
