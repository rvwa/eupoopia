package dev.euphoria.modules.impl.combat;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.properties.Property;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C02PacketUseEntity;

public final class AutoWeaponModule extends Module {

    public AutoWeaponModule() {
        super("Auto Weapon",
                "Automatically switches to the best weapon in combat.",
                ModuleCategory.COMBAT
        );
    }

    @EventHook
    public void onPacket(PacketSendEvent event) {
        if (event.getPacket() instanceof C02PacketUseEntity) {
            final int bestWeapon = this.getBestWeaponFromHotBar();

            if (bestWeapon != -1) {
                mc.thePlayer.inventory.currentItem = bestWeapon;
            }
        }
    }

    private int getBestWeaponFromHotBar() {
        int bestSword = -1;
        float bestDamage = 0.0F;

        for (int i = 0; i < 9; i++) {
            if (mc.thePlayer.inventory.mainInventory[i] != null) {
                float damage = 0.0F;
                if (mc.thePlayer.inventory.mainInventory[i].getItem() instanceof ItemSword) {
                    damage = ((ItemSword) mc.thePlayer.inventory.mainInventory[i].getItem()
                    ).getDamageVsEntity();
                    damage += (float) (0.25 * EnchantmentHelper.getEnchantmentLevel(
                            Enchantment.sharpness.effectId,
                            mc.thePlayer.inventory.mainInventory[i]));
                }

                if (damage > bestDamage) {
                    bestDamage = damage;
                    bestSword = i;
                }
            }
        }
        return bestSword;
    }
}
