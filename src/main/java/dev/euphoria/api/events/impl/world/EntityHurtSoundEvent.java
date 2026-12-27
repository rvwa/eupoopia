package dev.euphoria.api.events.impl.world;

import dev.euphoria.api.events.CancellableEvent;
import lombok.AllArgsConstructor;
import net.minecraft.entity.EntityLivingBase;

@AllArgsConstructor
public class EntityHurtSoundEvent extends CancellableEvent {
    public final EntityLivingBase entity;
}
