package net.augustus.modules.world;

import net.augustus.events.EventClick;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.utils.ActionRateAccumulator;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.RayCastUtil;
import net.augustus.utils.rotation.Rotation;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class BridgeClickController implements MC {
   private int postEdgePauseTicks;
   private final ActionRateAccumulator cpsAccumulator;
   private final BooleanValue alwaysPlaceWhenPossible;
   private final RandomizedRangeSettings dcpsSetting;
   private int remainingPostEdgeTicks;
   public int pendingClicks;
   private boolean clickDelayed;
   private boolean wasOnFullBlock;
   private final ActionRateAccumulator dcpsAccumulator;
   private final int maxClicksPerTick = 20;
   private int preEdgePredictTicks;
   private final BooleanValue delayClick;
   private final RandomizedRangeSettings cpsSetting;
   private final StringValue dcpsMode;
   private final BooleanValue oneClick;

   public boolean shouldClickAtEdge() {
      boolean isFullBlock = mc.world.getBlockState(mc.player.x, mc.player.y - 0.5, mc.player.z).getBlock().isOpaque();
      if (isFullBlock && !this.wasOnFullBlock) {
         this.preEdgePredictTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
         this.postEdgePauseTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
      }

      if (!isFullBlock && this.wasOnFullBlock) {
         this.remainingPostEdgeTicks = this.postEdgePauseTicks;
      }

      boolean flag = (this.preEdgePredictTicks >= 0 || !this.wasOnFullBlock) && !isFullBlock;
      this.wasOnFullBlock = isFullBlock;
      double[] doubles = PlayerUtil.predictPlayerPosition(this.preEdgePredictTicks - 1, mc.player);
      if (isFullBlock && !mc.world.getBlockState(doubles[0], mc.player.y - 1.0, doubles[2]).getBlock().isOpaque()) {
         flag = true;
      }

      if (isFullBlock && this.remainingPostEdgeTicks > 0) {
         flag = true;
         this.remainingPostEdgeTicks--;
      }

      return flag;
   }

   public void handleBlockClick(HitResult hit, EventClick event, ScaffoldPlaceCondition scaffoldPlaceCondition, boolean flag) {
      if (hit != null && hit.type == Type.BLOCK && !mc.player.hasItemInUse()) {
         boolean flag2 = false;
         if (this.delayClick.getValue()) {
            double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
            HitResult hit2 = RayCastUtil.rayCastFromPosition(1.0F, new Vec3d(doubles[0], doubles[1], doubles[2]), new Rotation(mc.player.yaw, mc.player.pitch));
            if (hit2 != null && hit2.getPos() != null && !mc.player.isSneaking() && hit2.getPos().equalsPos(hit.getPos()) && hit2.face == hit.face) {
               ItemStack currentEquippedItem = mc.player.getItemInHand();
               BlockPos blockPos = hit2.getPos();
               Vec3d hitVec = hit2.facePos;
               flag2 = PlayerUtil.canPlaceBlockAt(currentEquippedItem, blockPos, hit2.face, hitVec);
            }
         }

         ItemStack currentEquippedItem2 = mc.player.getItemInHand();
         BlockPos blockPos2 = hit.getPos();
         Vec3d hitVec2 = hit.facePos;
         boolean canPlaceBlockAt = PlayerUtil.canPlaceBlockAt(currentEquippedItem2, blockPos2, hit.face, hitVec2);
         boolean flag4 = false;
         if (flag2 && canPlaceBlockAt && !this.clickDelayed && this.delayClick.getValue()) {
            flag4 = true;
            this.clickDelayed = true;
         } else {
            this.clickDelayed = false;
         }

         if (!flag4) {
            boolean flag5 = this.dcpsMode.getSelectedValue().equals("Internal");
            if (!flag5) {
               this.pendingClicks = 0;
            }

            this.pendingClicks = this.pendingClicks + this.cpsAccumulator.accumulate(this.cpsSetting.getLastIntValue());
            if (this.oneClick.getValue()) {
               this.pendingClicks = 0;
            }

            int n;
            if (flag5) {
               n = DefaultRandomGenerator.instance.nextInt(-1, 0);
            } else {
               n = 0;
            }

            int n2 = n;
            boolean flag6 = false;
            boolean flag7 = false;

            for (int i = 0; i < 20 && this.pendingClicks + n2 > 0; i++) {
               scaffoldPlaceCondition.tryPlace();
               flag7 = true;
               flag6 = true;
               canPlaceBlockAt = false;
               this.pendingClicks--;
            }

            if (!this.oneClick.getValue()) {
               if (this.alwaysPlaceWhenPossible.getValue() && canPlaceBlockAt) {
                  event.setAllowMultiRightClick(scaffoldPlaceCondition.tryPlace());
                  flag6 = true;
               }
            } else if (canPlaceBlockAt) {
               event.setAllowMultiRightClick(scaffoldPlaceCondition.tryPlace());
               flag6 = true;
            }

            if (flag6 && !flag5) {
               int n3 = this.dcpsAccumulator.accumulate(this.dcpsSetting.getLastIntValue());

               for (int j = 0; j < 20 && n3 > 0; j++) {
                  scaffoldPlaceCondition.tryPlace();
                  n3--;
               }
            }

            if (!flag6 && flag) {
               currentEquippedItem2 = mc.player.getItemInHand();
               blockPos2 = hit.getPos();
               Vec3d hitVec3 = hit.facePos;
               if (PlayerUtil.canPlaceBlockAt(currentEquippedItem2, blockPos2, hit.face, hitVec3)) {
                  scaffoldPlaceCondition.tryPlace();
               }
            }

            if (flag7) {
               this.cpsSetting.nextValue();
               this.dcpsSetting.nextValue();
            }
         }
      }
   }

   public BridgeClickController(
      RandomizedRangeSettings randomizedRangeSettings,
      StringValue booleansSetting,
      RandomizedRangeSettings randomizedRangeSettings2,
      BooleanValue booleanValue,
      BooleanValue booleanValue2,
      BooleanValue booleanValue3
   ) {
      this.cpsAccumulator = new ActionRateAccumulator(20, 0.0);
      this.dcpsAccumulator = new ActionRateAccumulator(20, 0.0);
      this.remainingPostEdgeTicks = 0;
      this.preEdgePredictTicks = DefaultRandomGenerator.instance.nextInt(0, 2);
      this.postEdgePauseTicks = DefaultRandomGenerator.instance.nextInt(0, 2);
      this.clickDelayed = false;
      this.pendingClicks = 0;
      this.cpsSetting = randomizedRangeSettings;
      this.dcpsMode = booleansSetting;
      this.dcpsSetting = randomizedRangeSettings2;
      this.alwaysPlaceWhenPossible = booleanValue;
      this.delayClick = booleanValue3;
      this.oneClick = booleanValue2;
      this.cpsSetting.nextValue();
      this.dcpsSetting.nextValue();
   }

   public void handleBlockClick(HitResult hit, EventClick event, ScaffoldPlaceCondition scaffoldPlaceCondition) {
      this.handleBlockClick(hit, event, scaffoldPlaceCondition, false);
   }

   public void handleDefaultBlockClick(HitResult hit, EventClick event, boolean flag) {
      ScaffoldPlaceCondition scaffoldPlaceCondition = () -> {
         event.addRightClicks(1);
         return true;
      };
      this.handleBlockClick(hit, event, scaffoldPlaceCondition, flag);
   }
}
