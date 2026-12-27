package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.font.CustomFontUtil;
import net.augustus.font.DynamicFontUtil;
import net.augustus.font.FontManager;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import org.lwjgl.opengl.GL11;

public class HUD extends Module implements RenderListener {
   public final StringValue mode = new StringValue(
      this, "Mode", "Basic", new String[]{"None", "Basic", "Other", "Simple", "Ausustus", "Xave", "Augustus", "Amogus", "Logo", "Fanart"}
   );
   public final StringValue side = (StringValue)new StringValue(this, "Side", "Left", new String[]{"Left", "Right"}).withVisibility(() -> this.isSideVisible());
   public final StringValue casing;
   private final DoubleValue xPos;
   private final DoubleValue yPos;
   private final DoubleValue scale;
   public final DoubleValue size;
   private final DoubleValue newFontSize;
   private final ColorSetting color2;
   private final BooleanValue backGround;
   private final BooleanValue roundedBackGround;
   private final DoubleValue roundFactor;
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings hud;
   private final String upperCaseClientName;
   private final String lowerCaseClientName;
   private final C_22168528 augustusTexture;
   private final C_22168528 augustusTexture2;
   private final C_22168528 augustusTexture3;
   private final C_22168528 augustusTexture4;
   private int lastSimpleFontSize;

