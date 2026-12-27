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
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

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
      boolean isFullBlock = mc.f_26407825
         .getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941)
         .m_41958956()
         .m_80741346();
      if (isFullBlock && !this.wasOnFullBlock) {
         this.preEdgePredictTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
         this.postEdgePauseTicks = DefaultRandomGenerator.instance.nextInt(0, 1);
      }

      if (!isFullBlock && this.wasOnFullBlock) {
         this.remainingPostEdgeTicks = this.postEdgePauseTicks;
      }

      boolean flag = (this.preEdgePredictTicks >= 0 || !this.wasOnFullBlock) && !isFullBlock;
      this.wasOnFullBlock = isFullBlock;
      double[] doubles = PlayerUtil.predictPlayerPosition(this.preEdgePredictTicks - 1, mc.f_28396371);
      if (isFullBlock && !mc.f_26407825.getBlockState(doubles[0], mc.f_28396371.f_31030949 - 1.0, doubles[2]).m_41958956().m_80741346()) {
         flag = true;
      }

      if (isFullBlock && this.remainingPostEdgeTicks > 0) {
         flag = true;
         this.remainingPostEdgeTicks--;
      }

      return flag;
   }

   public void handleBlockClick(C_24654288 hit, EventClick event, ScaffoldPlaceCondition scaffoldPlaceCondition, boolean flag) {
      if (hit != null && hit.f_92820457 == C_25850426.f_13890456 && !mc.f_28396371.m_14571956()) {
         boolean flag2 = false;
         if (this.delayClick.getValue()) {
            double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
            C_24654288 hit2 = RayCastUtil.rayCastFromPosition(
               1.0F, new C_94584382(doubles[0], doubles[1], doubles[2]), new Rotation(mc.f_28396371.f_80130373, mc.f_28396371.f_03549461)
            );
            if (hit2 != null
               && hit2.m_76126067() != null
               && !mc.f_28396371.m_40164672()
               && hit2.m_76126067().equalsPos(hit.m_76126067())
               && hit2.f_72698539 == hit.f_72698539) {
               C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
               C_32594356 blockPos = hit2.m_76126067();
               C_94584382 hitVec = hit2.f_94083482;
               flag2 = PlayerUtil.canPlaceBlockAt(currentEquippedItem, blockPos, hit2.f_72698539, hitVec);
            }
         }

         C_88708284 currentEquippedItem2 = mc.f_28396371.m_01577449();
         C_32594356 blockPos2 = hit.m_76126067();
         C_94584382 hitVec2 = hit.f_94083482;
         boolean canPlaceBlockAt = PlayerUtil.canPlaceBlockAt(currentEquippedItem2, blockPos2, hit.f_72698539, hitVec2);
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
               currentEquippedItem2 = mc.f_28396371.m_01577449();
               blockPos2 = hit.m_76126067();
               C_94584382 hitVec3 = hit.f_94083482;
               if (PlayerUtil.canPlaceBlockAt(currentEquippedItem2, blockPos2, hit.f_72698539, hitVec3)) {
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

   public void handleBlockClick(C_24654288 hit, EventClick event, ScaffoldPlaceCondition scaffoldPlaceCondition) {
      this.handleBlockClick(hit, event, scaffoldPlaceCondition, false);
   }

   public void handleDefaultBlockClick(C_24654288 hit, EventClick event, boolean flag) {
      ScaffoldPlaceCondition scaffoldPlaceCondition = () -> {
         event.addRightClicks(1);
         return true;
      };
      this.handleBlockClick(hit, event, scaffoldPlaceCondition, flag);
   }
}
