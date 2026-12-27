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
import net.minecraft.client.render.FrustumCuller;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.util.glu.Sphere;

public class TntESP extends Module implements RenderListener, TickListener {
   private final java.util.ArrayList visibleTntEntities = new java.util.ArrayList();
   private final ColorSetting radiusColor = new ColorSetting(this, "Color", new Color(255, 255, 255, 40));
   private final BooleanValue deathCircle = new BooleanValue(this, "DeathCircle", true);
   private final ColorSetting deathCircleColor;
   private final DoubleValue smoothness;
   private final BooleanValue displayDamage;
   private final DoubleValue xCoord;
   private final DoubleValue yCoord;
   private double estimatedTotalDamage;
   private final FrustumCuller frustum;
   private final DamageSource explosionDamageSource;

   public TntESP() {
      super("TntESP", "TntESP", new Color(109, 199, 117), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "DeathColor", new Color(255, 0, 0, 40));
      BooleanValue deathCircle2 = this.deathCircle;
      BooleanValue booleanValue = deathCircle2;
      this.deathCircleColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue.getValue());
      this.smoothness = new DoubleValue(this, "Smoothness", 32.0, 8.0, 60.0, 0);
      this.displayDamage = new BooleanValue(this, "DisplayDamage", true);
      DoubleValue xCoordSetting = new DoubleValue(this, "X-Coord", 50.0, 0.0, 100.0, 2);
      deathCircle2 = this.displayDamage;
      BooleanValue booleanValue2 = deathCircle2;
      this.xCoord = xCoordSetting.visibleWhen(() -> booleanValue2.getValue());
      DoubleValue yCoordSetting = new DoubleValue(this, "Y-Coord", 45.0, 0.0, 100.0, 2);
      deathCircle2 = this.displayDamage;
      BooleanValue booleanValue3 = deathCircle2;
      this.yCoord = yCoordSetting.visibleWhen(() -> booleanValue3.getValue());
      this.estimatedTotalDamage = 0.0;
      this.frustum = new FrustumCuller();
      this.explosionDamageSource = new DamageSource("explosion");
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
      if (mc.world != null && mc.player != null) {
         for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
            if (entity instanceof PrimedTntEntity) {
               PrimedTntEntity entityTNTPrimed = (PrimedTntEntity)entity;
               this.frustum.prepare(mc.getCamera().x, mc.getCamera().y, mc.getCamera().z);
               if (this.frustum.isVisible(entity.getShape().grown(9.0, 9.0, 9.0)) && !this.visibleTntEntities.contains(entity)) {
                  this.visibleTntEntities.add(entityTNTPrimed);
                  this.estimatedTotalDamage = this.estimatedTotalDamage + this.calculateExplosionDamage(entityTNTPrimed);
               }
            }
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.displayDamage.getValue() && this.estimatedTotalDamage > 0.0) {
         String str = "§cDamage: §7" + NumberFormatUtil.formatDecimal(this.estimatedTotalDamage, 3);
         int n = (int)((sr.getHeight() - mc.textRenderer.fontHeight) / 100.0 * this.yCoord.getValue());
         int n2 = (int)((sr.getWidth() - mc.textRenderer.getWidth(str)) / 100.0 * this.xCoord.getValue());
         mc.textRenderer.draw(str, n2, n, Color.white.getRGB());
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

      for (PrimedTntEntity entityTNTPrimed : (Iterable<PrimedTntEntity>)(Iterable)this.visibleTntEntities) {
         GlStateManager.pushMatrix();
         float f2 = entityTNTPrimed.height / 16.0F;
         float f3 = (float)(
            entityTNTPrimed.prevX + (entityTNTPrimed.x - entityTNTPrimed.prevX) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosX()
         );
         float f4 = (float)(
            entityTNTPrimed.prevY
               + f2
               + (entityTNTPrimed.y + f2 - (entityTNTPrimed.prevY + f2)) * mc.getTimer().partialTick
               - mc.getEntityRenderDispatcher().getRenderPosY()
         );
         GlStateManager.translatef(
            f3,
            f4,
            (float)(
               entityTNTPrimed.prevZ + (entityTNTPrimed.z - entityTNTPrimed.prevZ) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosZ()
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
         GlStateManager.popMatrix();
      }

      RenderUtil.end3DRender();
   }

   private double calculateLethalRadius() {
      float f = 8.0F;
      if (!mc.player.isImmuneToExplosions()) {
         for (float i = 0.0F; i < 8.0F; i += 0.1F) {
            double d = (double)i / f;
            if (d <= 1.0) {
               double d2 = (1.0 - d) * 1.0;
               if (mc.player.getCurrentHealth()
                     - this.calculateFinalDamage(
                        this.explosionDamageSource.setScaledWithDifficulty().setExplosive(), (int)((d2 * d2 + d2) / 2.0 * 8.0 * f + 1.0), true
                     )
                  > 0.0F) {
                  return i;
               }
            }
         }
      }

      return 0.0;
   }

   public double calculateExplosionDamage(PrimedTntEntity entityTNTPrimed) {
      float f = 8.0F;
      double d = entityTNTPrimed.y + entityTNTPrimed.height / 16.0F;
      if (!mc.player.isImmuneToExplosions()) {
         double d2 = mc.player.distanceTo(entityTNTPrimed.x, d, entityTNTPrimed.z) / f;
         if (d2 <= 1.0) {
            double d3 = mc.player.x - entityTNTPrimed.x;
            double d4 = mc.player.y + mc.player.getEyeHeight() - d;
            double d5 = mc.player.z - entityTNTPrimed.z;
            if (MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5) != 0.0) {
               double blockDensity = mc.world.getBlockDensity(entityTNTPrimed.x, d, entityTNTPrimed.z, mc.player.getShape());
               double d7 = (1.0 - d2) * blockDensity;
               return this.calculateFinalDamage(
                  this.explosionDamageSource.setScaledWithDifficulty().setExplosive(), (int)((d7 * d7 + d7) / 2.0 * 8.0 * f + 1.0), true
               );
            }
         }
      }

      return 0.0;
   }

   public float calculateFinalDamage(DamageSource damageSource, float f, boolean flag) {
      if (!damageSource.bypassesArmor() && mc.player.isSwordBlocking() && f > 0.0F) {
         f = (1.0F + f) * 0.5F;
      }

      f = this.applyArmorDamageReduction(damageSource, f, mc.player);
      f = this.applyPotionAndEnchantmentReduction(damageSource, f, flag);
      return Math.max(f - mc.player.getAbsorption(), 0.0F);
   }

   public float applyPotionAndEnchantmentReduction(DamageSource damageSource, float f, boolean flag) {
      if (damageSource.isUnblockable()) {
         return f;
      }

      if (mc.player.hasStatusEffect(StatusEffect.RESISTANCE) && damageSource != DamageSource.OUT_OF_WORLD) {
         f = f * (25 - (mc.player.getEffectInstance(StatusEffect.RESISTANCE).getAmplifier() + 1) * 5) / 25.0F;
      }

      if (f <= 0.0F) {
         return 0.0F;
      }

      int n3 = 0;
      EnchantmentHelper.PROTECTION_MODIFIER.source = damageSource;

      for (int i = 0; i < mc.player.inventory.armor.length; i++) {
         ItemStack stack = mc.player.inventory.armor[i];
         if (stack != null && stack.getItem() instanceof ArmorItem) {
            float f3 = 0.0F;
            if (EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack) > 0) {
               int damageModifier = EnchantmentHelper.PROTECTION_MODIFIER
                  .getDamageModifier(Enchantment.PROTECTION, EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack));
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

   private float applyArmorDamageReduction(DamageSource damageSource, float f, PlayerEntity player) {
      if (!damageSource.bypassesArmor()) {
         f = f * (25.0F - this.getTotalArmorPoints()) / 25.0F;
      }

      return f;
   }

   public float getTotalArmorPoints() {
      float f = 0.0F;

      for (int i = 0; i < mc.player.inventory.armor.length; i++) {
         ItemStack stack = mc.player.inventory.armor[i];
         if (stack != null && stack.getItem() instanceof ArmorItem) {
            float damageReduceAmount = ((ArmorItem)stack.getItem()).protection;
            f += damageReduceAmount;
         }
      }

      return f;
   }
}