   public HUD() {
      super("HUD", "ÜberlagerungsElemente", new Color(75, 166, 91), Categorys.RENDER);
      StringValue setting = new StringValue(this, "Casing", "Default", new String[]{"Default", "UpperCase", "LowerCase"});
      SettingVisibilityCondition condition2 = () -> this.mode.getSelectedValue().equals("Simple");
      this.casing = (StringValue)setting.withVisibility(condition2);
      this.xPos = new DoubleValue(this, "X-Pos", 0.0, 0.0, 100.0, 2).visibleWhen(() -> this.isPosXVisible());
      this.yPos = new DoubleValue(this, "Y-Pos", 0.0, 0.0, 100.0, 2).visibleWhen(() -> this.isPosYVisible());
      this.scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2).visibleWhen(() -> this.isScaleVisible());
      this.size = new DoubleValue(this, "Size", 0.6, 0.01, 2.0, 2).visibleWhen(() -> this.isImageLogoMode());
      DoubleValue newFontSizeSetting = new DoubleValue(this, "NewFontSize", 33.0, 16.0, 80.0, 0).named("Size");
      SettingVisibilityCondition condition7 = () -> this.mode.getSelectedValue().equals("Simple");
      this.newFontSize = newFontSizeSetting.visibleWhen(condition7);
      this.color2 = (ColorSetting)new ColorSetting(this, "Color", Color.white).withVisibility(() -> this.isTextColorVisible());
      BooleanValue booleanValue = new BooleanValue(this, "BackGround", true);
      SettingVisibilityCondition condition9 = () -> this.mode.getSelectedValue().equals("Ausustus")
         || this.mode.getSelectedValue().equals("Other")
         || this.mode.getSelectedValue().equals("Basic")
         || this.mode.getSelectedValue().equals("Simple");
      this.backGround = (BooleanValue)booleanValue.withVisibility(condition9);
      this.roundedBackGround = (BooleanValue)new BooleanValue(this, "RoundedBackGround", false).withVisibility(() -> this.isRoundedBackgroundVisible());
      this.roundFactor = new DoubleValue(this, "RoundFactor", 2.0, 1.0, 10.0, 0).visibleWhen(() -> this.isRoundFactorVisible());
      this.backgroundColor = (ColorSetting)new ColorSetting(this, "BackGroundColor", new Color(0, 0, 0, 100))
         .withVisibility(() -> this.isBackgroundColorVisible());
      BlurShadowSettings blurShadowSettings2 = new BlurShadowSettings(this, "Hud").withCustomShadowColor(Color.black);
      SettingVisibilityCondition condition13 = () -> !this.mode.getSelectedValue().equals("None");
      this.hud = (BlurShadowSettings)blurShadowSettings2.withVisibility(condition13);
      this.upperCaseClientName = Augustus.getInstance().getName().toUpperCase(Locale.ROOT);
      this.lowerCaseClientName = Augustus.getInstance().getName().toLowerCase(Locale.ROOT);
      this.augustusTexture = new C_22168528("augustus", "pictures/augustus.png");
      this.augustusTexture2 = new C_22168528("augustus", "pictures/amogus.png");
      this.augustusTexture3 = new C_22168528("augustus", "pictures/logo.png");
      this.augustusTexture4 = new C_22168528("augustus", "pictures/fanart.png");
      this.lastSimpleFontSize = 0;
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
   public void onRender2DPre(float partialTicks, C_43718703 sr) {
      if (this.isImageLogoMode() && this.hud.isBlurActive()) {
         GL11.glPushMatrix();
         GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
         GL11.glTranslated(this.xPos.getValue() / 100.0 * mc.f_31800787, this.yPos.getValue() / 100.0 * mc.f_74192110, 0.0);
         boolean flag = this.side.getSelectedValue().equals("Left");
         double value = this.size.getValue();
         GL11.glScaled(value, value, 1.0);
         C_43718703 sr2 = Ctors.new_Window(mc.f_31800787 * (1.0 / value), mc.f_74192110 * (1.0 / value), (int)value);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         int n = !this.mode.getSelectedValue().equals("Amogus") && !this.mode.getSelectedValue().equals("Logo") ? 210 : 256;
         int n2 = flag ? -20 : sr2.m_39119333() - n;
         mc.m_65924382()
            .bindTexture(
               this.mode.getSelectedValue().equals("Augustus")
                  ? this.augustusTexture
                  : (this.mode.getSelectedValue().equals("Logo") ? this.augustusTexture3 : this.augustusTexture2),
               false
            );
         mc.ingameGUI.m_66359748(n2, -3, 0, 0, n, 256);
         BlurShadowManager.enableBlurOnce();
         BlurShadowManager.disableNormalPass();
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> mc.ingameGUI.m_66359748(n2, -3, 0, 0, n, 256));
         GL11.glScaled(value, value, 1.0);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (!mc.f_58088711.f_63869242) {
         GL11.glPushMatrix();
         GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
         GL11.glTranslated(this.xPos.getValue() / 100.0 * mc.f_31800787, this.yPos.getValue() / 100.0 * mc.f_74192110, 0.0);
         boolean isImageLogoMode = this.isImageLogoMode();
         boolean flag = this.side.getSelectedValue().equals("Left");
         double d = isImageLogoMode ? this.size.getValue() : this.scale.getValue();
         if (!this.mode.getSelectedValue().equals("Simple")) {
            GL11.glScaled(d, d, 1.0);
         }

         C_37925375.m_72824863();
         C_43718703 sr2 = Ctors.new_Window(mc.f_31800787 * (1.0 / d), mc.f_74192110 * (1.0 / d), (int)d);
         C_23014920 fontRendererObj = mc.f_21497584;
         String str5 = this.mode.getSelectedValue();
         switch (str5) {
            case "Augustus":
            case "Logo":
            case "Fanart":
            case "Amogus":
               C_37925375.m_65692258();
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               int n = this.mode.getSelectedValue().equals("Augustus") ? 210 : 256;
               int n2 = flag ? -20 : sr2.m_39119333() - n;
               mc.m_65924382()
                  .m_69671809(
                     this.mode.getSelectedValue().equals("Augustus")
                        ? this.augustusTexture
                        : (
                           this.mode.getSelectedValue().equals("Logo")
                              ? this.augustusTexture3
                              : (this.mode.getSelectedValue().equals("Amogus") ? this.augustusTexture2 : this.augustusTexture4)
                        )
                  );
               if (this.hud.isShadowActive()) {
                  BlurShadowManager.enableShadowOnce();
               }

               if (!this.hud.isBlurActive()) {
                  BlurShadowManager.enableNormalPassOnce();
               }

               BlurShadowManager.submitRenderTask(true, shaderRenderPass -> mc.ingameGUI.m_66359748(n2, -3, 0, 0, n, 256));
               this.updateArrayListOffset((float)(256.0 * d) + 1.0F, 1.0);
               break;
            case "Other":
               GL11.glPushMatrix();
               GL11.glScaled(1.5, 1.5, 1.0);
               this.updateArrayListOffset((int)((fontRendererObj.f_30706543 * 1.75F + 5.0F) * 1.5), d);
               int stringWidth = fontRendererObj.m_09235706("A");
               int stringWidth2 = fontRendererObj.m_09235706("ugustus");
               int colorInt = this.color2.getColorInt(0);
               int colorInt2 = this.backgroundColor.getColorInt(0);
               if (this.backGround.getValue()) {
                  BlurShadowManager.enableOneShotPass(this.hud.isBlurActive(), this.hud.isShadowActive());
               }

               if (flag) {
                  if (this.backGround.getValue()) {
                     BlurShadowManager.submitRenderTask(
                        false, shaderRenderPass2 -> this.renderOtherLeftBackground(colorInt2, stringWidth, stringWidth2, fontRendererObj, shaderRenderPass2)
                     );
                  }

                  GL11.glPushMatrix();
                  GL11.glScaled(1.75, 1.75, 1.0);
                  fontRendererObj.drawStringWithShadowOffset("A", 1.0F, 1.0F, colorInt, true, 0.5F);
                  GL11.glPopMatrix();
                  fontRendererObj.drawStringWithShadowOffset("ugustus", stringWidth * 1.75F + 2.0F, 2 + fontRendererObj.f_30706543 - 4.0F, colorInt, true, 0.5F);
               } else {
                  if (this.backGround.getValue()) {
                     BlurShadowManager.submitRenderTask(
                        false,
                        shaderRenderPass3 -> this.renderOtherRightBackground(colorInt2, sr2, stringWidth, stringWidth2, fontRendererObj, shaderRenderPass3)
                     );
                  }

                  GL11.glPushMatrix();
                  GL11.glScaled(1.75, 1.75, 1.0);
                  fontRendererObj.drawStringWithShadowOffset(
                     "A", sr2.m_39119333() / 1.5F / 1.75F - stringWidth - stringWidth2 / 1.75F - 0.25F, 1.0F, colorInt, true, 0.5F
                  );
                  GL11.glPopMatrix();
                  fontRendererObj.drawStringWithShadowOffset(
                     "ugustus",
                     sr2.m_39119333() / 1.5F - 1.75F - stringWidth * 1.5F * 1.75F - stringWidth2 / 1.5F + 4.0F,
                     2 + fontRendererObj.f_30706543 - 4.0F,
                     colorInt,
                     true,
                     0.5F
                  );
               }

               GL11.glPopMatrix();
               break;
            case "Basic":
            case "Ausustus":
               GregorianCalendar instance = (GregorianCalendar)GregorianCalendar.getInstance();
               instance.setTime(new Date());
               int n3 = ClientManagers.moduleManager.protector.isToggled() && ClientManagers.moduleManager.protector.time.getValue()
                  ? ClientManagers.moduleManager.protector.getFakeHour()
                  : instance.get(10);
               String str = instance.get(12) <= 9 ? "0" + instance.get(12) : String.valueOf(instance.get(12));
               str = ClientManagers.moduleManager.protector.isToggled() && ClientManagers.moduleManager.protector.time.getValue()
                  ? String.valueOf(ClientManagers.moduleManager.protector.getFakeMinute())
                  : str;
               String str2;
               if (instance.get(9) == 0) {
                  str2 = n3 < 9 ? " (0" + n3 + ":" + str + " AM)" : " (" + n3 + ":" + str + " AM)";
               } else {
                  str2 = n3 < 9 ? " (0" + n3 + ":" + str + " PM)" : " (" + n3 + ":" + str + " PM)";
               }

               StringBuilder sb = new StringBuilder();
               String str3;
               if (this.mode.getSelectedValue().equals("Basic")) {
                  str3 = Augustus.getInstance().getName();
               } else {
                  short s = 32427;
                  str3 = "Ausustus";
               }

               String str4 = sb.append(str3).append(" ").append(Augustus.getInstance().getVersion()).toString();
               float stringWidth3 = fontRendererObj.m_09235706(str4);
               float stringWidth4 = fontRendererObj.m_09235706(str2);
               this.updateArrayListOffset(fontRendererObj.f_30706543 + 1, d);
               int rgb = new Color(182, 186, 189).getRGB();
               int colorInt3 = this.color2.getColorInt(0);
               int colorInt4 = this.backgroundColor.getColorInt(0);
               if (this.backGround.getValue()) {
                  BlurShadowManager.enableOneShotPass(this.hud.isBlurActive(), this.hud.isShadowActive());
               }

               boolean value = this.backGround.getValue();
               boolean value2 = this.roundedBackGround.getValue();
               float f2 = value2 && value ? (float)this.roundFactor.getValue() - 1.0F : 0.0F;
               if (flag) {
                  if (value) {
                     BlurShadowManager.submitRenderTask(
                        false,
                        shaderRenderPass4 -> {
                           int n5 = this.hud.resolvePassColor(shaderRenderPass4, ColorUtil.resolvePassColor(shaderRenderPass4, colorInt4));
                           if (value2) {
                              RenderUtil.drawRoundedRect(
                                 0.0F,
                                 0.0F,
                                 stringWidth4 + 1.0F + stringWidth3 + f2 * 2.0F,
                                 fontRendererObj.f_30706543 + 1,
                                 (float)this.roundFactor.getValue(),
                                 1,
                                 n5
                              );
                           } else {
                              RenderUtil.drawRect(0.0F, 0.0F, stringWidth4 + 1.0F + stringWidth3, (float)(fontRendererObj.f_30706543 + 1), n5);
                           }
                        }
                     );
                  }

                  fontRendererObj.drawStringWithShadowOffset(str4, 0.0F + f2, 1.0F, colorInt3, true, 0.5F);
                  fontRendererObj.drawStringWithShadowOffset(str2, 0.0F + f2 + stringWidth3, 1.0F, rgb, true, 0.5F);
               } else {
                  if (value) {
                     BlurShadowManager.submitRenderTask(
                        false,
                        shaderRenderPass5 -> {
                           int n7 = this.hud.resolvePassColor(shaderRenderPass5, ColorUtil.resolvePassColor(shaderRenderPass5, colorInt4));
                           if (value2) {
                              RenderUtil.drawRoundedRect(
                                 sr2.m_39119333() - stringWidth4 - 3.0F - stringWidth3,
                                 0.0F,
                                 sr2.m_39119333(),
                                 fontRendererObj.f_30706543 + 1,
                                 (float)this.roundFactor.getValue(),
                                 1,
                                 n7
                              );
                           } else {
                              RenderUtil.drawRect(
                                 sr2.m_39119333() - stringWidth4 - 3.0F - stringWidth3,
                                 0.0F,
                                 (float)sr2.m_39119333(),
                                 (float)(fontRendererObj.f_30706543 + 1),
                                 n7
                              );
                           }
                        }
                     );
                  }

                  fontRendererObj.drawStringWithShadowOffset(str4, sr2.m_39119333() - stringWidth3 - stringWidth4 - 1.0F - f2, 1.0F, colorInt3, true, 0.5F);
                  fontRendererObj.drawStringWithShadowOffset(str2, sr2.m_39119333() - stringWidth4 - 1.0F - f2, 1.0F, rgb, true, 0.5F);
               }
               break;
            case "Xave":
               int colorInt5 = this.color2.getColorInt(0);
               BlurShadowManager.enableOneShotPass(false, this.hud.isShadowActive());
               if (flag) {
                  BlurShadowManager.submitRenderTask(false, shaderRenderPass6 -> {
                     CustomFontUtil esp60 = FontManager.esp60;
                     String upperCaseClientName2 = this.upperCaseClientName;
                     int n9 = this.hud.resolvePassColor(shaderRenderPass6, colorInt5);
                     double d7 = 2.0;
                     esp60.drawStringWithShadow(upperCaseClientName2, 2.0, d7, n9);
                  });
               } else {
                  BlurShadowManager.submitRenderTask(false, shaderRenderPass7 -> this.renderXaveRightText(sr2, colorInt5, shaderRenderPass7));
               }

               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               this.updateArrayListOffset(FontManager.esp60.getFontHeight() * d + FontManager.esp16.getFontHeight() / 1.25, 1.0);
               break;
            case "Simple":
               int n11 = C_45510667.m_42950628((int)this.newFontSize.getValue(), 1, 300);
               if (this.lastSimpleFontSize != n11) {
                  FontManager.rubikBoldHud.setFontSize(n11);
               }

               String str6;
               if (this.casing.getSelectedValue().equals("UpperCase")) {
                  str6 = this.upperCaseClientName;
               } else if (this.casing.getSelectedValue().equals("LowerCase")) {
                  str6 = this.lowerCaseClientName;
               } else {
                  str6 = Augustus.getInstance().getName();
               }

               this.lastSimpleFontSize = n11;
               int colorInt6 = this.color2.getColorInt(0);
               BlurShadowManager.enableOneShotPass(this.hud.isBlurActive(), this.hud.isShadowActive());
               float stringWidth5 = FontManager.rubikBoldHud.getStringWidth(str6);
               float f3 = FontManager.rubikBoldHud.getStringHeight(str6) * 1.12F;
               if (flag) {
                  if (this.backGround.getValue()) {
                     int colorInt7 = this.backgroundColor.getColorInt(0);
                     BlurShadowManager.submitRenderTask(false, shaderRenderPass8 -> {
                        int n14 = this.hud.resolvePassColor(shaderRenderPass8, ColorUtil.resolvePassColor(shaderRenderPass8, colorInt7));
                        if (this.roundedBackGround.getValue()) {
                           RenderUtil.drawRoundedRect(0.0F, 0.0F, stringWidth5 + 6.0F, f3, (float)this.roundFactor.getValue(), 1, n14);
                        } else {
                           RenderUtil.drawRect(0.0F, 0.0F, stringWidth5 + 6.0F, f3, n14);
                        }
                     });
                  }

                  BlurShadowManager.enableOneShotPass(false, this.hud.isShadowActive() && !this.backGround.getValue());
                  BlurShadowManager.submitRenderTask(false, shaderRenderPass9 -> this.renderSimpleLeftText(str6, colorInt6, shaderRenderPass9));
               } else {
                  if (this.backGround.getValue()) {
                     int colorInt8 = this.backgroundColor.getColorInt(0);
                     BlurShadowManager.submitRenderTask(
                        false, shaderRenderPass10 -> this.renderSimpleRightBackground(colorInt8, stringWidth5, f3, shaderRenderPass10)
                     );
                  }

                  BlurShadowManager.enableOneShotPass(false, this.hud.isShadowActive() && !this.backGround.getValue());
                  String str8 = str6;
                  BlurShadowManager.submitRenderTask(false, shaderRenderPass11 -> {
                     DynamicFontUtil rubikBoldHud = FontManager.rubikBoldHud;
                     double d12 = mc.f_31800787 - stringWidth5 - 3.0F;
                     int n17 = this.hud.resolvePassColor(shaderRenderPass11, colorInt6);
                     rubikBoldHud.drawString(str8, d12, 0.0, n17);
                  });
               }

               this.updateArrayListOffset(f3 + f3 / 1.25, 1.0);
               break;
            default:
               double d18 = 1.0;
               this.updateArrayListOffset(0.0, d18);
         }

         GL11.glPopMatrix();
      } else {
         double d20 = 1.0;
         this.updateArrayListOffset(0.0, d20);
      }

      RenderUtil.resetGlColorState();
   }

