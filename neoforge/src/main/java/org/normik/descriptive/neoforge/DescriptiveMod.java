package org.normik.descriptive.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.normik.descriptive.Descriptive;
import org.normik.descriptive.neoforge.network.NeoForgeNetworkHandler;

@Mod(Descriptive.MOD_ID)
public final class DescriptiveMod {
    public DescriptiveMod(IEventBus modBus) {
        modBus.addListener(NeoForgeNetworkHandler::registerPayloads);
        Descriptive.LOGGER.info("Initializing {} (NeoForge)", Descriptive.MOD_NAME);
    }
}
