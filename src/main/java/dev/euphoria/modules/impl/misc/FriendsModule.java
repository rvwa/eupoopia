package dev.euphoria.modules.impl.misc;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.MiddleClickEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.FriendUtils;
import dev.euphoria.utils.render.notifications.NotificationType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;

public final class FriendsModule extends Module {

    public FriendsModule() {
        super("Friends", "You don't even have friends why are you using this...", ModuleCategory.MISC);
    }

    public final Property<Boolean> midClickAdd = new Property<>("Mid-Click Add", true);

    @EventHook
    public void onMidClick(MiddleClickEvent event) {
        if(!midClickAdd.getValue()) return;

        if (mc.objectMouseOver != null &&
                mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY &&
                mc.objectMouseOver.entityHit instanceof EntityPlayer) {

            EntityPlayer clickedPlayer = (EntityPlayer) mc.objectMouseOver.entityHit;

            if (clickedPlayer != mc.thePlayer) {
                if (FriendUtils.isFriend(clickedPlayer)) {
                    FriendUtils.remove(clickedPlayer.getName());
                    Euphoria.INSTANCE.getNotificationManager().pop(getLabel(), "§fRemoved §c" + clickedPlayer.getName() + "§f from exclusion list", NotificationType.INFO);
                } else {
                    FriendUtils.add(clickedPlayer.getName());
                    Euphoria.INSTANCE.getNotificationManager().pop(getLabel(), "§Added §c" + clickedPlayer.getName() + "§f from exclusion list", NotificationType.INFO);
                }
                event.setCancelled(true);
            }
        }
    }
}
