package dev.euphoria.api.anticheat;

import dev.euphoria.Euphoria;
import dev.euphoria.api.anticheat.checks.combat.*;
import dev.euphoria.api.anticheat.checks.movement.*;
import dev.euphoria.api.anticheat.checks.player.*;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.player.PreUpdateEvent;
import dev.euphoria.api.events.impl.world.BlockPlaceEvent;
import dev.euphoria.modules.impl.misc.AnticheatModule;
import lombok.var;

import java.util.ArrayList;

public class CheckManager {
    private final ArrayList<Check> checks = new ArrayList<>();

    public CheckManager() {
        var anticheat = Euphoria.INSTANCE.getModuleManager().getModule(AnticheatModule.class);;

        // ill add more later im so tiredp ls;

        checks.add(new AutoBlock(anticheat));
        checks.add(new NoSlowA(anticheat));
        checks.add(new NoSlowB(anticheat));
        checks.add(new ScaffoldA(anticheat));
        checks.add(new ScaffoldB(anticheat));
        checks.add(new TimerA(anticheat));
        checks.add(new StepA(anticheat));

        Euphoria.INSTANCE.getEventBus().subscribe(this);
    }

    @EventHook
    public void onPreUpdate(PreUpdateEvent event) {
        if(!Euphoria.INSTANCE.getModuleManager().getModule(AnticheatModule.class).isEnabled()) {
            return;
        }

        checks.forEach(Check::onPreUpdate);
    }

    @EventHook
    public void onPacketReceive(PacketReceivedEvent event) {
        if(!Euphoria.INSTANCE.getModuleManager().getModule(AnticheatModule.class).isEnabled()) {
            return;
        }

        checks.forEach(p->p.onPacket(event.getPacket()));
    }

    @EventHook
    public void onBlock(BlockPlaceEvent event) {
        if(!Euphoria.INSTANCE.getModuleManager().getModule(AnticheatModule.class).isEnabled()) {
            return;
        }

        checks.forEach(p->p.onBlock(event.pos, event.state));
    }
}
