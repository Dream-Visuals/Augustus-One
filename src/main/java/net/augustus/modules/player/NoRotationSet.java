package net.augustus.modules.player;

import java.awt.Color;
import java.util.Set;
import net.augustus.Augustus;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket.Argument;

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

   public static boolean isRelativeZeroTeleport(PlayerMoveS2CPacket packet) {
      if (Augustus.getInstance().getModuleManager().noRotationSet.mode.getSelectedValue().equalsIgnoreCase("Test")
         && Augustus.getInstance().getModuleManager().noRotationSet.isToggled()) {
         Set flags = packet.getFlags();
         return packet.getX() == 0.0
            && packet.getY() == 0.0
            && packet.getZ() == 0.0
            && packet.getYaw() == 0.0F
            && packet.getPitch() == 0.0F
            && flags.contains(Argument.X)
            && flags.contains(Argument.Y)
            && flags.contains(Argument.Z)
            && flags.contains(Argument.YAW)
            && flags.contains(Argument.PITCH);
      } else {
         return false;
      }
   }
}
