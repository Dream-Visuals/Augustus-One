package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.viaversion.ViaAugustus;

public class ProtocolVersion extends Module {
   public final DoubleValue protocolVersionVal = (DoubleValue)new DoubleValue(this, "ProtocolVersionVal", 47.0, 0.0, 0.0, 0)
      .visibleWhen(() -> false)
      .withChangeListener(() -> this.applySelectedProtocolVersion());

   public ProtocolVersion() {
      super("ProtocolVersion", "ProtokollVersion", true, Color.RED, Categorys.MISC);
      this.setToggled(true);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   private void applySelectedProtocolVersion() {
      for (com.viaversion.viaversion.api.protocol.version.ProtocolVersion protocolVersion : com.viaversion.viaversion.api.protocol.version.ProtocolVersion.getReversedProtocols()) {
         if (protocolVersion.getVersion() == this.protocolVersionVal.getValue()) {
            ViaAugustus.targetProtocolVersion = protocolVersion;
            return;
         }
      }
   }
}
