package dev.euphoria.modules.impl.render.targetinfo;

import dev.euphoria.modules.impl.render.TargetInfoModule;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;

public abstract class TargetInfoMode {
    protected final Minecraft mc = Minecraft.getMinecraft();
    @Getter
    private final String name;

    public TargetInfoMode(String name) {
        this.name = name;
    }

    public abstract int getMinWidth();
    public abstract int getHudHeight();
    public abstract int getLabelHeight();

    public abstract void draw(EntityLivingBase targetEntity, TargetInfoModule.TargetState state,
                              double x, double y, long now, float delta);
}