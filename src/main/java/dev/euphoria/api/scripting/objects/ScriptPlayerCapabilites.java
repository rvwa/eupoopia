package dev.euphoria.api.scripting.objects;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.player.PlayerCapabilities;

@Setter
@Getter
public class ScriptPlayerCapabilites {

    public PlayerCapabilities getActualAbilites() {
        PlayerCapabilities playerCapabilities = new PlayerCapabilities();

        playerCapabilities.setFlySpeed(flySpeed);
        playerCapabilities.setPlayerWalkSpeed(walkSpeed);
        playerCapabilities.allowEdit = allowEdit;
        playerCapabilities.disableDamage = disableDamage;
        playerCapabilities.isFlying = isFlying;
        playerCapabilities.allowFlying = allowFlying;
        playerCapabilities.isCreativeMode = isCreativeMode;
        return playerCapabilities;
    }

    public boolean disableDamage;
    public boolean isFlying;
    public boolean allowFlying;
    public boolean isCreativeMode;
    public boolean allowEdit = true;
    private float flySpeed = 0.05F;
    private float walkSpeed = 0.1F;
}
