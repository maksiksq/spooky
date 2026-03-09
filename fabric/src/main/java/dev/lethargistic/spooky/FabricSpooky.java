package dev.lethargistic.spooky;

import dev.lethargistic.spooky.spook.ModEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

public class FabricSpooky implements ClientModInitializer {
    
    @Override
    public void onInitializeClient() {
        
        // This method is invoked by the Fabric mod loader when it is ready
        // to load your mod. You can access Fabric and Common code in this
        // project.

        // Use Fabric to bootstrap the Common mod.
        CommonClass.init();

        ModEvents.register();
    }
}