   private boolean isImageLogoMode() {
      return this.mode.getSelectedValue().equals("Augustus")
         || this.mode.getSelectedValue().equals("Amogus")
         || this.mode.getSelectedValue().equals("Logo")
         || this.mode.getSelectedValue().equals("Fanart");
   }

   private void updateArrayListOffset(double d, double d2) {
      if (!this.side.getSelectedValue().equals(ClientManagers.moduleManager.arrayList.side.getSelectedValue())) {
         d = 0.0;
      }

      GuiIngameHook.hudTopOffsetY = (int)((float)(d * d2)) + (d != 0.0 ? 1 : 0);
   }

   private void renderSimpleRightBackground(int n, float f, float f2, ShaderRenderPass shaderRenderPass) {
      int n3 = this.hud.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n));
      if (this.roundedBackGround.getValue()) {
         RenderUtil.drawRoundedRect(mc.f_31800787 - f - 6.0F, 0.0F, mc.f_31800787, f2, (float)this.roundFactor.getValue(), 1, n3);
      } else {
         RenderUtil.drawRect(mc.f_31800787 - f - 6.0F, 0.0F, (float)mc.f_31800787, f2, n3);
      }
   }

   private void renderSimpleLeftText(String str, int n, ShaderRenderPass shaderRenderPass) {
      DynamicFontUtil rubikBoldHud = FontManager.rubikBoldHud;
      double d = -1.0F * (this.lastSimpleFontSize / 80.0F);
      int n2 = this.hud.resolvePassColor(shaderRenderPass, n);
      rubikBoldHud.drawString(str, 3.0, d, n2);
   }

   private void renderXaveRightText(C_43718703 sr, int n, ShaderRenderPass shaderRenderPass) {
      CustomFontUtil esp60 = FontManager.esp60;
      String upperCaseClientName2 = this.upperCaseClientName;
      float scaledWidth = sr.m_39119333();
      String upperCaseClientName3 = this.upperCaseClientName;
      double d = scaledWidth - FontManager.esp60.getStringWidth(upperCaseClientName3);
      int n2 = this.hud.resolvePassColor(shaderRenderPass, n);
      esp60.drawStringWithShadow(upperCaseClientName2, d, 4.0, n2);
   }

   private void renderOtherRightBackground(int n, C_43718703 sr, int n2, int n3, C_23014920 fontRenderer, ShaderRenderPass shaderRenderPass) {
      int n5 = this.hud.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n));
      if (this.roundedBackGround.getValue()) {
         RenderUtil.drawRoundedRect(
            (int)(sr.m_39119333() / 1.5F - (int)(n2 * 1.75F + n3 + 4.0F)),
            0.0F,
            (int)(sr.m_39119333() / 1.5F) + 1,
            (int)(fontRenderer.f_30706543 * 1.75F + 3.0F),
            (float)this.roundFactor.getValue(),
            1,
            n5
         );
      } else {
         RenderUtil.drawRect(
            (int)(sr.m_39119333() / 1.5F - (int)(n2 * 1.75F + n3 + 4.0F)),
            0,
            (int)(sr.m_39119333() / 1.5F) + 1,
            (int)(fontRenderer.f_30706543 * 1.75F + 3.0F),
            n5
         );
      }
   }

   private void renderOtherLeftBackground(int n, int n2, int n3, C_23014920 fontRenderer, ShaderRenderPass shaderRenderPass) {
      int n5 = this.hud.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n));
      if (this.roundedBackGround.getValue()) {
         float value = (float)this.roundFactor.getValue();
         RenderUtil.drawRoundedRect(0.0F, 0.0F, (int)(n2 * 1.75F + n3 + 4.0F), (int)(fontRenderer.f_30706543 * 1.75F + 3.0F), value, 1, n5);
      } else {
         RenderUtil.drawRect(0, 0, (int)(n2 * 1.75F + n3 + 4.0F), (int)(fontRenderer.f_30706543 * 1.75F + 3.0F), n5);
      }
   }

   private boolean isBackgroundColorVisible() {
      return this.backGround.getValue() && this.backGround.isVisible();
   }

   private boolean isRoundFactorVisible() {
      return this.backGround.getValue() && this.backGround.isVisible() && this.roundedBackGround.getValue();
   }

   private boolean isRoundedBackgroundVisible() {
      return this.backGround.getValue() && this.backGround.isVisible();
   }

   private boolean isTextColorVisible() {
      return this.mode.getSelectedValue().equals("Ausustus")
         || this.mode.getSelectedValue().equals("Other")
         || this.mode.getSelectedValue().equals("Basic")
         || this.mode.getSelectedValue().equals("Simple")
         || this.mode.getSelectedValue().equals("Xave");
   }

   private boolean isScaleVisible() {
      return !this.mode.getSelectedValue().equals("Augustus")
         && !this.isImageLogoMode()
         && !this.mode.getSelectedValue().equals("None")
         && !this.mode.getSelectedValue().equals("Simple");
   }

   private boolean isPosYVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }

   private boolean isPosXVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }

   private boolean isSideVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }
}
