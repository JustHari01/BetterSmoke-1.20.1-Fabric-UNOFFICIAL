package net.marlilo.bettersmoke.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.marlilo.bettersmoke.client.BettersmokeConfig;
import net.marlilo.bettersmoke.client.WindManager;

@Environment(value=EnvType.CLIENT)
public class BettersmokeClient
implements ClientModInitializer {
    public void onInitializeClient() {
        BettersmokeConfig.INSTANCE.load();
        ClientTickEvents.END_CLIENT_TICK.register(WindManager::tick);
    }
}
