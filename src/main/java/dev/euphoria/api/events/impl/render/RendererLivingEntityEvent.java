package dev.euphoria.api.events.impl.render;

import dev.euphoria.api.events.CancellableEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

@Getter
@Setter
public class RendererLivingEntityEvent extends CancellableEvent {
    private boolean post;
    private final EntityLivingBase entity;
    private final RendererLivingEntity<?> renderer;
    private final float partialTicks;
    private final double x,y,z;

    public void setPost() {
        post = true;
    }

    public RendererLivingEntityEvent(EntityLivingBase entity,
                                     RendererLivingEntity<?> renderer,
                                     float partialTicks,
                                     double x,
                                     double y,
                                     double z) {
        this.entity = entity;
        this.renderer = renderer;
        this.partialTicks = partialTicks;
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
