package net.augustus.ui.proxy;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.render.RenderUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.animation.EasingType;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.network.ProxyEntry;
import net.minecraft.client.render.TextRenderer;
import org.lwjgl.opengl.GL11;

public class ProxyListEntry implements MC {
   private boolean hovered;
   private final TimeHelper timeHelper = new TimeHelper();
   private boolean selected;
   private int renderY;
   private int renderHeight;
   private int renderWidth;
   private final ProxyEntry proxyEntry;
   private final AnimationUtil hoverAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
   private int renderX;

   public boolean isHovered() {
      return this.hovered;
   }

   public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, boolean flag) {
      this.renderX = n3;
      this.renderY = n4;
      this.renderWidth = n5;
      this.renderHeight = n6;
      this.selected = flag;
      TextRenderer fontRendererObj = mc.textRenderer;
      float f = n5 / 2.0F;
      float f2 = n6 / 2.0F;
      float f3 = n3 + f;
      float f4 = n4 + f2;
      GL11.glPushMatrix();
      boolean isHovered = RenderUtil.isHovered(n3, n4, n5, n6, n, n2);
      if (this.hovered != isHovered) {
         this.hoverAnimation.start(100, EasingType.easeInSine, isHovered ? 1 : 0, false);
      }

      float f5 = (float)(1.0 - this.hoverAnimation.getEasedProgress() * 0.02F);
      GL11.glScaled(f5, f5, 0.0);
      f3 /= f5;
      f4 /= f5;
      this.hovered = isHovered;
      RenderUtil.drawRect((double)(f3 - f), (double)(f4 - f2), (double)(f3 + f), (double)(f4 + f2), new Color(0, 0, 0, flag ? 200 : 100).getRGB());
      GL11.glScaled(1.0F / f5, 1.0F / f5, 0.0);
      ProxyEntry proxy = Augustus.getInstance().getProxy();
      StringBuilder sb2 = new StringBuilder();
      short s = 923;
      StringBuilder sb = sb2.append("§7IP: ");
      String str;
      if (proxy != null) {
         if (proxy.matches(this.proxyEntry)) {
            str = "§a";
         } else {
            str = this.isFavorite() ? "§6" : "§f";
         }
      } else {
         str = this.isFavorite() ? "§6" : "§f";
      }

      fontRendererObj.drawString(sb.append(str).append(this.proxyEntry.getHost()).toString(), n3 + 5.5F, n4 + 3.5F, Color.white.getRGB());
      StringBuilder sb3 = new StringBuilder();
      short s2 = 29509;
      StringBuilder sb4 = sb3.append("§7Port: ");
      if (this.isFavorite()) {
         str = "§6";
      } else {
         short s3 = 23372;
         str = "§f";
      }

      fontRendererObj.drawString(
         sb4.append(str).append(this.proxyEntry.getPort()).toString(), n3 + 5.5F, n4 + 7.0F + fontRendererObj.fontHeight, Color.white.getRGB()
      );
      StringBuilder sb5 = new StringBuilder();
      short s4 = 1778;
      sb5 = sb5.append("§7Ping: ");
      String str2;
      if (this.isFavorite()) {
         str2 = "§6";
      } else {
         short s5 = 23372;
         str2 = "§f";
      }

      String str3 = sb5.append(str2).append(this.proxyEntry.getPing()).toString();
      fontRendererObj.drawString(str3, n3 + (n5 - fontRendererObj.getWidth(str3) - 5.5F), n4 + 3.5F, Color.white.getRGB());
      GL11.glPopMatrix();
   }

   public void setFavorite(boolean favorite) {
      this.proxyEntry.setMarked(favorite);
   }

   public TimeHelper getTimeHelper() {
      return this.timeHelper;
   }

   public ProxyListEntry(ProxyEntry proxyEntry2) {
      this.proxyEntry = proxyEntry2;
   }

   public int getRenderHeight() {
      return this.renderHeight;
   }

   public int getRenderY() {
      return this.renderY;
   }

   public boolean isFavorite() {
      return this.proxyEntry.isMarked();
   }

   public void mouseClicked(int n, int n2, int n3, ProxyManagerScreen proxyManagerScreen) {
      if (n3 == 0 && RenderUtil.isHovered(this.renderX, this.renderY, this.renderWidth, this.renderHeight, n, n2)) {
         if (KeyboardInputUtil.isKeyDown(157) || KeyboardInputUtil.isKeyDown(29)) {
            this.setFavorite(!this.isFavorite());
            return;
         }

         if (!this.timeHelper.reached(250L)) {
            String str = this.proxyEntry.getHost()
               + ":"
               + this.proxyEntry.getPort()
               + (
                  !this.proxyEntry.getUsername().equals("")
                     ? ":" + this.proxyEntry.getUsername() + (!this.proxyEntry.getPassword().equals("") ? ":" + this.proxyEntry.getPassword() : "")
                     : ""
               );
            proxyManagerScreen.connectToProxy(str, true);
         }

         this.timeHelper.reset();
      }
   }

   public ProxyEntry getProxyEntry() {
      return this.proxyEntry;
   }

   public boolean isSelected() {
      return this.selected;
   }

   public int getRenderWidth() {
      return this.renderWidth;
   }

   public int getRenderX() {
      return this.renderX;
   }

   public AnimationUtil getHoverAnimation() {
      return this.hoverAnimation;
   }
}
