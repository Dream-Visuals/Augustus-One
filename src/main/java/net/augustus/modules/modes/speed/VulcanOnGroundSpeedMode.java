package net.augustus.modules.modes.speed;

import net.augustus.Augustus;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.math.Vec2d;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_82850287;

public class VulcanOnGroundSpeedMode extends SpeedMode {
   private boolean spoofingAirGround = false;

   public VulcanOnGroundSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.f_28396371.f_47825615
         && !(mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 1.0, mc.f_28396371.f_97691941).m_41958956().f_87235200 > 0.601)
         && mc.f_28396371.f_51635995 <= 0
         && !mc.f_28396371.f_92990329.f_92317429) {
         float rawMoveStrafe = mc.f_28396371.f_92990329.rawMoveStrafe;
         float rawMoveForward = mc.f_28396371.f_92990329.rawMoveForward;
         double[] doubles = MoveUtil.calculateMotion(1.0, rawMoveStrafe, rawMoveForward, Augustus.getInstance().getYawPitchHelper().realYaw);
         Vec2d vec2d = new Vec2d(doubles[0], doubles[1]);
         if (vec2d.length() != 0.0) {
            vec2d = vec2d.normalize();
            double d = 0.0;
            if (mc.f_28396371.m_71815087(C_26934808.f_83121517) != null) {
               d = 4.0;
            }

            double d2 = 0.2975 + d * 0.075F + (mc.f_28396371.m_62786131(C_82850287.f_78205111).m_00130811() - 0.2F) * 3.5;
            if (d2 < 0.2975) {
               d2 = 0.2975 + d * 0.075F;
            }

            if (mc.f_28396371.f_41909716 % 2 == 0) {
               vec2d = vec2d.scale(d2 + 0.323);
            } else {
               vec2d = vec2d.scale(d2);
            }

            event.setX(vec2d.x);
            event.setZ(vec2d.y);
         }
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C_20099658
         && mc.f_28396371.f_47825615
         && (mc.f_28396371.f_92990329.rawMoveStrafe != 0.0F || mc.f_28396371.f_92990329.rawMoveForward != 0.0F)) {
         if (mc.f_28396371.f_51635995 > 0) {
            return;
         }

         if (mc.f_28396371.f_92990329.f_92317429) {
            return;
         }

         C_20099658 packet = (C_20099658)event.getPacket();
         if (packet.m_73525502() % 0.015625 == 0.0) {
            if (mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 1.0, mc.f_28396371.f_97691941).m_41958956().f_87235200 > 0.601
               )
             {
               return;
            }

            packet.setPositionY(packet.m_73525502() + 1.0E-4);
            if (mc.f_28396371.f_41909716 % 2 == 0) {
               packet.setOnGround(false);
               this.spoofingAirGround = true;
            } else {
               this.spoofingAirGround = false;
            }
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.spoofingAirGround) {
         event.setJump(false);
      }
   }
}
