package fr.augustusfabric;

import net.fabricmc.api.ClientModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Point d'entrée Fabric. Le vrai démarrage d'Augustus se fait dans Minecraft.init (MinecraftHookMixin). */
public class AugustusMod implements ClientModInitializer {
	public static final Logger LOGGER = LogManager.getLogger("Augustus");

	@Override
	public void onInitializeClient() {
		LOGGER.info("Augustus (port Fabric) chargé");
	}
}
