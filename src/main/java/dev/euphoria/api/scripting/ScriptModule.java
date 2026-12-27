package dev.euphoria.api.scripting;

import dev.euphoria.Euphoria;
import dev.euphoria.api.events.annotations.EventHook;
import dev.euphoria.api.events.impl.client.ClientTickEvent;
import dev.euphoria.api.events.impl.client.PacketReceivedEvent;
import dev.euphoria.api.events.impl.client.PacketSendEvent;
import dev.euphoria.api.events.impl.player.MotionEvent;
import dev.euphoria.api.events.impl.player.MoveEvent;
import dev.euphoria.api.events.impl.player.PlayerAttackEvent;
import dev.euphoria.api.events.impl.render.Render2DEvent;
import dev.euphoria.api.events.impl.render.Render3DEvent;
import dev.euphoria.modules.Module;
import dev.euphoria.modules.ModuleCategory;
import dev.euphoria.utils.client.LoggingUtils;
import jdk.nashorn.api.scripting.JSObject;
import lombok.Getter;
import lombok.Setter;

import java.io.File;
import java.util.HashMap;

public class ScriptModule extends Module {
    private final HashMap<String, JSObject> eventMap;
    @Getter
    private final File file;
    @Getter
    @Setter
    private boolean reloadable = true;

    public ScriptModule(String name, String description, HashMap<String, JSObject> events, File file) {
        super(name, description, ModuleCategory.SCRIPTS);
        eventMap = events;
        this.file = file;
    }

    @EventHook
    public void onRender2D(Render2DEvent event) {
        if(eventMap.containsKey("render")) {
            try {
                eventMap.get("render").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in render2D event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("render");
                Euphoria.sendChatMessage(getLabel() + " unloaded render event");
            }
        }
    }

    @EventHook
    public void onRender3D(Render3DEvent event) {
        if(eventMap.containsKey("render3D")) {
            try {
                eventMap.get("render3D").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in render3D event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("render3D");
                Euphoria.sendChatMessage(getLabel() + " unloaded render3D event");
            }
        }
    }

    @EventHook
    public void onMotion(MotionEvent event) {
        if(!event.isPre()) return;

        if(eventMap.containsKey("motion")) {
            try {
                eventMap.get("motion").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in motion event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("motion");
                Euphoria.sendChatMessage(getLabel() + " unloaded motion event");
            }
        }
    }

    @EventHook
    public void onMove(MoveEvent event) {

        if(eventMap.containsKey("move")) {
            try {
                eventMap.get("move").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in move event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("move");
                Euphoria.sendChatMessage(getLabel() + " unloaded move event");
            }
        }
    }

    @EventHook
    public void onTick(ClientTickEvent event) {

        if(eventMap.containsKey("tick")) {
            try {
                eventMap.get("tick").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in tick event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("tick");
                Euphoria.sendChatMessage(getLabel() + " unloaded tick event");
            }
        }
    }

    @EventHook
    public void onPacketSend(PacketSendEvent event) {

        if(eventMap.containsKey("packetSend")) {
            try {
                eventMap.get("packetSend").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in packetSend event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("packetSend");
                Euphoria.sendChatMessage(getLabel() + " unloaded packetSend event");
            }
        }
    }

    @EventHook
    public void onPacketReceive(PacketReceivedEvent event) {

        if(eventMap.containsKey("packetReceive")) {
            try {
                eventMap.get("packetReceive").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in packetReceive event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("packetReceive");
                Euphoria.sendChatMessage(getLabel() + " unloaded packetReceive event");
            }
        }
    }

    @EventHook
    public void onAttack(PlayerAttackEvent event) {

        if(eventMap.containsKey("attack")) {
            try {
                eventMap.get("attack").call(null, event);
            } catch (Exception exception) {
                LoggingUtils.sendScriptsError("in attack event",this);
                Euphoria.sendChatMessage(exception.getMessage());

                eventMap.remove("attack");
                Euphoria.sendChatMessage(getLabel() + " unloaded attack event");
            }
        }
    }
}
