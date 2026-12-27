package net.augustus.ui.widgets;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import net.augustus.Augustus;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.render.RenderUtil;
import net.augustus.ui.menu.ContextMenuItem;
import net.augustus.ui.menu.QuickMenuBuilder;
import net.augustus.ui.sidebar.HeaderSidebarItem;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.animation.EasingType;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.render.Window;
import org.lwjgl.input.Mouse;

public final class QuickActionsSidebar implements MC {
   private ScrollBar scrollBar;
   private final List menuItems;
   private static final int BACKGROUND_COLOR = -939524096;
   private static final int HORIZONTAL_PADDING = 20;
   private boolean expanded;
   public boolean visible;
   private static final int ITEM_MARGIN = 2;
   private AnimationUtil slideAnimation;
   private int sidebarWidth;

   public QuickActionsSidebar(List list) {
      this.menuItems = list;
   }

   public void initSidebar() {
      Window sr = new Window(mc);
      this.scrollBar = new ScrollBar(mc.textRenderer.fontHeight + 1);
      this.scrollBar.setBounds(sr.getWidth() - 4, 0, sr.getWidth() - 2, sr.getHeight());
      List list = this.collectDisplayLines();
      this.scrollBar.setItemCount(list.size());
      this.sidebarWidth = 0;

      for (String str : (Iterable<String>)(Iterable)list) {
         this.sidebarWidth = 20 + Math.max(this.sidebarWidth - 20, mc.textRenderer.getWidth(str));
      }

      this.sidebarWidth += 4;
      this.slideAnimation = new AnimationUtil(sr.getWidth(), 0.0F, sr.getWidth() - this.sidebarWidth, 0.0F);
   }

   public boolean handleMouseWheel() {
      boolean flag = this.visible && Mouse.getX() > new Window(mc).getWidth() - this.sidebarWidth;
      if (flag) {
         this.scrollBar.handleMouseWheel();
      }

      return flag;
   }

   private void updateSlideState(int n) {
      int scaledWidth = new Window(mc).getWidth();
      this.slideAnimation.setBounds(scaledWidth, 0.0F, scaledWidth - this.sidebarWidth, 0.0F);
      if (!(n > Math.max(this.slideAnimation.updateX(), scaledWidth - this.sidebarWidth)) && n <= scaledWidth - 40) {
         if (this.expanded) {
            this.slideAnimation.start(200, EasingType.easeOutQuad, 0, false);
         }

         this.expanded = false;
      } else {
         if (!this.expanded) {
            this.slideAnimation.start(200, EasingType.easeInQuad, 1, false);
         }

         this.expanded = true;
      }

      this.visible = this.slideAnimation.getEasedProgress() > 0.0;
   }

   public static QuickMenuBuilder builder() {
      return new QuickMenuBuilder();
   }

   private ContextMenuItem findItemByText(String str) {
      for (ContextMenuItem contextMenuItem : (Iterable<ContextMenuItem>)(Iterable)this.menuItems) {
         String displayText = contextMenuItem.getDisplayText();
         if (displayText != null && displayText.equals(str)) {
            return contextMenuItem;
         }

         Set displayOptions = contextMenuItem.getDisplayOptions();
         if (displayOptions != null && displayOptions.contains(str)) {
            return contextMenuItem;
         }
      }

      return null;
   }

   public void mouseClickMove(int n, int n2) {
      double d = n2;
      this.scrollBar.handleMouseDrag(d);
   }

   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (!this.visible) {
         return false;
      }

      double d = mouseX;
      double d3 = mouseY;
      this.scrollBar.handleMouseClick(d, d3);
      Window sr = new Window(mc);
      int clampedScrollOffset = (int)this.scrollBar.getClampedScrollOffset();

      for (String str : (Iterable<String>)(Iterable)this.collectDisplayLines()) {
         boolean flag = mouseX >= sr.getWidth() - this.sidebarWidth - 2
            && mouseX < sr.getWidth() - 4
            && mouseY >= clampedScrollOffset - 1
            && mouseY <= clampedScrollOffset + mc.textRenderer.fontHeight - 1;
         if (flag) {
            ContextMenuItem contextMenuItem = this.findItemByText(str);
            if (contextMenuItem != null) {
               ClientSettings.playButtonClickSound();
               contextMenuItem.onClick(str);
               return true;
            }
         }

         clampedScrollOffset += mc.textRenderer.fontHeight + 1;
      }

      return false;
   }

   public void drawSidebar(int n, int n2, float f) {
      this.updateSlideState(n);
      int n3 = (int)this.slideAnimation.updateX();
      Window sr = new Window(mc);
      if (!this.visible) {
         mc.textRenderer.drawWithShadow("§l->", n3 - mc.textRenderer.getWidth("§l->"), sr.getHeight() / 2.0F - mc.textRenderer.fontHeight / 2.0F, -1);
      } else {
         int n4 = sr.getWidth() - n3;
         RenderUtil.drawRect(n3, 0, sr.getWidth(), sr.getHeight(), -939524096);
         int clampedScrollOffset = (int)this.scrollBar.getClampedScrollOffset();

         for (String str : (Iterable<String>)(Iterable)this.collectDisplayLines()) {
            ContextMenuItem contextMenuItem = this.findItemByText(str);
            boolean flag = n >= sr.getWidth() - this.sidebarWidth - 2
               && n < sr.getWidth() - 4
               && n2 >= clampedScrollOffset - 1
               && n2 <= clampedScrollOffset + mc.textRenderer.fontHeight - 1;
            int n5 = flag ? -4144960 : -1;
            if (contextMenuItem != null && contextMenuItem.isCentered()) {
               int n6 = n3 + this.sidebarWidth / 2 - mc.textRenderer.getWidth(str) / 2 - 2;
               mc.textRenderer
                  .drawWithShadow(str, n6, clampedScrollOffset, contextMenuItem instanceof HeaderSidebarItem ? Augustus.getInstance().getClientColor() : n5);
            } else {
               mc.textRenderer.drawWithShadow(str, n3 + 2, clampedScrollOffset, n5);
            }

            clampedScrollOffset += mc.textRenderer.fontHeight + 1;
         }

         if (n4 >= this.sidebarWidth - 2) {
            this.scrollBar.updateAndDraw();
         }
      }
   }

   private List collectDisplayLines() {
      LinkedList list = new LinkedList();

      for (ContextMenuItem contextMenuItem : (Iterable<ContextMenuItem>)(Iterable)this.menuItems) {
         Set displayOptions = contextMenuItem.getDisplayOptions();
         if (displayOptions != null) {
            list.addAll(displayOptions);
         } else {
            list.add(contextMenuItem.getDisplayText());
         }
      }

      return list;
   }
}
