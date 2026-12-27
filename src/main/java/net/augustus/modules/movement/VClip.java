package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_10672040;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_32290952;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_55673389;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_67629120;
import net.minecraft.unmapped.C_67691656;
import net.minecraft.unmapped.C_69835601;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_89915781;
import net.minecraft.unmapped.C_97987537;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_69835601.C_91868603;

public class VClip extends Module implements TickListener, PacketListener {
   public final DoubleValue distance = new DoubleValue(this, "Distance", -6.0, -10.0, 10.0, 2).visibleWhen(() -> isManualDistanceVisible());
   public final BooleanValue smartDistance = new BooleanValue(this, "SmartDistance", true);
   public final DoubleValue maxSmartDistance;
   public final DoubleValue distanceToHeadBlock;
   public final BooleanValue intave;
   private boolean intaveClipping;
   private int intavePacketPhase;
   private int intaveClipTicks;
   private boolean receivedInitialSetback;

   public VClip() {
      super("VClip", "VKlammer", new Color(63, 255, 0, 255), Categorys.MOVEMENT);
      DoubleValue maxSmartDistanceSetting = new DoubleValue(this, "MaxSmartDistance", -9.9, -10.0, -1.0, 2);
      final BooleanValue smartDistance2 = this.smartDistance;
      this.maxSmartDistance = maxSmartDistanceSetting.visibleWhen(() -> smartDistance2.getValue());
      DoubleValue distanceToHeadBlockSetting = new DoubleValue(this, "DistanceToHeadBlock", 0.1, 0.0, 1.0, 2);
      final BooleanValue smartDistance3 = this.smartDistance;
      this.distanceToHeadBlock = distanceToHeadBlockSetting.visibleWhen(() -> smartDistance3.getValue());
      this.intave = new BooleanValue(this, "Intave", false);
      this.intaveClipping = false;
      this.intavePacketPhase = 0;
      this.intaveClipTicks = 0;
      this.receivedInitialSetback = false;
   }

   @Override
   public void onEnable() {
      if (!this.intaveClipping) {
         if (this.intave.getValue()) {
            this.startIntaveClip();
         } else {
            this.performDirectVClip();
            this.toggle();
         }
      }
   }

   @Override
   public void onDisable() {
      this.intaveClipping = false;
      this.receivedInitialSetback = false;
      this.intavePacketPhase = 0;
      this.intaveClipTicks = 0;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
   }

   private void performDirectVClip() {
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         if (!this.smartDistance.getValue()) {
            mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + this.distance.getValue(), mc.f_28396371.f_97691941);
         } else {
            double d = 0.0;

            for (int i = 1; i < 10; i++) {
               C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - i, mc.f_28396371.f_97691941);
               if (BlockUtil.isSolidBlock(pos)) {
                  double d2 = mc.f_26407825.m_77852500(pos).m_41958956().m_34246495() + pos.m_62825721();
                  d = Math.abs(mc.f_28396371.f_31030949 - d2);
                  break;
               }
            }

            double value = this.maxSmartDistance.getValue();

            for (int j = (int)(-1.0 - d); j >= Math.min(value, -1.0); j--) {
               C_32594356 pos2 = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + j, mc.f_28396371.f_97691941);
               if (!BlockUtil.hasCollisionBox(pos2) && !BlockUtil.hasCollisionBox(pos2.m_61542932())) {
                  double d3 = j + 0.2 - d % 1.0 - Math.max(this.distanceToHeadBlock.getValue(), 0.0);
                  if (!(d3 < Math.min(value, -1.0))) {
                     mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + d3, mc.f_28396371.f_97691941);
                     return;
                  }
               }
            }

            this.sendChatMessage("No vclip possible");
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.intaveClipping) {
         this.intaveClipTicks++;
         if (this.intaveClipTicks == 1) {
            this.sendChatMessage("Started clipping");
         }

         if (this.intaveClipTicks >= 130) {
            this.sendChatMessage("Stop clipping");
            this.toggle();
         } else {
            for (int i = 0; i < 9; i++) {
               this.intavePacketPhase++;
               if (this.intavePacketPhase == 1) {
                  C_57778754 thePlayer = mc.f_28396371;

                  for (int j = 0; j < 9; j++) {
                     mc.f_28396371.f_92520382.m_43500316(new C_80598010(thePlayer.f_78826675, thePlayer.f_31030949 + j + 15.0, thePlayer.f_97691941, true));
                  }
               } else if (this.intavePacketPhase == 2) {
                  mc.f_28396371
                     .f_92520382
                     .m_43500316(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 15.0, mc.f_28396371.f_97691941, true));
               } else if (this.intavePacketPhase >= 3) {
                  this.intavePacketPhase = 0;
               }
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.intaveClipping && event.getPacket() instanceof C_24866764) {
         if (((C_24866764)event.getPacket()).m_74552989() > mc.f_28396371.f_31030949 + 0.5) {
            this.sendChatMessage("Toggle at " + this.intaveClipTicks);
            this.toggle();
         }

         if (this.receivedInitialSetback) {
            event.cancel();
            return;
         }

         this.receivedInitialSetback = true;
      }
   }

   private void startIntaveClip() {
      if (!this.intaveClipping) {
         if (this.hasNearbyClipBlock()) {
            this.intaveClipping = true;
            this.intavePacketPhase = 0;
         } else {
            this.sendChatMessage("Invalid clip position");
            this.toggle();
         }
      }
   }

   private boolean hasNearbyClipBlock() {
      C_57778754 thePlayer = mc.f_28396371;

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
               int n = C_45510667.m_80489169(thePlayer.f_78826675 + i);
               int n2 = C_45510667.m_80489169(thePlayer.f_31030949 + j);
               int n3 = C_45510667.m_80489169(thePlayer.f_97691941 + k);
               C_15815210 blockState2 = mc.f_26407825.getBlockState2(n, n2, n3);
               C_81592558 block = blockState2.m_41958956();
               if (block instanceof C_10672040
                  || block instanceof C_89914243
                  || block instanceof C_97987537
                  || block instanceof C_23969718
                  || block instanceof C_22534799
                  || block instanceof C_67691656
                  || block instanceof C_67629120
                  || block instanceof C_55673389
                  || block instanceof C_89915781
                  || block instanceof C_32290952
                  || this.isClosedBottomTrapdoor(blockState2)
                  || block.m_80029306() == C_89604096.f_99458234) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean isClosedBottomTrapdoor(C_15815210 state) {
      return state.m_41958956() instanceof C_69835601
         && !(Boolean)state.m_55588988(C_69835601.f_25653593)
         && state.m_55588988(C_69835601.f_84415692) == C_91868603.f_93586039;
   }

   private static boolean isManualDistanceVisible() {
      return !ClientManagers.moduleManager.vClip.smartDistance.getValue();
   }
}
