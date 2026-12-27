package dev.euphoria.modules.impl.misc;

import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.world.EntityHurtSoundEvent;
import dev.euphoria.api.properties.impl.ModeProperty;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.SoundUtils;

public final class HitSoundsModule extends Module {

    public final ModeProperty<HitSoundsMode> mode = new ModeProperty<>("Mode", HitSoundsMode.EUPHORIA);

    private enum HitSoundsMode {
        EUPHORIA("Euphoria"),
        SKEET("Skeet"),
        ;

        public final String name;

        HitSoundsMode(String name) {
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    @EventHook
    public void onEntityHitSound(EntityHurtSoundEvent event) {
        event.setCancelled(true);

        switch (mode.getValue()) {
            case EUPHORIA:
                // TODO: someone needs to make a sound lol
//                SoundUtils.playSound("euphoria-hit-sound.wav");
                break;

            case SKEET:
                SoundUtils.playSound("skeet.wav");
                break;
        }
    }

    public HitSoundsModule() {
        super("HitSounds", "Sends a custom sound on hit.", ModuleCategory.MISC);
    }
}
