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
import net.minecraft.unmapped.C_43718703;
import org.lwjgl.input.Mouse;

public final class QuickActionsSidebar implements MC {
   private ScrollBar scrollBar;
   private final List<ContextMenuItem> menuItems;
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
      C_43718703 sr = new C_43718703(mc);
      this.scrollBar = new ScrollBar(mc.f_21497584.f_30706543 + 1);
      this.scrollBar.setBounds(sr.m_39119333() - 4, 0, sr.m_39119333() - 2, sr.m_16103615());
      List<String> list = this.collectDisplayLines();
      this.scrollBar.setItemCount(list.size());
      this.sidebarWidth = 0;

      for (String str : list) {
         this.sidebarWidth = 20 + Math.max(this.sidebarWidth - 20, mc.f_21497584.m_09235706(str));
      }

      this.sidebarWidth += 4;
      this.slideAnimation = new AnimationUtil(sr.m_39119333(), 0.0F, sr.m_39119333() - this.sidebarWidth, 0.0F);
   }

   public boolean handleMouseWheel() {
      boolean flag = this.visible && Mouse.getX() > new C_43718703(mc).m_39119333() - this.sidebarWidth;
      if (flag) {
         this.scrollBar.handleMouseWheel();
      }

      return flag;
   }

   private void updateSlideState(int n) {
      int scaledWidth = new C_43718703(mc).m_39119333();
      this.slideAnimation.setBounds(scaledWidth, 0.0F, scaledWidth - this.sidebarWidth, 0.0F);
      if (!(n > Math.max(this.slideAnimation.updateX(), (float)(scaledWidth - this.sidebarWidth))) && n <= scaledWidth - 40) {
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
      for (ContextMenuItem contextMenuItem : this.menuItems) {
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
      } else {
         double d = mouseX;
         double d3 = mouseY;
         this.scrollBar.handleMouseClick(d, d3);
         C_43718703 sr = new C_43718703(mc);
         int clampedScrollOffset = (int)this.scrollBar.getClampedScrollOffset();

         for (String str : this.collectDisplayLines()) {
            boolean flag = mouseX >= sr.m_39119333() - this.sidebarWidth - 2
               && mouseX < sr.m_39119333() - 4
               && mouseY >= clampedScrollOffset - 1
               && mouseY <= clampedScrollOffset + mc.f_21497584.f_30706543 - 1;
            if (flag) {
               ContextMenuItem contextMenuItem = this.findItemByText(str);
               if (contextMenuItem != null) {
                  ClientSettings.playButtonClickSound();
                  contextMenuItem.onClick(str);
                  return true;
               }
            }

            clampedScrollOffset += mc.f_21497584.f_30706543 + 1;
         }

         return false;
      }
   }

   public void drawSidebar(int n, int n2, float f) {
      this.updateSlideState(n);
      int n3 = (int)this.slideAnimation.updateX();
      C_43718703 sr = new C_43718703(mc);
      if (!this.visible) {
         mc.f_21497584.m_27673420("§l->", n3 - mc.f_21497584.m_09235706("§l->"), sr.m_16103615() / 2.0F - mc.f_21497584.f_30706543 / 2.0F, -1);
      } else {
         int n4 = sr.m_39119333() - n3;
         RenderUtil.drawRect(n3, 0, sr.m_39119333(), sr.m_16103615(), -939524096);
         int clampedScrollOffset = (int)this.scrollBar.getClampedScrollOffset();

         for (String str : this.collectDisplayLines()) {
            ContextMenuItem contextMenuItem = this.findItemByText(str);
            boolean flag = n >= sr.m_39119333() - this.sidebarWidth - 2
               && n < sr.m_39119333() - 4
               && n2 >= clampedScrollOffset - 1
               && n2 <= clampedScrollOffset + mc.f_21497584.f_30706543 - 1;
            int n5 = flag ? -4144960 : -1;
            if (contextMenuItem != null && contextMenuItem.isCentered()) {
               int n6 = n3 + this.sidebarWidth / 2 - mc.f_21497584.m_09235706(str) / 2 - 2;
               mc.f_21497584
                  .m_27673420(str, n6, clampedScrollOffset, contextMenuItem instanceof HeaderSidebarItem ? Augustus.getInstance().getClientColor() : n5);
            } else {
               mc.f_21497584.m_27673420(str, n3 + 2, clampedScrollOffset, n5);
            }

            clampedScrollOffset += mc.f_21497584.f_30706543 + 1;
         }

         if (n4 >= this.sidebarWidth - 2) {
            this.scrollBar.updateAndDraw();
         }
      }
   }

   private List<String> collectDisplayLines() {
      LinkedList list = new LinkedList();

      for (ContextMenuItem contextMenuItem : this.menuItems) {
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
