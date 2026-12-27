package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.BlockPlaceStage;
import net.augustus.events.EventBlockBreak;
import net.augustus.events.EventBlockPlace;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.BlockBreakListener;
import net.augustus.events.listeners.BlockPlaceListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.NoClipListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class Phase extends Module implements NoClipListener, MoveInputListener, MoveEntityListener, TickListener, BlockBreakListener, BlockPlaceListener {
   private final SettingGroup horizontal = new SettingGroup(this, "Horizontal");
   private final BooleanValue customizeHorizontalMovespeedInBlocks = new BooleanValue(this, "Customize horizontal Movespeed in blocks", false, this.horizontal);
   private final BooleanValue useSneakMotionInBlocks;
   private final DoubleValue movespeedInBlocks;
   private final SettingGroup vertical;
   private final BooleanValue fallIfNoBlockIsUnderPlayer;
   private final BooleanValue upAndDown;
   private final DoubleValue upwardsSteps;
   private final DoubleValue upwardsTickDelay;
   private final DoubleValue downwardsSteps;
   private final DoubleValue downwardsTickDelay;
   private final BooleanValue clipDownByBreaking;
   private final DoubleValue packetCount;
   private int verticalStepTicks;
   private float cachedYaw;
   private boolean insideBlock;
   private boolean clippedByBreaking;

   public Phase() {
      super("Phase", "DurchWändeGehen", new Color(45, 196, 148), Categorys.PLAYER);
      BooleanValue booleanValue = new BooleanValue(this, "Use sneak motion in blocks", false, this.horizontal);
      BooleanValue booleanValue2 = this.customizeHorizontalMovespeedInBlocks;
      BooleanValue booleanValue3 = booleanValue2;
      this.useSneakMotionInBlocks = (BooleanValue)booleanValue.withVisibility(() -> booleanValue3.getValue());
      this.movespeedInBlocks = new DoubleValue(this, "Movespeed in blocks", 0.1, 1.0E-4, 1.0, 4, this.horizontal)
         .visibleWhen(() -> this.isMovespeedInBlocksVisible());
      this.vertical = new SettingGroup(this, "Vertical");
      this.fallIfNoBlockIsUnderPlayer = new BooleanValue(this, "Fall if no block is under player", false, this.vertical);
      this.upAndDown = new BooleanValue(this, "UpAndDown", true, this.vertical);
      DoubleValue upwardsStepsSetting = new DoubleValue(this, "UpwardsSteps", 1.0, 0.0, 2.0, 2, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue4 = booleanValue2;
      this.upwardsSteps = upwardsStepsSetting.visibleWhen(() -> booleanValue4.getValue());
      DoubleValue upwardsTickDelaySetting = new DoubleValue(this, "UpwardsTickDelay", 5.0, 0.0, 20.0, 0, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue5 = booleanValue2;
      this.upwardsTickDelay = upwardsTickDelaySetting.visibleWhen(() -> booleanValue5.getValue());
      DoubleValue downwardsStepsSetting = new DoubleValue(this, "DownwardsSteps", 1.0, 0.0, 2.0, 2, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue6 = booleanValue2;
      this.downwardsSteps = downwardsStepsSetting.visibleWhen(() -> booleanValue6.getValue());
      DoubleValue downwardsTickDelaySetting = new DoubleValue(this, "DownwardsTickDelay", 5.0, 0.0, 20.0, 0, this.vertical);
      final BooleanValue upAndDown2 = this.upAndDown;
      this.downwardsTickDelay = downwardsTickDelaySetting.visibleWhen(() -> upAndDown2.getValue());
      this.clipDownByBreaking = new BooleanValue(this, "Clip down by breaking", false, this.vertical);
      DoubleValue packetCountSetting = new DoubleValue(this, "Packet count", 1.0, 1.0, 10.0, 0, this.vertical);
      final BooleanValue clipDownByBreaking2 = this.clipDownByBreaking;
      this.packetCount = packetCountSetting.visibleWhen(() -> clipDownByBreaking2.getValue());
      this.verticalStepTicks = 0;
      this.cachedYaw = 0.0F;
      this.clippedByBreaking = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.f_17639899.m_01999747() == C_36868821.f_11460060) {
         mc.f_28396371.f_77844715.f_90521408 = false;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(27);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(59);
      this.toggleEventSubscription(60);
   }

   @Override
   public void onNoClip() {
      this.insideBlock = this.isInsideBlock(mc.f_28396371.m_41837471());
      if (this.insideBlock) {
         if (this.fallIfNoBlockIsUnderPlayer.getValue() && !this.hasBlockUnderPlayer()) {
            return;
         }

         mc.f_28396371.f_95719371 = true;
         mc.f_28396371.f_35148123 = 0.0;
         mc.f_28396371.f_47825615 = true;
      }
   }

   private boolean hasBlockUnderPlayer() {
      C_82690114 entityBoundingBox = mc.f_28396371.m_41837471();
      entityBoundingBox = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167 - 0.078,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );

      for (C_82690114 box : mc.f_26407825.getCollidingBoundingBoxesCapped(mc.f_28396371, entityBoundingBox)) {
         if (box.f_98553650 <= mc.f_28396371.f_31030949 && box.m_39770760(entityBoundingBox)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onEarlyTick() {
      this.clippedByBreaking = false;
      if (this.clipDownByBreaking.getValue()) {
         mc.f_28396371.f_77844715.f_90521408 = true;
         if (mc.f_17639899.f_02920086) {
            C_24654288 objectMouseOver = mc.f_81460813;
            C_32594356 blockPos = objectMouseOver.m_76126067();
            if (objectMouseOver.f_92820457 == C_25850426.f_13890456
               && Math.abs(blockPos.m_62825721() - mc.f_28396371.f_31030949) < 2.0
               && !mc.f_26407825.getBlockState2(blockPos.m_32364273(), blockPos.m_62825721() + 1, blockPos.m_23514936()).m_41958956().hasCollisionBox()) {
               C_57778754 thePlayer = mc.f_28396371;
               thePlayer.f_92520382.m_43500316(new C_98608386(C_61305662.f_86491769, objectMouseOver.m_76126067(), objectMouseOver.f_72698539));

               for (int i = 0; i < this.packetCount.getValue(); i++) {
                  thePlayer.f_92520382.m_43500316(new C_80598010(thePlayer.f_78826675, thePlayer.f_31030949, thePlayer.f_97691941, true));
               }

               this.clippedByBreaking = true;
               mc.f_17639899.setCurBlockDamageMP(1.0E-4F);
            }
         }
      }
   }

   private boolean isInsideBlock(C_82690114 box) {
      for (C_82690114 box2 : mc.f_26407825.getCollidingBoundingBoxesCapped(mc.f_28396371, mc.f_28396371.m_41837471())) {
         if (box2.m_39770760(box)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      this.verticalStepTicks++;
      if (!this.insideBlock || !this.upAndDown.getValue()) {
         this.verticalStepTicks = 0;
      } else if (event.isJump()) {
         if (this.verticalStepTicks > this.upwardsTickDelay.getValue()) {
            mc.f_28396371.f_35148123 = this.upwardsSteps.getValue();
            this.verticalStepTicks = 0;
         }
      } else if (event.isSneak()) {
         if (this.verticalStepTicks > this.downwardsTickDelay.getValue()) {
            mc.f_28396371.f_35148123 = -this.downwardsSteps.getValue();
            this.verticalStepTicks = 0;
         }
      } else {
         this.verticalStepTicks = 0;
      }

      if (this.insideBlock) {
         if (event.isSneak() && this.upAndDown.getValue()) {
            event.setSneak(false);
         }

         if (this.useSneakMotionInBlocks.getValue()) {
            event.setSneak(true);
         }

         if (event.isJump()) {
            event.setJump(false);
         }
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (mc.f_28396371.f_95719371 && this.customizeHorizontalMovespeedInBlocks.getValue() && !this.useSneakMotionInBlocks.getValue()) {
         MoveUtil.setMotionWithOffsetAndSprint(this.movespeedInBlocks.getValue(), 0.0, mc.f_28396371.f_80130373, false);
         event.setX(mc.f_28396371.f_24826402);
         event.setZ(mc.f_28396371.f_21201587);
      }
   }

   @Override
   public void onBlockBreak(EventBlockBreak event) {
      if (this.clippedByBreaking || mc.f_17639899.m_01999747() == C_36868821.f_11460060) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onPreBlockPlace(EventBlockPlace event) {
      if (event.getStage() == BlockPlaceStage.PRE && mc.f_28396371.f_77844715.f_90521408 && mc.f_17639899.m_01999747() == C_36868821.f_11460060) {
         C_15815210 blockState = mc.f_26407825.m_77852500(mc.f_81460813.m_76126067());
         if (blockState.m_41958956() != C_53524147.f_78884827
            && (!(blockState.m_41958956() instanceof C_23969718) || blockState.m_41958956() == C_53524147.f_71446375)) {
            event.setCancelled(true);
         }
      }
   }

   private boolean isMovespeedInBlocksVisible() {
      return this.customizeHorizontalMovespeedInBlocks.getValue() && !this.useSneakMotionInBlocks.getValue();
   }
}
