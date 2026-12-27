package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderPassTask;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.ArmorStatusPartOption;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_88708284;
import org.lwjgl.opengl.GL11;

public class ArmorStatus extends Module implements RenderListener {
   private final DoubleValue posX = new DoubleValue(this, "PosX", 0.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 0.0, 0.0, 100.0, 2);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 0.5, 4.0, 2);
   private final StringValue durabilityMode = new StringValue(this, "DurabilityMode", "Percentage", new String[]{"None", "Percentage", "Absolute"});
   private final ColorSetting durabilityColor = (ColorSetting)new ColorSetting(this, "DurabilityColor", Color.white)
      .withVisibility(() -> this.isDurabilityColorVisible());
   private final BooleanValue backGround = new BooleanValue(this, "BackGround", false);
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings blurShadowSettings;
   private final BooleanValue dynamicArmorRendering;
   private final MultiOptionSetting armorPartsToShowStatus;

   public ArmorStatus() {
      super("ArmorStatus", "Rüstungszustand", new Color(125, 255, 203), Categorys.RENDER);
      ColorSetting colorSetting2 = new ColorSetting(this, "BackgroundColor", new Color(0, 0, 0, 120));
      BooleanValue backGround2 = this.backGround;
      this.backgroundColor = (ColorSetting)colorSetting2.withVisibility(() -> backGround2.getValue());
      this.blurShadowSettings = new BlurShadowSettings(this);
      this.dynamicArmorRendering = new BooleanValue(this, "DynamicArmorRendering", true);
      this.armorPartsToShowStatus = new MultiOptionSetting(this, "ArmorPartsToShowStatus", ArmorStatusPartOption.OPTIONS.toArray(new ArmorStatusPartOption[0]));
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
      GL11.glPushMatrix();
      GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
      String[] strings = this.buildDurabilityLabels();
      int n = this.computeMaxLabelWidth(strings);
      int n2 = this.countVisibleArmorPieces() * 20;
      double value = this.scale.getValue();
      GL11.glTranslated((mc.f_31800787 - (22 + n) * value) * (this.posX.getValue() / 100.0), (mc.f_74192110 - n2 * value) * (this.posY.getValue() / 100.0), 0.0);
      GL11.glScaled(value, value, 1.0);
      this.renderArmorList(strings, n, n2);
      GL11.glPopMatrix();
      RenderUtil.resetGlColorState();
   }

   private void renderArmorList(String[] strings, int n, int n2) {
      if (this.backGround.getValue()) {
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderBackgroundRect(n, n2, shaderRenderPass));
      }

      C_37925375.m_33736929();
      int n3 = 0;

      for (int i = strings.length - 1; i >= 0; i--) {
         if (ArmorStatusPartOption.isPartEnabled(i)) {
            this.renderArmorSlotWithShader(strings, i, n3);
            if (strings[i] != null || !this.dynamicArmorRendering.getValue()) {
               n3 += 20;
            }
         }
      }
   }

   private int countVisibleArmorPieces() {
      int n = 0;

      for (int i = 0; i < mc.f_28396371.f_29439708.f_52412003.length; i++) {
         if (ArmorStatusPartOption.isPartEnabled(i) && (!this.dynamicArmorRendering.getValue() || mc.f_28396371.f_29439708.f_52412003[i] != null)) {
            n++;
         }
      }

      return n;
   }

   private void renderArmorSlotWithShader(String[] strings, int n, int n2) {
      if (this.hasArmorPiece(n)) {
         if (this.backGround.getValue()) {
            this.renderArmorPieceAndDurability(strings, n, n2);
         } else {
            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            RenderPassTask renderPassTask = shaderRenderPass -> this.renderArmorPieceAndDurability(strings, n, n2);
            BlurShadowManager.submitRenderTask(true, renderPassTask);
         }
      }
   }

   private void renderArmorPieceAndDurability(String[] strings, int n, int n2) {
      if (mc.f_28396371 != null) {
         C_88708284 currentArmor = mc.f_28396371.m_37372558(n);
         if (currentArmor != null) {
            RenderUtil.renderItemIntoGuiElevated(currentArmor, 3, n2 + 2, false);
            this.drawDurabilityText(strings[n], n2 + 6);
         }
      }
   }

   private boolean hasArmorPiece(int n) {
      return mc.f_28396371.m_37372558(n) != null;
   }

   private void drawDurabilityText(String str, int n) {
      if (str != null && !str.isEmpty()) {
         mc.f_21497584.m_72964882(str, 21, n, this.durabilityColor.getColorInt(0));
      }
   }

   private String[] buildDurabilityLabels() {
      C_88708284[] armorInventory = mc.f_28396371.f_29439708.f_52412003;
      String[] strings = new String[armorInventory.length];

      for (int i = 0; i < armorInventory.length; i++) {
         C_88708284 stack = armorInventory[i];
         if (stack != null) {
            strings[i] = this.formatDurability(stack);
         }
      }

      return strings;
   }

   private String formatDurability(C_88708284 stack) {
      String str = this.durabilityMode.getSelectedValue();
      switch (str) {
         case "Percentage":
            return MathStatisticsUtil.formatRounded(100.0 - (double)stack.m_30227787() / stack.m_74550539() * 100.0, 1) + "%";
         case "Absolute":
            return String.valueOf(stack.m_74550539() - stack.m_30227787());
         default:
            return "";
      }
   }

   private int computeMaxLabelWidth(String[] strings) {
      boolean flag = !this.durabilityMode.getSelectedValue().equals("None");
      int n = 0;

      for (int i = 0; i < strings.length; i++) {
         String str = strings[i];
         if (str != null && ArmorStatusPartOption.isPartEnabled(i)) {
            int stringWidth = mc.f_21497584.m_09235706(str);
            if (stringWidth > n) {
               n = stringWidth;
            }
         }
      }

      return n + (flag && n > 0 ? 3 : 0);
   }

   private void renderBackgroundRect(int n, int n2, ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect(0, 0, 22 + n, n2, ColorUtil.resolvePassColor(shaderRenderPass, this.backgroundColor.getColorInt(0)));
   }

   private boolean isDurabilityColorVisible() {
      return !this.durabilityMode.getSelectedValue().equals("None");
   }
}
