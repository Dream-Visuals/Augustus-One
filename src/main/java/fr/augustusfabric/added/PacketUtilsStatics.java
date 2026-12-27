package fr.augustusfabric.added;

import fr.augustusfabric.compat.optifine.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_47909326;

public final class PacketUtilsStatics {
   public static int lastDimensionId = Integer.MIN_VALUE;

   public static void runOnMainThread(Runnable runnable) {
      if (Minecraft.m_20213497().m_33616981()) {
         runnable.run();
      } else {
         Minecraft.m_20213497().m_78135006(runnable);
      }
   }

   public static void runOnMainThreadImmediate(Runnable runnable) {
      if (Minecraft.m_20213497().m_33616981()) {
         runnable.run();
      } else {
         Minecraft.m_20213497().addScheduledTaskDirect(runnable);
      }
   }

   public static void clientPreProcessPacket(C_03562565 packet) {
      if (packet instanceof C_24866764) {
         Config.getRenderGlobal().checkFirstWorldLoad();
      }

      if (packet instanceof C_04694721) {
         lastDimensionId = ((C_04694721)packet).m_61351038();
      } else if (packet instanceof C_47909326) {
         lastDimensionId = ((C_47909326)packet).m_85613204();
      } else {
         lastDimensionId = Integer.MIN_VALUE;
      }
   }
}
