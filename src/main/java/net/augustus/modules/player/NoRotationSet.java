package net.augustus.modules.player;

import java.awt.Color;
import java.util.Set;
import net.augustus.Augustus;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_24866764.C_00540229;

public class NoRotationSet extends Module {
   public final StringValue mode = new StringValue(this, "Mode", "Default", new String[]{"Default", "Test"});

   public NoRotationSet() {
      super("NoRotationSet", "KeineRotationssetzung", new Color(26, 108, 135), Categorys.PLAYER);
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

   public static boolean isRelativeZeroTeleport(C_24866764 packet) {
      if (Augustus.getInstance().getModuleManager().noRotationSet.mode.getSelectedValue().equalsIgnoreCase("Test")
         && Augustus.getInstance().getModuleManager().noRotationSet.isToggled()) {
         Set flags = packet.getFlags();
         return packet.m_08637855() == 0.0
            && packet.m_74552989() == 0.0
            && packet.m_29318203() == 0.0
            && packet.m_20242117() == 0.0F
            && packet.m_51934531() == 0.0F
            && flags.contains(C_00540229.f_55400447)
            && flags.contains(C_00540229.f_70805004)
            && flags.contains(C_00540229.f_91699251)
            && flags.contains(C_00540229.f_04662754)
            && flags.contains(C_00540229.f_78215650);
      } else {
         return false;
      }
   }
}
