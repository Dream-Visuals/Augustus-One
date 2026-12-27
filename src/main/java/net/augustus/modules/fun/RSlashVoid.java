package net.augustus.modules.fun;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.fun.helper.GridCoord2I;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98888256;

public class RSlashVoid extends Module implements TickListener, ClickListener, MoveInputListener {
   private final DoubleValue numberOfBlocksToReplace = new DoubleValue(this, "Number of blocks to replace", 1000.0, 0.0, 5000.0, 0);
   private final RandomizedRangeSettings clickDelay = new RandomizedRangeSettings(this, "ClickDelay", 1000.0, 2000.0, 0.0, 4000.0, 0).withoutNotInARow();
   private final BooleanValue teleport = new BooleanValue(this, "Teleport", true);
   private final RandomizedRangeSettings tpDelay;
   private final RandomizedRangeSettings walkingPointUpdateDelay;
   private final BooleanValue leftClick;
   private final BooleanValue rightClick;
   private final BooleanValue lookDown;
   private C_94584382 originPos;
   private C_94584382 walkTargetPos;
   private int replaceStep;
   private List<GridCoord2I> spiralCoords;
   private final TimeHelper teleportTimer;
   private final TimeHelper walkTargetTimer;
   private final TimeHelper clickTimer;

   public RSlashVoid() {
      super("RSlashVoid", "RSlashVoid", Color.black, Categorys.FUN);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "TPDelay", 3000.0, 4000.0, 0.0, 10000.0, 0).withoutNotInARow();
      BooleanValue teleport2 = this.teleport;
      this.tpDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> teleport2.getValue());
      this.walkingPointUpdateDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "WalkingPointUpdateDelay", 3000.0, 4000.0, 0.0, 10000.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isWalkingModeEnabled());
      this.leftClick = new BooleanValue(this, "LeftClick", true);
      this.rightClick = new BooleanValue(this, "RightClick", true);
      this.lookDown = new BooleanValue(this, "LookDown", true);
      this.originPos = null;
      this.walkTargetPos = null;
      this.replaceStep = 0;
      this.spiralCoords = new ArrayList();
      this.teleportTimer = new TimeHelper();
      this.walkTargetTimer = new TimeHelper();
      this.clickTimer = new TimeHelper();
   }

   @Override
   public void onEnable() {
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         this.sendChatMessage("How to grief r/place on gomme:");
         this.sendChatMessage("1. Get a coal block into your hotbar");
         this.sendChatMessage("2. Select the coal block");
         this.sendChatMessage("3. Enable autoplay to tab out and chill");
         this.originPos = mc.f_28396371.getInterpolatedPos(1.0F);
         this.spiralCoords = generateSpiralCoords((int)this.originPos.f_96140729, (int)this.originPos.f_88390642, (int)this.numberOfBlocksToReplace.getValue());
         this.replaceStep = 0;
      }

      this.walkTargetPos = null;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onEarlyTick() {
      if (!this.isInactiveOrMissingCoalBlock()) {
         if (this.lookDown.getValue()) {
            float f = 90.0F;
            ClientManagers.rotationController.requestPitch(f, -19, this);
         }

         if (this.replaceStep == 0 || !this.teleport.getValue()) {
            TimeHelper teleportTimer2 = this.teleportTimer;
            if (teleportTimer2.reached((long)this.tpDelay.getLastIntValue()) || !this.teleport.getValue()) {
               this.tpDelay.nextValue();
               this.teleportTimer.reset();

               for (GridCoord2I gridCoord2I : this.spiralCoords) {
                  if (!mc.f_26407825.getBlockState(gridCoord2I.x, mc.f_28396371.lastGroundY - 1.0, gridCoord2I.z).m_41958956().equals(C_53524147.f_45360289)) {
                     double d = gridCoord2I.x + 0.5;
                     double d2 = gridCoord2I.z + 0.5;
                     if (this.teleport.getValue()) {
                        double d3 = C_45510667.m_07556073(mc.f_28396371.f_78826675 - d, -5.0, 5.0);
                        double d4 = C_45510667.m_07556073(mc.f_28396371.f_97691941 - d2, -5.0, 5.0);
                        mc.f_28396371.m_70517412(mc.f_28396371.f_78826675 - d3, this.originPos.f_95060918 + 0.2, mc.f_28396371.f_97691941 - d4);
                     } else {
                        teleportTimer2 = this.walkTargetTimer;
                        if (teleportTimer2.reached((long)this.walkingPointUpdateDelay.getLastIntValue())) {
                           this.walkTargetPos = new C_94584382(d, mc.f_28396371.f_31030949, d2);
                           this.walkTargetTimer.reset();
                           this.walkingPointUpdateDelay.nextValue();
                        }

                        double xCoord = this.walkTargetPos.f_96140729;
                        double d5 = this.walkTargetPos.f_95060918 + mc.f_28396371.m_75246573();
                        double zCoord = this.walkTargetPos.f_88390642;
                        Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
                        float f2 = 30.0F;
                        float f3 = 20.0F;
                        float f4 = DefaultRandomGenerator.instance.nextFloat(f3, f2);
                        float f5 = 15.0F;
                        float f6 = 10.0F;
                        Rotation rotationsToPos = RotationUtil.getRotationsToPos(
                           xCoord, d5, zCoord, previousRotation, f4, DefaultRandomGenerator.instance.nextFloat(f6, f5), false
                        );
                        rotationsToPos = new Rotation(
                           rotationsToPos.yaw,
                           this.lookDown.getValue() && mc.f_28396371.getDistanceToVec(this.walkTargetPos) < 3.0 ? 90.0F : rotationsToPos.pitch
                        );
                        if (Math.abs(rotationsToPos.yaw - ClientManagers.rotationController.getPreviousRotation().yaw) > 2.0F
                           || Math.abs(rotationsToPos.pitch - ClientManagers.rotationController.getPreviousRotation().pitch) > 2.0F) {
                           float f10 = 1.0F;
                           float f11 = -1.0F;
                           rotationsToPos.yaw = rotationsToPos.yaw + DefaultRandomGenerator.instance.nextFloat(f11, f10);
                           float f12 = 1.0F;
                           float f13 = -1.0F;
                           rotationsToPos.pitch = rotationsToPos.pitch + DefaultRandomGenerator.instance.nextFloat(f13, f12);
                        }

                        float f14 = 20.0F;
                        float f15 = 10.0F;
                        Rotation rotation = new Rotation(
                           rotationsToPos.yaw,
                           RotationUtil.updatePitchWithGcd(
                              ClientManagers.rotationController.getPreviousRotation().pitch,
                              rotationsToPos.pitch,
                              DefaultRandomGenerator.instance.nextFloat(f15, f14)
                           )
                        );
                        rotationsToPos = RotationUtil.applyGcdFix(rotation, ClientManagers.rotationController.getPreviousRotation());
                        ClientManagers.rotationController.requestRotation(rotationsToPos, -20, this);
                     }

                     this.replaceStep = 1;
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      event.cancel();
      if (!this.isInactiveOrMissingCoalBlock()) {
         if (this.replaceStep == 1 && this.teleport.getValue()) {
            this.replaceStep = 2;
         } else if (this.clickTimer.reached((long)this.clickDelay.getLastIntValue())) {
            C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, this.originPos.f_95060918 - 0.7, mc.f_28396371.f_97691941);
            if (this.replaceStep < 2 && this.teleport.getValue()
               || mc.f_26407825.m_77852500(pos).m_41958956().equals(C_53524147.f_45360289)
               || this.lookDown.getValue() && !(ClientManagers.rotationController.getPreviousRotation().pitch > 80.0F)) {
               this.replaceStep++;
               if (this.replaceStep > 4) {
                  this.replaceStep = 0;
               }
            } else {
               this.clickDelay.nextValue();
               this.clickTimer.reset();
               if (this.leftClick.getValue()) {
                  mc.f_28396371.m_68509015();
                  if (mc.f_26407825.m_77852500(pos).m_41958956().m_80029306() != C_89604096.f_74758574) {
                     mc.f_17639899.m_60676490(pos, C_28786548.f_59813843);
                  }
               }

               if (this.rightClick.getValue()) {
                  if (mc.f_26407825.m_77852500(pos).m_41958956().m_80029306() == C_89604096.f_74758574) {
                     pos = pos.m_23145905();
                  }

                  if (mc.f_17639899
                     .m_10759796(
                        mc.f_28396371,
                        mc.f_26407825,
                        mc.f_28396371.m_01577449(),
                        pos,
                        C_28786548.f_59813843,
                        new C_94584382(pos.m_32364273() + 0.5, pos.m_62825721() + 0.5, pos.m_23514936() + 0.5)
                     )) {
                     mc.f_28396371.m_68509015();
                  }
               }

               this.replaceStep = 0;
            }
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (!this.isInactiveOrMissingCoalBlock() && !this.teleport.getValue() && this.walkTargetPos != null) {
         double distance = mc.f_28396371.m_65039111(this.walkTargetPos.f_96140729, this.walkTargetPos.f_95060918, this.walkTargetPos.f_88390642);
         if (distance > 0.2) {
            event.setMoveForward(1.0F);
            if (distance > 6.0) {
               event.setJump(true);
            }

            if (distance < 1.5) {
               event.setSneak(true);
            }
         } else {
            event.setSneak(true);
         }
      }
   }

   private boolean isInactiveOrMissingCoalBlock() {
      return this.originPos == null
         || this.spiralCoords == null
         || mc.f_70816363 != null
         || mc.f_28396371.m_01577449() == null
         || !mc.f_28396371.m_01577449().m_23235460().equals(C_98888256.m_06629599(173));
   }

   public static List generateSpiralCoords(int n, int n2, int n3) {
      ArrayList list = new ArrayList();
      int n4 = n;
      int n5 = n2;
      int n6 = 1;
      list.add(new GridCoord2I(n, n2));

      for (int i = 0; i < n3; i++) {
         for (int j = 0; j < n6 && i < n3 - 1; j++) {
            list.add(new GridCoord2I(n4, ++n5));
            i++;
         }

         for (int k = 0; k < n6 && i < n3 - 1; k++) {
            list.add(new GridCoord2I(++n4, n5));
            i++;
         }

         n6++;

         for (int m = 0; m < n6 && i < n3 - 1; m++) {
            list.add(new GridCoord2I(n4, --n5));
            i++;
         }

         for (int idx = 0; idx < n6 && i < n3 - 1; idx++) {
            list.add(new GridCoord2I(--n4, n5));
            i++;
         }

         n6++;
      }

      return list;
   }

   private boolean isWalkingModeEnabled() {
      return !this.teleport.getValue();
   }
}
