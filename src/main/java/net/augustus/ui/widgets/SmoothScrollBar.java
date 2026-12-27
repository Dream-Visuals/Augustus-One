package net.augustus.ui.widgets;

import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.render.RenderUtil;
import net.augustus.utils.input.KeyboardInputUtil;
import net.minecraft.unmapped.C_45510667;

public class SmoothScrollBar {
   private int lastDragMouseX;
   private boolean dragging;
   private int lastDragMouseY;
   private double scrollVelocity;
   private double pendingScrollAmount;
   private boolean vertical;
   private long lastFrameNanos;
   private int thumbTopY;
   private int thumbBottomY;
   private boolean wasDragging;
   private int thumbRightX;
   private boolean visible;
   private int thumbLeftX;
   private double subpixelRemainder = 0.0;

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (this.visible && mouseButton == 0 && RenderUtil.isPointInBounds(mouseX, mouseY, this.thumbLeftX, this.thumbTopY, this.thumbRightX, this.thumbBottomY)) {
         this.dragging = true;
         this.lastDragMouseX = mouseX;
         this.lastDragMouseY = mouseY;
      }
   }

   public int updateScrollOffset(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10) {
      int n11 = n3 - n2;
      if (n <= n11) {
         this.pendingScrollAmount = 0.0;
         return 0;
      } else {
         int n12 = Math.round(Augustus.getInstance().getMouseWheelTracker().lastDelta / 3.0F);
         if (!RenderUtil.isHovered(n5, n6, n7, n8, n9, n10) || KeyboardInputUtil.isCtrlDown()) {
            n12 = 0;
         }

         if (this.dragging != this.wasDragging) {
            this.subpixelRemainder = 0.0;
         }

         if (this.dragging) {
            if (this.vertical) {
               double d = (this.lastDragMouseY - n10) * ((double)n / n11);
               n12 = (int)(d + this.subpixelRemainder);
               this.subpixelRemainder += d - n12;
               this.lastDragMouseY = n10;
            } else {
               double d2 = (this.lastDragMouseX - n9) * ((double)n / n11);
               n12 = (int)(d2 + this.subpixelRemainder);
               this.subpixelRemainder += d2 - n12;
               this.lastDragMouseX = n9;
            }
         }

         this.pendingScrollAmount += n12;
         if (n12 != 0) {
            this.scrollVelocity = Math.abs(this.pendingScrollAmount / 200.0);
         }

         long l = System.nanoTime() - this.lastFrameNanos;
         long pendingScrollAmount2 = (long)this.pendingScrollAmount;
         double d3 = C_45510667.m_07556073(pendingScrollAmount2, -this.scrollVelocity * (l / 1000000.0), this.scrollVelocity * (l / 1000000.0));
         pendingScrollAmount2 = (long)(d3 + this.subpixelRemainder);
         if (!this.dragging) {
            this.subpixelRemainder += d3 - pendingScrollAmount2;
         }

         this.lastFrameNanos = System.nanoTime();
         int n13 = n - n11;
         if (this.dragging) {
            pendingScrollAmount2 = (long)this.pendingScrollAmount;
            d3 = this.pendingScrollAmount;
         }

         int n14 = (int)pendingScrollAmount2;
         pendingScrollAmount2 = C_45510667.m_42950628((int)(n4 + pendingScrollAmount2), -n13, 0) - n4;
         this.pendingScrollAmount = n14 != pendingScrollAmount2 ? 0.0 : this.pendingScrollAmount - d3;
         if (pendingScrollAmount2 != n14 && n12 != 0) {
            this.resetPendingScroll();
         }

         this.wasDragging = this.dragging;
         return (int)(n4 + pendingScrollAmount2);
      }
   }

   public void resetPendingScroll() {
      this.pendingScrollAmount = 0.0;
   }

   public void mouseReleased(int mouseX, int mouseY, int state) {
      this.dragging = false;
      if (this.visible) {
      }
   }

   public SmoothScrollBar() {
      this.vertical = false;
   }

   public boolean drawHorizontalBar(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
      this.vertical = false;
      this.thumbLeftX = n;
      this.thumbTopY = n2;
      this.thumbRightX = n3;
      this.thumbBottomY = n4;
      int n8 = n3 - n;
      if (n6 <= n8) {
         this.visible = false;
         this.dragging = false;
         return false;
      } else {
         double d = n8 / 100.0;
         int n9 = (int)((double)(n5 - n) / n6 * 100.0 * d) + n;
         int n10 = (int)((double)n8 / n6 * 100.0 * d);
         this.thumbLeftX = n9;
         this.thumbRightX = n9 + n10;
         RenderUtil.drawRoundedRect(this.thumbLeftX, this.thumbTopY, this.thumbRightX, this.thumbBottomY, 4.0F, 1, n7);
         this.visible = true;
         return true;
      }
   }

   public boolean drawVerticalBar(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
      this.vertical = true;
      int n8 = n4 - n2;
      if (n6 <= n8) {
         this.visible = false;
         this.dragging = false;
         return false;
      } else {
         double d = n8 / 100.0;
         int n9 = (int)((double)(n5 - n2) / n6 * 100.0 * d) + n2;
         int n10 = (int)((double)n8 / n6 * 100.0 * d);
         this.thumbLeftX = n;
         this.thumbTopY = n9;
         this.thumbRightX = n3;
         this.thumbBottomY = n9 + n10;
         RenderUtil.drawRoundedRect(this.thumbLeftX, this.thumbTopY, this.thumbRightX, this.thumbBottomY, 4.0F, 1, n7);
         this.visible = true;
         return true;
      }
   }
}
