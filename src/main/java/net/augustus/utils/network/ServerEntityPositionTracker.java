package net.augustus.utils.network;

import fr.augustusfabric.added.PacketUtilsStatics;
import java.util.concurrent.ConcurrentHashMap;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_56964626;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class ServerEntityPositionTracker implements MC {
   public static final ConcurrentHashMap TRACKED_ENTITIES = new ConcurrentHashMap();

   public static void onPacket(C_03562565 packet, C_35369014 enumPacketDirection) {
      if (enumPacketDirection == C_35369014.f_38007858 && (packet instanceof C_48216712 || packet instanceof C_14614014 || packet instanceof C_27971442)) {
         if (packet instanceof C_48216712) {
            C_48216712 packet2 = (C_48216712)packet;
            C_42232651 entity = (C_42232651)TRACKED_ENTITIES.get(packet2.getEntityId());
            if (entity instanceof C_74425583) {
               C_74425583 entity2 = (C_74425583)entity;
               entity2.realServerPosX = entity2.realServerPosX + packet2.getPosX();
               entity2.realServerPosY = entity2.realServerPosY + packet2.getPosY();
               entity2.realServerPosZ = entity2.realServerPosZ + packet2.getPosZ();
               updateServerPosition(packet2, entity2);
            }
         }

         if (packet instanceof C_14614014) {
            C_14614014 packet3 = (C_14614014)packet;
            C_42232651 entity3 = (C_42232651)TRACKED_ENTITIES.get(packet3.m_55292927());
            if (entity3 instanceof C_74425583) {
               C_74425583 entity4 = (C_74425583)entity3;
               entity4.realServerPosX = packet3.m_71604511();
               entity4.realServerPosY = packet3.m_93455211();
               entity4.realServerPosZ = packet3.m_03604812();
               updateServerPosition(packet3, entity4);
            }
         }

         if (packet instanceof C_27971442) {
            PacketUtilsStatics.runOnMainThreadImmediate(() -> {
               C_27971442 packet4 = (C_27971442)packet;
               C_42232651 entityByID = mc.f_26407825.m_99124674(packet4.m_74342766());
               if (entityByID instanceof C_74425583) {
                  C_74425583 entity5 = (C_74425583)entityByID;
                  entity5.lastMotionX = packet4.m_07745354() / 8000.0;
                  entity5.lastMotionY = packet4.m_20197962() / 8000.0;
                  entity5.lastMotionZ = packet4.m_21923455() / 8000.0;
               }
            });
         }
      }
   }

   private static void updateServerPosition(C_03562565 packet, C_74425583 entity) {
      entity.trackedPosX = entity.predictedPosX;
      entity.trackedPosY = entity.predictedPosY;
      entity.trackedPosZ = entity.predictedPosZ;
      entity.predictedPosX = entity.realPosX;
      entity.predictedPosY = entity.realPosY;
      entity.predictedPosZ = entity.realPosZ;
      if (entity instanceof C_56964626) {
      }

      entity.realPosX = entity.realServerPosX / 32.0;
      entity.realPosY = entity.realServerPosY / 32.0;
      entity.realPosZ = entity.realServerPosZ / 32.0;
      PacketUtilsStatics.runOnMainThreadImmediate(() -> {
         C_94584382 vec = entity.packetPositionMap.put(packet, new C_94584382(entity.realPosX, entity.realPosY, entity.realPosZ));
      });
      entity.realPosRotationIncrements = 3;
   }
}
