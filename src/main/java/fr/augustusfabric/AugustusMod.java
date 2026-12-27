package fr.augustusfabric;

import net.fabricmc.api.ClientModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AugustusMod implements ClientModInitializer {
   public static final Logger LOGGER = LogManager.getLogger("Augustus");

   public void onInitializeClient() {
      LOGGER.info("Augustus (port Fabric) chargé");
   }
}
