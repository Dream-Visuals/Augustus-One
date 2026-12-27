package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.math.NumberFormatUtil;
import net.minecraft.unmapped.C_09140510;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_83334639;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import org.lwjgl.util.glu.Sphere;

public class TntESP extends Module implements RenderListener, TickListener {
   private final java.util.ArrayList<C_09140510> visibleTntEntities = new java.util.ArrayList();
   private final ColorSetting radiusColor = new ColorSetting(this, "Color", new Color(255, 255, 255, 40));
   private final BooleanValue deathCircle = new BooleanValue(this, "DeathCircle", true);
   private final ColorSetting deathCircleColor;
   private final DoubleValue smoothness;
   private final BooleanValue displayDamage;
   private final DoubleValue xCoord;
   private final DoubleValue yCoord;
   private double estimatedTotalDamage;
   private final C_60973827 frustum;
   private final C_83334639 explosionDamageSource;

   public TntESP() {
      super("TntESP", "TntESP", new Color(109, 199, 117), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "DeathColor", new Color(255, 0, 0, 40));
      BooleanValue deathCircle2 = this.deathCircle;
      BooleanValue booleanValue = deathCircle2;
      this.deathCircleColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue.getValue());
      this.smoothness = new DoubleValue(this, "Smoothness", 32.0, 8.0, 60.0, 0);
      this.displayDamage = new BooleanValue(this, "DisplayDamage", true);
      DoubleValue xCoordSetting = new DoubleValue(this, "X-Coord", 50.0, 0.0, 100.0, 2);
      final BooleanValue displayDamage2 = this.displayDamage;
      this.xCoord = xCoordSetting.visibleWhen(() -> displayDamage2.getValue());
      DoubleValue yCoordSetting = new DoubleValue(this, "Y-Coord", 45.0, 0.0, 100.0, 2);
      final BooleanValue displayDamage3 = this.displayDamage;
      this.yCoord = yCoordSetting.visibleWhen(() -> displayDamage3.getValue());
      this.estimatedTotalDamage = 0.0;
      this.frustum = new C_60973827();
      this.explosionDamageSource = new C_83334639("explosion");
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
      this.toggleEventSubscription(40);
   }

   @Override
   public void onPreTick() {
      this.visibleTntEntities.clear();
      this.estimatedTotalDamage = 0.0;
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         for (C_42232651 entity : mc.f_26407825.f_97717459) {
            if (entity instanceof C_09140510) {
               C_09140510 entityTNTPrimed = (C_09140510)entity;
               this.frustum.m_17202372(mc.m_67314413().f_78826675, mc.m_67314413().f_31030949, mc.m_67314413().f_97691941);
               if (this.frustum.m_81792172(entity.m_41837471().m_76425512(9.0, 9.0, 9.0)) && !this.visibleTntEntities.contains(entity)) {
                  this.visibleTntEntities.add(entityTNTPrimed);
                  this.estimatedTotalDamage = this.estimatedTotalDamage + this.calculateExplosionDamage(entityTNTPrimed);
               }
            }
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.displayDamage.getValue() && this.estimatedTotalDamage > 0.0) {
         String str = "§cDamage: §7" + NumberFormatUtil.formatDecimal(this.estimatedTotalDamage, 3);
         int n = (int)((sr.m_16103615() - mc.f_21497584.f_30706543) / 100.0 * this.yCoord.getValue());
         int n2 = (int)((sr.m_39119333() - mc.f_21497584.m_09235706(str)) / 100.0 * this.xCoord.getValue());
         mc.f_21497584.m_72964882(str, n2, n, Color.white.getRGB());
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      int value = (int)this.smoothness.getValue();
      int colorInt = this.radiusColor.getColorInt(0);
      int n;
      if (this.deathCircle.getValue()) {
         n = this.deathCircleColor.getColorInt(0);
      } else {
         n = 0;
      }

      int n2 = n;

      for (C_09140510 entityTNTPrimed : this.visibleTntEntities) {
         C_37925375.m_55305366();
         float f2 = entityTNTPrimed.f_80245663 / 16.0F;
         float f3 = (float)(
            entityTNTPrimed.f_09368719 + (entityTNTPrimed.f_78826675 - entityTNTPrimed.f_09368719) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosX()
         );
         float f4 = (float)(
            entityTNTPrimed.f_93723721
               + f2
               + (entityTNTPrimed.f_31030949 + f2 - (entityTNTPrimed.f_93723721 + f2)) * mc.getTimer().f_09102819
               - mc.m_64046137().getRenderPosY()
         );
         C_37925375.m_36201038(
            f3,
            f4,
            (float)(
               entityTNTPrimed.f_84066837
                  + (entityTNTPrimed.f_97691941 - entityTNTPrimed.f_84066837) * mc.getTimer().f_09102819
                  - mc.m_64046137().getRenderPosZ()
            )
         );
         Sphere sphere = new Sphere();
         sphere.setDrawStyle(100011);
         Sphere sphere2 = new Sphere();
         sphere2.setDrawStyle(100012);
         if (this.deathCircle.getValue()) {
            RenderUtil.setGlColor(n2);
            float f6 = (float)this.calculateLethalRadius();
            sphere.draw(f6, value, value);
            sphere2.draw(f6, value, value);
         }

         RenderUtil.setGlColor(colorInt);
         sphere.draw(8.0F, value, value);
         sphere2.draw(8.0F, value, value);
         C_37925375.m_23590488();
      }

      RenderUtil.end3DRender();
   }

   private double calculateLethalRadius() {
      float f = 8.0F;
      if (!mc.f_28396371.m_68449444()) {
         for (float i = 0.0F; i < 8.0F; i += 0.1F) {
            double d = (double)i / f;
            if (d <= 1.0) {
               double d2 = (1.0 - d) * 1.0;
               if (mc.f_28396371.getCurrentHealth()
                     - this.calculateFinalDamage(this.explosionDamageSource.m_63731198().m_46897188(), (int)((d2 * d2 + d2) / 2.0 * 8.0 * f + 1.0), true)
                  > 0.0F) {
                  return i;
               }
            }
         }
      }

      return 0.0;
   }

   public double calculateExplosionDamage(C_09140510 entityTNTPrimed) {
      float f = 8.0F;
      double d = entityTNTPrimed.f_31030949 + entityTNTPrimed.f_80245663 / 16.0F;
      if (!mc.f_28396371.m_68449444()) {
         double d2 = mc.f_28396371.m_65039111(entityTNTPrimed.f_78826675, d, entityTNTPrimed.f_97691941) / f;
         if (d2 <= 1.0) {
            double d3 = mc.f_28396371.f_78826675 - entityTNTPrimed.f_78826675;
            double d4 = mc.f_28396371.f_31030949 + mc.f_28396371.m_75246573() - d;
            double d5 = mc.f_28396371.f_97691941 - entityTNTPrimed.f_97691941;
            if (C_45510667.m_14578936(d3 * d3 + d4 * d4 + d5 * d5) != 0.0) {
               double blockDensity = mc.f_26407825.getBlockDensity(entityTNTPrimed.f_78826675, d, entityTNTPrimed.f_97691941, mc.f_28396371.m_41837471());
               double d7 = (1.0 - d2) * blockDensity;
               return this.calculateFinalDamage(this.explosionDamageSource.m_63731198().m_46897188(), (int)((d7 * d7 + d7) / 2.0 * 8.0 * f + 1.0), true);
            }
         }
      }

      return 0.0;
   }

   public float calculateFinalDamage(C_83334639 damageSource, float f, boolean flag) {
      if (!damageSource.m_80167528() && mc.f_28396371.m_12809585() && f > 0.0F) {
         f = (1.0F + f) * 0.5F;
      }

      f = this.applyArmorDamageReduction(damageSource, f, mc.f_28396371);
      f = this.applyPotionAndEnchantmentReduction(damageSource, f, flag);
      return Math.max(f - mc.f_28396371.m_25185826(), 0.0F);
   }

   public float applyPotionAndEnchantmentReduction(C_83334639 damageSource, float f, boolean flag) {
      if (damageSource.m_44717397()) {
         return f;
      } else {
         if (mc.f_28396371.m_27258118(C_26934808.f_65877322) && damageSource != C_83334639.f_30131824) {
            f = f * (25 - (mc.f_28396371.m_71815087(C_26934808.f_65877322).m_93377630() + 1) * 5) / 25.0F;
         }

         if (f <= 0.0F) {
            return 0.0F;
         } else {
            int n3 = 0;
            C_47465897.f_26133761.f_84291259 = damageSource;

            for (int i = 0; i < mc.f_28396371.f_29439708.f_52412003.length; i++) {
               C_88708284 stack = mc.f_28396371.f_29439708.f_52412003[i];
               if (stack != null && stack.m_23235460() instanceof C_97645581) {
                  float f3 = 0.0F;
                  if (C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack) > 0) {
                     int damageModifier = C_47465897.f_26133761
                        .getDamageModifier(C_24720596.f_88357557, C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack));
                     f3 = (damageModifier + 1 >> 1) + ((damageModifier >> 1) + 1) / (flag ? 1.0F : 2.0F);
                  }

                  n3 = (int)(n3 + f3);
               }
            }

            if (n3 > 20) {
               n3 = 20;
            }

            if (n3 > 0) {
               f = f * (25 - n3) / 25.0F;
            }

            return f;
         }
      }
   }

   private float applyArmorDamageReduction(C_83334639 damageSource, float f, C_40996800 player) {
      if (!damageSource.m_80167528()) {
         f = f * (25.0F - this.getTotalArmorPoints()) / 25.0F;
      }

      return f;
   }

   public float getTotalArmorPoints() {
      float f = 0.0F;

      for (int i = 0; i < mc.f_28396371.f_29439708.f_52412003.length; i++) {
         C_88708284 stack = mc.f_28396371.f_29439708.f_52412003[i];
         if (stack != null && stack.m_23235460() instanceof C_97645581) {
            float damageReduceAmount = ((C_97645581)stack.m_23235460()).f_40879031;
            f += damageReduceAmount;
         }
      }

      return f;
   }
}
