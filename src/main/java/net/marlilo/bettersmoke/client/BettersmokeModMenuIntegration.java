package net.marlilo.bettersmoke.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.marlilo.bettersmoke.client.BettersmokeConfigScreen;

@Environment(value=EnvType.CLIENT)
public class BettersmokeModMenuIntegration
implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return BettersmokeConfigScreen::new;
    }
}
