package net.augustus.modules.player;

import fr.augustusfabric.added.DirectionStatics;
import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoExtinguish extends Module implements TickListener, ClickListener, SilentSlotListener, LoadWorldListener, MoveInputListener {
   private final RandomizedRangeSettings verticalSpeed = new RandomizedRangeSettings(this, "Vertical Speed", 15.0, 30.0, 0.0, 180.0, 0);
   private final BooleanValue randomizeYaw = new BooleanValue(this, "RandomizeYaw", true);
   private final BooleanValue notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", false);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private int bucketHotbarSlot = -1;
   private int previousBucketHotbarSlot = -1;
   private C_94584382 waterTargetPos = null;
   private C_32594356 placedWaterBlockPos = null;
   private int ticksSinceWaterPlaced = 0;

   public AutoExtinguish() {
      super("AutoExtinguish", "AutomatischesLöschen", new Color(252, 152, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.bucketHotbarSlot = -1;
      this.previousBucketHotbarSlot = -1;
      this.waterTargetPos = null;
      this.placedWaterBlockPos = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onClick(EventClick event) {
      if (this.canOperate()) {
         this.ticksSinceWaterPlaced++;
         if (this.bucketHotbarSlot >= 0 && this.previousBucketHotbarSlot >= 0 && this.bucketHotbarSlot == mc.f_28396371.f_29439708.f_13682807) {
            if (ClientManagers.rotationController.getPreviousRotation().pitch > 88.0F && this.waterTargetPos == null && this.isBurningWithoutProtection()) {
               event.addRightClicks(1);
               event.setRightClickAction(() -> this.placeWaterAndRecordTarget());
               return;
            }

            if (this.waterTargetPos != null) {
               C_94584382 vec = this.findNearbyWaterSourcePos((int)mc.f_28396371.lastGroundY);
               if (vec == null && this.ticksSinceWaterPlaced > 2) {
                  this.waterTargetPos = null;
                  return;
               }

               if (vec != null) {
                  this.waterTargetPos = vec;
               }

               if (this.waterTargetPos != null
                  && this.ticksSinceWaterPlaced > 0
                  && !this.isBurningWithoutProtection()
                  && mc.f_81460813 != null
                  && mc.previousObjectMouseOver != null
                  && mc.f_81460813.f_92820457 == C_25850426.f_13890456
                  && mc.previousObjectMouseOver.f_92820457 == C_25850426.f_13890456
                  && this.placedWaterBlockPos != null) {
                  C_32594356 pos = new C_32594356(this.waterTargetPos.f_96140729, this.waterTargetPos.f_95060918, this.waterTargetPos.f_88390642);
                  if (pos.equalsPos(mc.f_81460813.m_76126067()) && pos.equalsPos(mc.previousObjectMouseOver.m_76126067())) {
                     event.addRightClicks(1);
                     this.waterTargetPos = null;
                     this.ticksSinceWaterPlaced = 0;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.canOperate()) {
         this.previousBucketHotbarSlot = this.bucketHotbarSlot;
         if (this.isBurningWithoutProtection() || this.waterTargetPos != null) {
            this.bucketHotbarSlot = this.findBucketHotbarSlot();
            if (this.bucketHotbarSlot >= 0) {
               SilentSlotManager.requestSlot(this, -2, this.bucketHotbarSlot, this.silentSlotSwitching.getValue());
            }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.canOperate() && (this.isBurningWithoutProtection() || this.waterTargetPos != null) && this.bucketHotbarSlot >= 0) {
         if (this.waterTargetPos == null) {
            float f = RotationUtil.updatePitchWithGcd(
               ClientManagers.rotationController.getPreviousRotation().pitch, 90.0F, (float)this.verticalSpeed.nextValue()
            );
            if (f != ClientManagers.rotationController.getPreviousRotation().pitch) {
               Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
               previousRotation.pitch = f;
               if (this.randomizeYaw.getValue() && f < 88.0F) {
                  float f2 = 2.0F;
                  float f3 = -2.0F;
                  previousRotation.yaw = previousRotation.yaw + DefaultRandomGenerator.instance.nextFloat(f3, f2);
               }

               previousRotation = RotationUtil.applyGcdFix(previousRotation, ClientManagers.rotationController.getPreviousRotation());
               ClientManagers.rotationController.requestRotation(previousRotation, -2, this);
            }
         } else {
            Rotation rotationsToPos = RotationUtil.getRotationsToPos(
               this.waterTargetPos.f_96140729,
               this.waterTargetPos.f_95060918,
               this.waterTargetPos.f_88390642,
               ClientManagers.rotationController.getPreviousRotation(),
               (float)this.verticalSpeed.nextValue(),
               (float)this.verticalSpeed.nextValue(),
               true
            );
            rotationsToPos = RotationUtil.applyGcdFix(rotationsToPos, ClientManagers.rotationController.getPreviousRotation());
            ClientManagers.rotationController.requestRotation(rotationsToPos, -2, this);
         }
      }
   }

   private boolean canOperate() {
      return mc.isNotInGui()
         && (!this.notWhileKillAura.getValue() || !ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null);
   }

   private boolean isBurningWithoutProtection() {
      return mc.f_28396371 != null
         && mc.f_28396371.m_52552341()
         && !ClientManagers.moduleManager.scaffold.isToggled()
         && !mc.f_28396371.m_27258118(C_26934808.f_74852733);
   }

   private int findBucketHotbarSlot() {
      for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null
            && (this.waterTargetPos == null ? stack.m_23235460().equals(C_97448347.f_13410684) : stack.m_23235460().equals(C_97448347.f_11951439))) {
            return i - 36;
         }
      }

      return -1;
   }

   private C_94584382 getBlockFaceCenter(int n, int n2, int n3, C_28786548 facing) {
      return new C_94584382(
         n + (facing.m_48689500() == 0 ? 0.5 : facing.m_48689500()),
         n2 + (facing.m_29389506() == 0 ? 0.5 : facing.m_29389506()),
         n3 + (facing.m_22521050() == 0 ? 0.5 : facing.m_22521050())
      );
   }

   private C_94584382 getBlockFaceCenterFromPos(C_32594356 pos, C_28786548 facing) {
      int x = pos.m_32364273();
      int z = pos.m_23514936();
      return this.getBlockFaceCenter(x, pos.m_62825721(), z, facing);
   }

   private C_94584382 getHitFaceCenter(C_24654288 hit) {
      C_28786548 sideHit = hit.f_72698539;
      return this.getBlockFaceCenterFromPos(hit.m_76126067(), sideHit);
   }

   private C_94584382 findNearbyWaterSourcePos(int n) {
      for (int i = -10; i <= 10; i++) {
         for (int j = -10; j <= 10; j++) {
            C_15815210 blockState2 = mc.f_26407825
               .getBlockState2(C_45510667.m_80489169(mc.f_28396371.f_78826675 + i), n, C_45510667.m_80489169(mc.f_28396371.f_97691941 + j));
            C_81592558 block = blockState2.m_41958956();
            if (block instanceof C_13709197 && (Integer)blockState2.m_55588988(C_13709197.f_64120905) == 0 && block.m_80029306() == C_89604096.f_99458234) {
               return this.findAdjacentSolidFace(C_45510667.m_80489169(mc.f_28396371.f_78826675 + i), n, C_45510667.m_80489169(mc.f_28396371.f_97691941 + j));
            }
         }
      }

      return null;
   }

   private C_94584382 findAdjacentSolidFace(int n, int n2, int n3) {
      for (C_28786548 facing : DirectionStatics.getValues()) {
         if (mc.f_26407825.getBlockState2(n + facing.m_48689500(), n2 + facing.m_29389506(), n3 + facing.m_22521050()).m_41958956().m_80029306()
            != C_89604096.f_74758574) {
            return this.getBlockFaceCenter(n, n2, n3, facing);
         }
      }

      return null;
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.bucketHotbarSlot = -1;
      this.previousBucketHotbarSlot = -1;
      this.waterTargetPos = null;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (ClientManagers.rotationController.isOwnedBy(this)) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   private void placeWaterAndRecordTarget() {
      if (mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         && mc.previousObjectMouseOver != null
         && mc.previousObjectMouseOver.f_92820457 == C_25850426.f_13890456
         && mc.f_81460813.m_76126067().equalsPos(mc.previousObjectMouseOver.m_76126067())) {
         mc.m_61857590();
         this.waterTargetPos = this.getHitFaceCenter(mc.f_81460813);
         this.placedWaterBlockPos = mc.f_81460813.m_76126067();
         this.ticksSinceWaterPlaced = 0;
      }
   }
}
