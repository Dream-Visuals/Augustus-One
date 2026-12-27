package net.augustus.viaversion.platform;

import com.viaversion.viaversion.platform.UserConnectionViaVersionPlatform;
import java.io.File;
import java.util.logging.Logger;
import net.augustus.Augustus;
import org.slf4j.LoggerFactory;

public final class ViaAugustusPlatform extends UserConnectionViaVersionPlatform {
   public ViaAugustusPlatform() {
      super(new File("ViaVersion"));
   }

   @Override
   public Logger createLogger(String str) {
      return new Slf4jJulLoggerAdapter(LoggerFactory.getLogger(str));
   }

   @Override
   public String getPlatformVersion() {
      return Augustus.getInstance().getVersion();
   }

   @Override
   public boolean isProxy() {
      return true;
   }

   @Override
   public String getPlatformName() {
      return "Augustus";
   }
}
