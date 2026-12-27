package net.augustus.ui;

import fr.augustusfabric.compat.Ctors;
import fr.augustusfabric.compat.optifine.Config;
import java.awt.Color;
import java.text.DateFormat;
import java.util.GregorianCalendar;
import net.augustus.ClientManagers;
import net.augustus.font.CustomFontUtil;
import net.augustus.render.HudBlurCompositor;
import net.augustus.render.RenderUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.network.ServerPingUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_97866173;
import org.lwjgl.opengl.GL11;

public class GuiIngameHook extends C_97866173 implements MC {
   private boolean overlayFadeActive = false;
   private int overlayCounter = 0;
   public static CustomFontUtil hudFont;
   public static float hudTopOffsetY = 0.0F;
   private C_22168528 augustusTexture;
   public static float arrayListBottomY;
   private final ColorUtil colorUtil = new ColorUtil();
   private C_22168528 augustusTexture2 = null;

   public void m_94668477(float f) {
      C_43718703 sr = new C_43718703(MC.mc);
      MC.mc.f_19113424.setupOverlayRendering(sr);
      C_37925375.m_94088189();
      if (Config.isVignetteEnabled()) {
         this.m_77930904(MC.mc.f_28396371.m_95186532(f), sr);
      }

      this.disableVignette = true;
      HudBlurCompositor.beginHudCapture();
      super.m_94668477(f);
      this.disableVignette = false;

      try {
         if (ClientManagers.moduleManager.hotbar.isToggled() && ClientManagers.moduleManager.hotbar.armor.getValue()) {
            GL11.glPushMatrix();
            GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
            GL11.glScaled(ClientManagers.moduleManager.hotbar.hotbarScale.getValue(), ClientManagers.moduleManager.hotbar.hotbarScale.getValue(), 1.0);
            GL11.glTranslated(0.0, ClientManagers.moduleManager.hotbar.getInventoryHudYOffset(), 0.0);
            C_43718703 sr2 = Ctors.new_Window(
               MC.mc.f_31800787 * (1.0 / ClientManagers.moduleManager.hotbar.hotbarScale.getValue()),
               MC.mc.f_74192110 * (1.0 / ClientManagers.moduleManager.hotbar.hotbarScale.getValue()),
               (int)ClientManagers.moduleManager.hotbar.hotbarScale.getValue()
            );
            this.drawArmorHud(sr2);
            GL11.glPopMatrix();
         }

         if (ClientManagers.moduleManager.oldNotification.isToggled()) {
            ClientManagers.moduleManager.oldNotification.renderNotifications(f);
         }

         if (ClientManagers.moduleManager.fovArrows.isToggled()) {
            BlurShadowManager.enableOneShotPass(
               ClientManagers.moduleManager.fovArrows.blurShadowSettings.isBlurActive(),
               ClientManagers.moduleManager.fovArrows.blurShadowSettings.isShadowActive()
            );
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderNotificationsPass(shaderRenderPass));
         }
      } catch (Exception e) {
      }

