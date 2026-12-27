package net.augustus.modules.legit;

import com.google.common.collect.Lists;
import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.legit.helper.MlgJumpOutcome;
import net.augustus.render.RenderUtil;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;
import org.lwjgl.opengl.GL11;

public class MLGHelper extends Module implements RenderListener {
   private final RangeSetting minDistance = new RangeSetting(this, "MinDistance", 10.0, 100.0, 10.0, 100.0, 0);
   private final ColorSetting textColor = new ColorSetting(this, "Color", new Color(255, 255, 255, 255));
   private final DoubleValue posX = new DoubleValue(this, "PosX", 50.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 0.0, 0.0, 100.0, 2);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 1.0, 0.5, 4.0, 1);
   private final ArrayList walkFallHeights = Lists.newArrayList(
      new Integer[]{
         16,
         19,
         22,
         24,
         27,
         29,
         34,
         36,
         38,
         40,
         42,
         49,
         51,
         53,
         55,
         58,
         60,
         62,
         65,
         67,
         69,
         72,
         74,
         77,
         79,
         82,
         85,
         87,
         90,
         93,
         95,
         98,
         101,
         104,
         106,
         109,
         112,
         115,
         118,
         119,
         121,
         127,
         130,
         133,
         135,
         136
      }
   );
   private final ArrayList jumpFallHeights = Lists.newArrayList(
      new Integer[]{
         17,
         18,
         20,
         23,
         28,
         30,
         31,
         35,
         37,
         39,
         41,
         43,
         45,
         50,
         52,
         54,
         56,
         59,
         61,
         63,
         66,
         68,
         71,
         73,
         76,
         78,
         81,
         83,
         86,
         89,
         91,
         94,
         97,
         100,
         103,
         105,
         107,
         108,
         111,
         114,
         117,
         122,
         125,
         128
      }
   );
   private final ArrayList bothFallHeights = Lists.newArrayList(new Integer[]{10, 11, 13, 14, 15, 22, 26, 33, 47});

   public MLGHelper() {
      super("MLGHelper", "MLGHelfer", new Color(50, 168, 141), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      MlgJumpOutcome mlgJumpOutcome = this.calculateJumpOutcome();
      if (mlgJumpOutcome != MlgJumpOutcome.NOTHING) {
         GL11.glPushMatrix();
         GL11.glScaled(this.scale.getValue(), this.scale.getValue(), 1.0);
         C_23014920 fontRendererObj = mc.f_21497584;
         String displayName2 = mlgJumpOutcome.getDisplayName();
         int n = (int)(
            sr.m_31221441() / this.scale.getValue() * this.posX.getValue() / 100.0 - mc.f_21497584.m_09235706(mlgJumpOutcome.getDisplayName()) / 2.0F
         );
         fontRendererObj.m_72964882(
            displayName2, n, (int)(sr.m_98453558() / this.scale.getValue() * this.posY.getValue() / 100.0), this.textColor.getColorInt(0)
         );
         GL11.glPopMatrix();
      }

      RenderUtil.resetGlColorState();
   }

   public MlgJumpOutcome calculateJumpOutcome() {
      return mc.f_28396371 != null && mc.f_26407825 != null && !this.isMovingVertically() && this.isHoldingMlgItem()
         ? this.evaluateLookedAtBlock()
         : MlgJumpOutcome.NOTHING;
   }

   private boolean isMovingVertically() {
      return mc.f_28396371.f_90348373 != mc.f_28396371.f_31030949;
   }

   private boolean isHoldingMlgItem() {
      C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
      return currentEquippedItem != null
         && (currentEquippedItem.m_23235460().equals(C_98888256.m_06629599(30)) || currentEquippedItem.m_23235460().equals(C_98888256.m_06629599(65)));
   }

   private MlgJumpOutcome evaluateLookedAtBlock() {
      C_24654288 hit = this.rayTraceLandingBlock();
      return hit != null && this.isWithinHorizontalRange(hit) && this.isAirAboveTargetBlock(hit)
         ? this.classifyFallHeight(this.getFallHeight(hit) - 1)
         : MlgJumpOutcome.NOTHING;
   }

   private C_24654288 rayTraceLandingBlock() {
      return mc.f_28396371.m_85711859(256.0, 1.0F);
   }

   private boolean isWithinHorizontalRange(C_24654288 hit) {
      C_32594356 position = mc.f_28396371.m_07161287();
      C_32594356 blockPos = hit.m_76126067();
      int n = Math.abs(blockPos.m_32364273() - position.m_32364273());
      int n2 = Math.abs(blockPos.m_23514936() - position.m_23514936());
      double d = n;
      if (d <= this.minDistance.getMaxValue()) {
         d = n2;
         if (d <= this.minDistance.getMaxValue()) {
            return true;
         }
      }

      return false;
   }

   private boolean isAirAboveTargetBlock(C_24654288 hit) {
      C_32594356 pos = hit.m_76126067().m_61542932();
      return mc.f_26407825.m_77852500(pos).m_41958956() instanceof C_63816781;
   }

   private int getFallHeight(C_24654288 hit) {
      int y = hit.m_76126067().m_62825721();
      return mc.f_28396371.m_07161287().m_62825721() - y;
   }

   private MlgJumpOutcome classifyFallHeight(int n) {
      if (n <= this.minDistance.getMinValue()) {
         return MlgJumpOutcome.NOTHING;
      } else if (this.walkFallHeights.contains(n)) {
         return MlgJumpOutcome.WALK;
      } else if (this.jumpFallHeights.contains(n)) {
         return MlgJumpOutcome.JUMP;
      } else {
         return this.bothFallHeights.contains(n) ? MlgJumpOutcome.BOTH : MlgJumpOutcome.IMPOSSIBLE;
      }
   }
}
