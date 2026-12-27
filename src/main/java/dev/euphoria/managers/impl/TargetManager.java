package dev.euphoria.managers.impl;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.modules.impl.misc.AntiBotModule;
import dev.euphoria.utils.client.FriendUtils;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static dev.euphoria.utils.misc.IMinecraft.mc;

public class TargetManager {

    @Getter
    private static List<Entity> targetList = new CopyOnWriteArrayList<>();
//    @Getter
    @Setter
    private static List<Targets> targets;
    @Getter
    @Setter
    private static boolean searching;

    public TargetManager() {
        targets = Arrays.asList(Targets.PLAYERS, Targets.HOSTILES, Targets.TEAMMATES, Targets.INVISIBLES);
        searching = false;
    }

    public enum Targets {
        PLAYERS("Players"),
        TEAMMATES("Teammates"),
        INVISIBLES("Invisibles"),
        HOSTILES("Hostiles"),
        ANIMALS("Animals");

        public final String name;

        Targets(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if (searching) {
            targetList = getTargets();
        }
    }

    private List<Entity> getTargets() {
        if (mc.theWorld == null || mc.thePlayer == null) return new CopyOnWriteArrayList<>();

        return mc.theWorld.loadedEntityList.stream()
                .filter(entity -> entity instanceof EntityLivingBase)
                .filter(entity -> entity != mc.thePlayer)
                .filter(entity -> !entity.isDead)
                .filter(entity -> ((EntityLivingBase) entity).getHealth() > 0)
                .filter(entity -> mc.thePlayer.getDistanceToEntity(entity) <= 6.0f)
                .filter(entity -> {
                    if (!(entity instanceof EntityPlayer)) return true;
                    EntityPlayer player = (EntityPlayer) entity;
                    return !FriendUtils.isFriend(player) &&
                            !Euphoria.INSTANCE.getModuleManager().getModule(AntiBotModule.class).isBot(player);
                })
                .filter(this::isValidEntity)
                .collect(Collectors.toList());
    }

    private boolean isValidEntity(Entity entity) {
        if (entity instanceof EntityPlayer) {
            if (!targets.contains(Targets.TEAMMATES) && inTeam(mc.thePlayer, entity)) {
                return false;
            }
        }

        if (entity.isInvisible() && !targets.contains(Targets.INVISIBLES)) {
            return false;
        }

        if (entity instanceof EntityPlayer) {
            return targets.contains(Targets.PLAYERS);
        }
        if (entity instanceof EntityMob) {
            return targets.contains(Targets.HOSTILES);
        }
        if (entity instanceof EntityAnimal) {
            return targets.contains(Targets.ANIMALS);
        }

        return false;
    }

    private static boolean inTeam(@NonNull ICommandSender entity0, @NonNull ICommandSender entity1) {
        String s = "\u00a7" + teamColor(entity0);
        return entity0.getDisplayName().getFormattedText().contains(s)
                && entity1.getDisplayName().getFormattedText().contains(s);
    }

    private static @NonNull String teamColor(@NonNull ICommandSender player) {
        Matcher matcher = Pattern.compile("\u00a7(.).*\u00a7r").matcher(player.getDisplayName().getFormattedText());
        return matcher.find() ? matcher.group(1) : "f";
    }
}