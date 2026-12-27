package net.augustus.ui;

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
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import fr.augustusfabric.compat.optifine.Config;
import org.lwjgl.opengl.GL11;

public class GuiIngameHook extends GameGui implements MC {
   private boolean overlayFadeActive = false;
   private int overlayCounter = 0;
   public static CustomFontUtil hudFont;
   public static float hudTopOffsetY = 0.0F;
   private Identifier augustusTexture;
   public static float arrayListBottomY;
   private final ColorUtil colorUtil = new ColorUtil();
   private Identifier augustusTexture2 = null;

   @Override
   public void render(float f) {
      Window sr = new Window(MC.mc);
      MC.mc.gameRenderer.setupOverlayRendering(sr);
      GlStateManager.enableBlend();
      if (Config.isVignetteEnabled()) {
         this.renderVignette(MC.mc.player.getBrightness(f), sr);
      }

      this.disableVignette = true;
      HudBlurCompositor.beginHudCapture();
      super.render(f);
      this.disableVignette = false;

      try {
         if (ClientManagers.moduleManager.hotbar.isToggled() && ClientManagers.moduleManager.hotbar.armor.getValue()) {
            GL11.glPushMatrix();
            GL11.glScaled(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0);
            GL11.glScaled(ClientManagers.moduleManager.hotbar.hotbarScale.getValue(), ClientManagers.moduleManager.hotbar.hotbarScale.getValue(), 1.0);
            GL11.glTranslated(0.0, ClientManagers.moduleManager.hotbar.getInventoryHudYOffset(), 0.0);
            Window sr2 = new Window(
               MC.mc.width * (1.0 / ClientManagers.moduleManager.hotbar.hotbarScale.getValue()),
               MC.mc.height * (1.0 / ClientManagers.moduleManager.hotbar.hotbarScale.getValue()),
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
      } catch (Exception var4) {
      }

      // Port Fabric : sans le module Crosshair, le viseur (vanilla ou PolyCrosshair) est déjà dessiné par GameGui.render.
      HudBlurCompositor.compositeHud(sr, false, ClientManagers.moduleManager.crosshair.isToggled() ? () -> this.renderVanillaCrosshair(sr) : null);
   }

   private static void renderHelmetSlot(int n, int n2, boolean flag, ShaderRenderPass shaderRenderPass) {
      if (MC.mc.player.getArmor(3) != null) {
         RenderUtil.renderItemIntoGuiElevated(MC.mc.player.getArmor(3), n - 81, n2, flag);
      }
   }

   public static void drawHudStats(int n, int n2) {
      if (ClientManagers.moduleManager.hotbar.debugInformation.getValue()) {
         TextRenderer fontRendererObj = MC.mc.textRenderer;
         int n3 = ClientManagers.moduleManager.hotbar.otherPingCalculation.getValue()
            ? ServerPingUtil.getPing()
            : (
               MC.mc.getNetworkHandler() != null && MC.mc.getNetworkHandler().getOnlinePlayer(MC.mc.player.getUuid()) != null
                  ? MC.mc.getNetworkHandler().getOnlinePlayer(MC.mc.player.getUuid()).getPing()
                  : 0
            );
         int n4 = ClientManagers.moduleManager.protector.isToggled()
            ? MathHelper.floor(MC.mc.player.x) + ClientManagers.moduleManager.protector.getRandomXOffset()
            : MathHelper.floor(MC.mc.player.x);
         int n5 = MathHelper.floor(MC.mc.player.y);
         int n6 = ClientManagers.moduleManager.protector.isToggled()
            ? MathHelper.floor(MC.mc.player.z) + ClientManagers.moduleManager.protector.getRandomZOffset()
            : MathHelper.floor(MC.mc.player.z);
         float f = 15.0F;
         String str = "§fFPS: §7" + Minecraft.getCurrentFps() + "   §fPing: §7" + n3 + "   §fCPS: §7" + ClientManagers.moduleManager.hotbar.cps;
         if (n / 2.0F - 91.0F > fontRendererObj.getWidth(str) + 6 + f) {
            fontRendererObj.drawStringNoColorFilter(str, (int)(6.0F + f), n2 - 20, Color.white.getRGB());
         } else {
            fontRendererObj.drawStringNoColorFilter(
               "§fFPS: §7" + Minecraft.getCurrentFps() + "   §fPing: §7" + n3, (int)(6.0F + f), n2 - 20, Color.white.getRGB()
            );
         }

         String str2 = "§fX: §7" + n4 + "  §fY: §7" + n5 + "  §fZ: §7" + n6 + "  §fBPS: §7" + ClientManagers.moduleManager.hotbar.blocksPerSecond;
         if (n / 2.0F - 91.0F > fontRendererObj.getWidth(str2) + 6 + f) {
            fontRendererObj.drawStringNoColorFilter(str2, (int)(6.0F + f), n2 - 9, Color.white.getRGB());
         } else {
            fontRendererObj.drawStringNoColorFilter("§fX: §7" + n4 + "  §fY: §7" + n5 + "  §fZ: §7" + n6, (int)(6.0F + f), n2 - 9, Color.white.getRGB());
         }

         if (!ClientManagers.moduleManager.protector.isToggled() || !ClientManagers.moduleManager.protector.time.getValue()) {
            GregorianCalendar gregorianCalendar = new GregorianCalendar();
            String str3 = DateFormat.getDateInstance(2).format(gregorianCalendar.getTime());
            String str4 = DateFormat.getTimeInstance(3).format(gregorianCalendar.getTime());
            float stringWidth = fontRendererObj.getWidth(str3);
            fontRendererObj.drawStringWithShadowOffset(str3, n - 10 - stringWidth, n2 - 1 - fontRendererObj.fontHeight, -570425345, true, 0.5F);
            fontRendererObj.drawStringWithShadowOffset(
               str4, (float)(n - 10 - fontRendererObj.getWidth(str4) * 0.5 - stringWidth * 0.5), n2 - 11 - fontRendererObj.fontHeight, -570425345, true, 0.5F
            );
         }
      }
   }

   private void renderVanillaCrosshair(Window sr) {
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      MC.mc.getTextureManager().bind(ICONS_LOCATION);
      GlStateManager.enableBlend();
      if (this.hasCrosshair()
         && (
            MC.mc.options.perspective < 1
               || ClientManagers.moduleManager.crosshair.isToggled() && ClientManagers.moduleManager.crosshair.thirdPerson.getValue()
         )) {
         GlStateManager.blendFuncSeparate(775, 769, 1, 0);
         GlStateManager.enableAlphaTest();
         if (!ClientManagers.moduleManager.crosshair.isToggled() || ClientManagers.moduleManager.crosshair.defaultCrossHair.getValue()) {
            GL11.glPushMatrix();
            int scaledWidth = sr.getWidth();
            int scaledHeight = sr.getHeight();
            if (ClientManagers.moduleManager.crosshair.isToggled()) {
               GL11.glScaled(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0);
               GL11.glScaled(ClientManagers.moduleManager.crosshair.scale.getValue(), ClientManagers.moduleManager.crosshair.scale.getValue(), 1.0);
               Window sr2 = new Window(
                  MC.mc.width * (1.0 / ClientManagers.moduleManager.crosshair.scale.getValue()),
                  MC.mc.height * (1.0 / ClientManagers.moduleManager.crosshair.scale.getValue()),
                  (int)ClientManagers.moduleManager.crosshair.scale.getValue()
               );
               scaledWidth = sr2.getWidth();
               scaledHeight = sr2.getHeight();
            }

            this.drawTexture(scaledWidth / 2 - 7, scaledHeight / 2 - 7, 0, 0, 16, 16);
            GL11.glPopMatrix();
         }

         GlStateManager.color3f(1.0F, 1.0F, 1.0F);
      }
   }

   public static void drawCustomCrosshair(Window sr) {
      GL11.glScaled(1.0 / sr.getScale(), 1.0 / sr.getScale(), 1.0);
      double d = MC.mc.getRenderTarget().viewWidth / 2.0;
      double d2 = MC.mc.getRenderTarget().viewHeight / 2.0;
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
         double d7 = d5;
         double d8 = d4;
         RenderUtil.drawRect(d3, d8, d7, d6, colorInt);
         if (!ClientManagers.moduleManager.crosshair.tStyle.getValue()) {
            d3 = d - 1.0 - value;
            double d9 = d2 - value3 - value2 - 1.0;
            d5 = d + value;
            d6 = d2 - value3;
            d7 = d5;
            d8 = d9;
            RenderUtil.drawRect(d3, d8, d7, d6, colorInt);
         }

         RenderUtil.drawRect(d + value3 + (value3 > 0 ? -1 : 0), d2 + value, d + value3 + value2, d2 - value - 1.0, colorInt);
         RenderUtil.drawRect(d - value3 - value2 - 1.0, d2 + value, d - value3, d2 - value - 1.0, colorInt);
         if (ClientManagers.moduleManager.crosshair.dot.getValue()) {
            RenderUtil.drawRect(d - 1.0 - value, d2 + value, d + value, d2 - 1.0 - value, colorInt);
         }
      }

      GL11.glScaled(sr.getScale(), sr.getScale(), 1.0);
   }

   private static void renderLeggingsSlot(int n, int n2, boolean flag, ShaderRenderPass shaderRenderPass) {
      if (MC.mc.player.getArmor(1) != null) {
         RenderUtil.renderItemIntoGuiElevated(MC.mc.player.getArmor(1), n - 41, n2, flag);
      }
   }

   private void drawArmorHud(Window sr) {
      GlStateManager.enableTexture();
      int n = sr.getHeight() - 56;
      int n2 = sr.getWidth() / 2 + 91;
      boolean value = ClientManagers.moduleManager.hotbar.armorDurability.getValue();
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderHelmetSlot(n2, n, value, shaderRenderPass));
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> renderChestplateSlot(n2, n, value, shaderRenderPass2));
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass3 -> renderLeggingsSlot(n2, n, value, shaderRenderPass3));
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.hotbar.armorShadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass4 -> {
         if (MC.mc.player.getArmor(0) != null) {
            RenderUtil.renderItemIntoGuiElevated(MC.mc.player.getArmor(0), n2 - 21, n, value);
         }
      });
   }

   @Override
   public void tick() {
      super.tick();

      try {
         if (ClientManagers.moduleManager.fovArrows.isToggled()) {
            ClientManagers.moduleManager.fovArrows.updateTargetPlayers();
         }
      } catch (Exception var2) {
      }
   }

   public GuiIngameHook(Minecraft mc2) {
      super(mc2);
      this.augustusTexture = null;
      this.augustusTexture2 = new Identifier("augustus", "pictures/augustus.png");
      this.augustusTexture = new Identifier("augustus", "pictures/amogus.png");
      hudFont = new CustomFontUtil("Verdana", 16);
   }

   private static void renderNotificationsPass(ShaderRenderPass shaderRenderPass) {
      ClientManagers.moduleManager.fovArrows.renderArrowsPass(shaderRenderPass);
   }

   private static void renderChestplateSlot(int n, int n2, boolean flag, ShaderRenderPass shaderRenderPass) {
      if (MC.mc.player.getArmor(2) != null) {
         RenderUtil.renderItemIntoGuiElevated(MC.mc.player.getArmor(2), n - 61, n2, flag);
      }
   }
}