      HudBlurCompositor.compositeHud(sr, false, ClientManagers.moduleManager.crosshair.isToggled() ? () -> this.renderVanillaCrosshair(sr) : null);
   }

   private static void renderHelmetSlot(int n, int n2, boolean flag, ShaderRenderPass shaderRenderPass) {
      if (MC.mc.f_28396371.m_37372558(3) != null) {
         RenderUtil.renderItemIntoGuiElevated(MC.mc.f_28396371.m_37372558(3), n - 81, n2, flag);
      }
   }

   public static void drawHudStats(int n, int n2) {
      if (ClientManagers.moduleManager.hotbar.debugInformation.getValue()) {
         C_23014920 fontRendererObj = MC.mc.f_21497584;
         int n3 = ClientManagers.moduleManager.hotbar.otherPingCalculation.getValue()
            ? ServerPingUtil.getPing()
            : (
               MC.mc.m_55181026() != null && MC.mc.m_55181026().m_00890679(MC.mc.f_28396371.m_90846921()) != null
                  ? MC.mc.m_55181026().m_00890679(MC.mc.f_28396371.m_90846921()).m_77971615()
                  : 0
            );
         int n4 = ClientManagers.moduleManager.protector.isToggled()
            ? C_45510667.m_80489169(MC.mc.f_28396371.f_78826675) + ClientManagers.moduleManager.protector.getRandomXOffset()
            : C_45510667.m_80489169(MC.mc.f_28396371.f_78826675);
         int n5 = C_45510667.m_80489169(MC.mc.f_28396371.f_31030949);
         int n6 = ClientManagers.moduleManager.protector.isToggled()
            ? C_45510667.m_80489169(MC.mc.f_28396371.f_97691941) + ClientManagers.moduleManager.protector.getRandomZOffset()
            : C_45510667.m_80489169(MC.mc.f_28396371.f_97691941);
         float f = 15.0F;
         String str = "§fFPS: §7" + Minecraft.m_10005242() + "   §fPing: §7" + n3 + "   §fCPS: §7" + ClientManagers.moduleManager.hotbar.cps;
         if (n / 2.0F - 91.0F > fontRendererObj.m_09235706(str) + 6 + f) {
            fontRendererObj.drawStringNoColorFilter(str, (int)(6.0F + f), n2 - 20, Color.white.getRGB());
         } else {
            fontRendererObj.drawStringNoColorFilter("§fFPS: §7" + Minecraft.m_10005242() + "   §fPing: §7" + n3, (int)(6.0F + f), n2 - 20, Color.white.getRGB());
         }

         String str2 = "§fX: §7" + n4 + "  §fY: §7" + n5 + "  §fZ: §7" + n6 + "  §fBPS: §7" + ClientManagers.moduleManager.hotbar.blocksPerSecond;
         if (n / 2.0F - 91.0F > fontRendererObj.m_09235706(str2) + 6 + f) {
            fontRendererObj.drawStringNoColorFilter(str2, (int)(6.0F + f), n2 - 9, Color.white.getRGB());
         } else {
            fontRendererObj.drawStringNoColorFilter("§fX: §7" + n4 + "  §fY: §7" + n5 + "  §fZ: §7" + n6, (int)(6.0F + f), n2 - 9, Color.white.getRGB());
         }

         if (!ClientManagers.moduleManager.protector.isToggled() || !ClientManagers.moduleManager.protector.time.getValue()) {
            GregorianCalendar gregorianCalendar = new GregorianCalendar();
            String str3 = DateFormat.getDateInstance(2).format(gregorianCalendar.getTime());
            String str4 = DateFormat.getTimeInstance(3).format(gregorianCalendar.getTime());
            float stringWidth = fontRendererObj.m_09235706(str3);
            fontRendererObj.drawStringWithShadowOffset(str3, n - 10 - stringWidth, n2 - 1 - fontRendererObj.f_30706543, -570425345, true, 0.5F);
            fontRendererObj.drawStringWithShadowOffset(
               str4, (float)(n - 10 - fontRendererObj.m_09235706(str4) * 0.5 - stringWidth * 0.5), n2 - 11 - fontRendererObj.f_30706543, -570425345, true, 0.5F
            );
         }
      }
   }

   private void renderVanillaCrosshair(C_43718703 sr) {
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      MC.mc.m_65924382().m_69671809(f_01232700);
      C_37925375.m_94088189();
      if (this.m_54933694()
         && (
            MC.mc.f_58088711.f_33865429 < 1
               || ClientManagers.moduleManager.crosshair.isToggled() && ClientManagers.moduleManager.crosshair.thirdPerson.getValue()
         )) {
         C_37925375.m_55656894(775, 769, 1, 0);
         C_37925375.m_65692258();
         if (!ClientManagers.moduleManager.crosshair.isToggled() || ClientManagers.moduleManager.crosshair.defaultCrossHair.getValue()) {
            GL11.glPushMatrix();
            int scaledWidth = sr.m_39119333();
            int scaledHeight = sr.m_16103615();
            if (ClientManagers.moduleManager.crosshair.isToggled()) {
               GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
               GL11.glScaled(ClientManagers.moduleManager.crosshair.scale.getValue(), ClientManagers.moduleManager.crosshair.scale.getValue(), 1.0);
               C_43718703 sr2 = Ctors.new_Window(
                  MC.mc.f_31800787 * (1.0 / ClientManagers.moduleManager.crosshair.scale.getValue()),
                  MC.mc.f_74192110 * (1.0 / ClientManagers.moduleManager.crosshair.scale.getValue()),
                  (int)ClientManagers.moduleManager.crosshair.scale.getValue()
               );
               scaledWidth = sr2.m_39119333();
               scaledHeight = sr2.m_16103615();
            }

            this.m_66359748(scaledWidth / 2 - 7, scaledHeight / 2 - 7, 0, 0, 16, 16);
            GL11.glPopMatrix();
         }

         C_37925375.m_38257475(1.0F, 1.0F, 1.0F);
      }
   }

   public static void drawCustomCrosshair(C_43718703 sr) {
      GL11.glScaled(1.0 / sr.m_51467571(), 1.0 / sr.m_51467571(), 1.0);
      double d = MC.mc.m_17688331().f_18064323 / 2.0;
      double d2 = MC.mc.m_17688331().f_76989541 / 2.0;
      int value = (int)ClientManagers.moduleManager.crosshair.width.getValue();
      int value2 = (int)ClientManagers.moduleManager.crosshair.length.getValue();
      int value3 = (int)ClientManagers.moduleManager.crosshair.margin.getValue();
      int colorInt = ClientManagers.moduleManager.crosshair.color2.getColorInt(0);
      if (value % 2 == 0) {
         value /= 2;
         RenderUtil.drawRect(d - value, d2 + value3 + value2, d + value, d2 + value3, colorInt);
         if (!ClientManagers.moduleManager.crosshair.tStyle.getValue()) {
            RenderUtil.drawRect(d - value, d2 - value3 - value2, d + value, d2 - value3, colorInt);
         }

         RenderUtil.drawRect(d + value3, d2 + value, d + value3 + value2, d2 - value, colorInt);
         RenderUtil.drawRect(d - value3 - value2, d2 + value, d - value3, d2 - value, colorInt);
         if (ClientManagers.moduleManager.crosshair.dot.getValue()) {
            RenderUtil.drawRect(d - value, d2 + value, d + value, d2 - value, colorInt);
         }
      } else {
         value = (value - 1) / 2;
         double d3 = d - 1.0 - value;
         double d4 = d2 + value3 + value2;
         double d5 = d + value;
         double d6 = d2 + value3 + (value3 > 0 ? -1 : 0);
         RenderUtil.drawRect(d3, d4, d5, d6, colorInt);
         if (!ClientManagers.moduleManager.crosshair.tStyle.getValue()) {
            d3 = d - 1.0 - value;
            double d9 = d2 - value3 - value2 - 1.0;
            d5 = d + value;
            d6 = d2 - value3;
            RenderUtil.drawRect(d3, d9, d5, d6, colorInt);
         }

         RenderUtil.drawRect(d + value3 + (value3 > 0 ? -1 : 0), d2 + value, d + value3 + value2, d2 - value - 1.0, colorInt);
         RenderUtil.drawRect(d - value3 - value2 - 1.0, d2 + value, d - value3, d2 - value - 1.0, colorInt);
         if (ClientManagers.moduleManager.crosshair.dot.getValue()) {
            RenderUtil.drawRect(d - 1.0 - value, d2 + value, d + value, d2 - 1.0 - value, colorInt);
         }
      }

      GL11.glScaled(sr.m_51467571(), sr.m_51467571(), 1.0);
   }

   private static void renderLeggingsSlot(int n, int n2, boolean flag, ShaderRenderPass shaderRenderPass) {
      if (MC.mc.f_28396371.m_37372558(1) != null) {
         RenderUtil.renderItemIntoGuiElevated(MC.mc.f_28396371.m_37372558(1), n - 41, n2, flag);
      }
   }

   private void drawArmorHud(C_43718703 sr) {
      C_37925375.m_33736929();
      int n = sr.m_16103615() - 56;
      int n2 = sr.m_39119333() / 2 + 91;
      boolean value = ClientManagers.moduleManager.hotbar.armorDurability.getValue();
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderHelmetSlot(n2, n, value, shaderRenderPass));
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> renderChestplateSlot(n2, n, value, shaderRenderPass2));
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass3 -> renderLeggingsSlot(n2, n, value, shaderRenderPass3));
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass4 -> {
         if (MC.mc.f_28396371.m_37372558(0) != null) {
            RenderUtil.renderItemIntoGuiElevated(MC.mc.f_28396371.m_37372558(0), n2 - 21, n, value);
         }
      });
   }

   public void m_74507790() {
      super.m_74507790();

      try {
         if (ClientManagers.moduleManager.fovArrows.isToggled()) {
            ClientManagers.moduleManager.fovArrows.updateTargetPlayers();
         }
      } catch (Exception e) {
      }
   }

   public GuiIngameHook(Minecraft mc2) {
      super(mc2);
      this.augustusTexture = null;
      this.augustusTexture2 = new C_22168528("augustus", "pictures/augustus.png");
      this.augustusTexture = new C_22168528("augustus", "pictures/amogus.png");
      hudFont = new CustomFontUtil("Verdana", 16);
   }

   private static void renderNotificationsPass(ShaderRenderPass shaderRenderPass) {
      ClientManagers.moduleManager.fovArrows.renderArrowsPass(shaderRenderPass);
   }

   private static void renderChestplateSlot(int n, int n2, boolean flag, ShaderRenderPass shaderRenderPass) {
      if (MC.mc.f_28396371.m_37372558(2) != null) {
         RenderUtil.renderItemIntoGuiElevated(MC.mc.f_28396371.m_37372558(2), n - 61, n2, flag);
      }
   }
}
