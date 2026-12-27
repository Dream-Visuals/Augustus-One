package net.augustus.utils.network;

import java.util.concurrent.ConcurrentHashMap;
import net.augustus.utils.interfaces.MC;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.network.PacketFlow;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.util.math.Vec3d;

public class ServerEntityPositionTracker implements MC {
   public static final ConcurrentHashMap TRACKED_ENTITIES = new ConcurrentHashMap();

   public static void onPacket(Packet packet, PacketFlow enumPacketDirection) {
      if (enumPacketDirection == PacketFlow.CLIENTBOUND
         && (packet instanceof EntityMoveS2CPacket || packet instanceof EntityTeleportS2CPacket || packet instanceof EntityVelocityS2CPacket)) {
         if (packet instanceof EntityMoveS2CPacket) {
            EntityMoveS2CPacket packet2 = (EntityMoveS2CPacket)packet;
            Entity entity = (Entity)TRACKED_ENTITIES.get(packet2.getEntityId());
            if (entity instanceof LivingEntity) {
               LivingEntity entity2 = (LivingEntity)entity;
               entity2.realServerPosX = entity2.realServerPosX + packet2.getPosX();
               entity2.realServerPosY = entity2.realServerPosY + packet2.getPosY();
               entity2.realServerPosZ = entity2.realServerPosZ + packet2.getPosZ();
               updateServerPosition(packet2, entity2);
            }
         }

         if (packet instanceof EntityTeleportS2CPacket) {
            EntityTeleportS2CPacket packet3 = (EntityTeleportS2CPacket)packet;
            Entity entity3 = (Entity)TRACKED_ENTITIES.get(packet3.getId());
            if (entity3 instanceof LivingEntity) {
               LivingEntity entity4 = (LivingEntity)entity3;
               entity4.realServerPosX = packet3.getX();
               entity4.realServerPosY = packet3.getY();
               entity4.realServerPosZ = packet3.getZ();
               updateServerPosition(packet3, entity4);
            }
         }

         if (packet instanceof EntityVelocityS2CPacket) {
            PacketUtils.runOnMainThreadImmediate(() -> {
               EntityVelocityS2CPacket packet4 = (EntityVelocityS2CPacket)packet;
               Entity entityByID = mc.world.getEntity(packet4.getId());
               if (entityByID instanceof LivingEntity) {
                  LivingEntity entity5 = (LivingEntity)entityByID;
                  entity5.lastMotionX = packet4.getVelocityX() / 8000.0;
                  entity5.lastMotionY = packet4.getVelocityY() / 8000.0;
                  entity5.lastMotionZ = packet4.getVelocityZ() / 8000.0;
               }
            });
         }
      }
   }

   private static void updateServerPosition(Packet packet, LivingEntity entity) {
      entity.trackedPosX = entity.predictedPosX;
      entity.trackedPosY = entity.predictedPosY;
      entity.trackedPosZ = entity.predictedPosZ;
      entity.predictedPosX = entity.realPosX;
      entity.predictedPosY = entity.realPosY;
      entity.predictedPosZ = entity.realPosZ;
      if (entity instanceof VillagerEntity) {
      }

      entity.realPosX = entity.realServerPosX / 32.0;
      entity.realPosY = entity.realServerPosY / 32.0;
      entity.realPosZ = entity.realServerPosZ / 32.0;
      PacketUtils.runOnMainThreadImmediate(() -> {
         Vec3d vec = (Vec3d)entity.packetPositionMap.put(packet, new Vec3d(entity.realPosX, entity.realPosY, entity.realPosZ));
      });
      entity.realPosRotationIncrements = 3;
   }
}
