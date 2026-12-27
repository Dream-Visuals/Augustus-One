package net.augustus.modules.fun;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;

public class AutoJumpAndRun extends Module implements TickListener, MoveInputListener {
   public final StringValue mode = new StringValue(this, "Mode", "Gomme", new String[]{"Gomme"});
   private final TimeHelper timeHelper = new TimeHelper();
   private C_32594356 nextWoolBlock = null;
   private C_32594356 currentStandingBlock = null;
   private boolean wasAirborne;

   public AutoJumpAndRun() {
      super("AutoJumpAndRun", "AutoSpringenUndLaufen", new Color(119, 148, 61), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      this.timeHelper.reset();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onEarlyTick() {
      if (mc.f_28396371.f_47825615) {
         C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941);
         this.currentStandingBlock = mc.f_26407825.m_77852500(pos).m_41958956().m_80741346() ? pos : this.currentStandingBlock;
         if (this.currentStandingBlock == null) {
            return;
         }

         if (this.wasAirborne) {
            this.timeHelper.reset();
         }

         this.nextWoolBlock = this.findNearbyWoolBlock(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941));
         if (this.nextWoolBlock != null) {
            float f;
            if (this.timeHelper.reached(1000L)) {
               double d = this.nextWoolBlock.m_32364273() + 0.5;
               double d2 = this.nextWoolBlock.m_62825721() + 0.5;
               double d3 = this.nextWoolBlock.m_23514936() + 0.5;
               Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
               float f2 = 180.0F;
               f = RotationUtil.getRotationsToPos(d, d2, d3, previousRotation, 180.0F, f2, false).yaw;
            } else {
               double d4 = this.currentStandingBlock.m_32364273() + 0.5;
               double d5 = this.currentStandingBlock.m_62825721() + 0.5;
               double d6 = this.currentStandingBlock.m_23514936() + 0.5;
               Rotation previousRotation2 = ClientManagers.rotationController.getPreviousRotation();
               float f4 = 180.0F;
               f = RotationUtil.getRotationsToPos(d4, d5, d6, previousRotation2, 180.0F, f4, false).yaw;
            }

            ClientManagers.rotationController.requestYaw(f, 10, this);
         } else {
            ClientManagers.rotationController.requestYaw(ClientManagers.rotationController.getPreviousRotation().yaw, 10, this);
         }

         this.wasAirborne = false;
      } else {
         this.wasAirborne = true;
         ClientManagers.rotationController.requestYaw(ClientManagers.rotationController.getPreviousRotation().yaw, 10, this);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.isNotInGui() && mc.f_28396371 != null && this.nextWoolBlock != null && this.currentStandingBlock != null) {
         if (this.timeHelper.reached(2000L)) {
            C_81592558 block = mc.f_26407825
               .m_77852500(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 1.0, mc.f_28396371.f_97691941))
               .m_41958956();
            double d = 1.29;
            double d2 = 0.29;
            double posX = mc.f_28396371.f_78826675;
            double posZ = mc.f_28396371.f_97691941;
            posX += (mc.f_28396371.f_78826675 - mc.f_28396371.f_59999765) * 0.0;
            posZ += (mc.f_28396371.f_97691941 - mc.f_28396371.f_88346412) * 0.0;
            double d3 = this.currentStandingBlock.m_32364273() + d;
            double d4 = this.currentStandingBlock.m_32364273() - d2;
            double d5 = this.currentStandingBlock.m_23514936() + d;
            double d6 = this.currentStandingBlock.m_23514936() - d2;
            if (mc.f_28396371.m_65039111(this.nextWoolBlock.m_32364273(), this.nextWoolBlock.m_62825721(), this.nextWoolBlock.m_23514936()) > 2.6) {
               if (posX > d3 || posX < d4 || posZ > d5 || posZ < d6) {
                  event.setJump(true);
               }
            } else if (!block.m_80741346()) {
               event.setJump(true);
            }

            event.setMoveForward(1.0F);

            for (int i = 1; i < 4; i++) {
               C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - i, mc.f_28396371.f_97691941);
               if (BlockUtil.isSolidBlock(pos) && pos.equalsPos(this.nextWoolBlock)) {
                  event.setMoveForward(-1.0F);
                  if (mc.f_28396371.f_47825615) {
                     event.setSneak(true);
                  }
               }
            }
         } else if (!this.timeHelper.reached(1000L)) {
            event.setMoveForward(1.0F);
            event.setSneak(true);
         }
      }
   }

   private C_32594356 findNearbyWoolBlock(C_32594356 pos) {
      for (int i = -6; i <= 6; i++) {
         for (int j = 0; j <= 1; j++) {
            for (int k = -6; k <= 6; k++) {
               int n = pos.m_32364273() + i;
               int n2 = pos.m_62825721() + j;
               int n3 = pos.m_23514936() + k;
               if (BlockUtil.isSolidBlock(n, n2, n3)) {
                  C_81592558 block = mc.f_26407825.getBlockState2(n, n2, n3).m_41958956();
                  C_81592558 block2 = mc.f_26407825.getBlockState2(n, n2 + 1, n3).m_41958956();
                  if (block.equals(C_53524147.f_06064716) && !block2.m_80741346()) {
                     return pos.m_78204897(i, j, k);
                  }
               }
            }
         }
      }

      return null;
   }
}
