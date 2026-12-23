package net.mindoth.shadowizardlib;

import net.mindoth.shadowizardlib.registries.KeyBinds;
import net.mindoth.shadowizardlib.event.ThanksList;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class ShadowizardLibClient {

    public static void registerHandlers() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(ShadowizardLibClient::clientSetup);
    }

    private static void clientSetup(final FMLClientSetupEvent event) {
        KeyBinds.register(event);
        MinecraftForge.EVENT_BUS.addListener(ShadowizardLibClient::tick);
        ThanksList.init();
    }

    public static long ticks = 0;
    public static void tick(TickEvent.ClientTickEvent event) {
        if ( event.phase == TickEvent.Phase.END ) {
            ticks++;
        }
    }
}
