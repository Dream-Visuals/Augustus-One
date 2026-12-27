package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_32594356.C_55814880;

public class FlyDebug extends Module implements ClickListener, TickListener, MoveInputListener {
   private boolean wasInWater;
   private int lastWaterLevel;

   public FlyDebug() {
      super("FlyDebug", "FlyDebug", Color.BLACK, Categorys.MISC);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.f_58088711.f_49149367.m_70603120()) {
         System.out.println("Right Click " + mc.f_28396371.f_41909716);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onEarlyTick() {
      if (Augustus.getInstance().getModuleManager().fly.isToggled() || !mc.f_28396371.f_47825615) {
         System.out.println("In Air Ticks: " + mc.f_28396371.airTicks + " " + mc.f_28396371.f_41909716);
         System.out.println("Is in water: " + mc.f_28396371.m_26067036() + " " + mc.f_28396371.f_41909716);
      }

      this.wasInWater = mc.f_28396371.m_26067036();
      this.lastWaterLevel = this.getMinIntersectingWaterLevel();
   }

   @Override
   public void onLateTick() {
      int n = Integer.MAX_VALUE;
      if (!Augustus.getInstance().getModuleManager().fly.isToggled() && (n = this.getMinIntersectingWaterLevel()) > 0 && n < 10 && mc.f_28396371.f_47825615) {
         Augustus.getInstance().getModuleManager().fly.setToggled(true);
         this.sendChatMessage(mc.f_28396371.f_24826402 + " " + mc.f_28396371.f_35148123 + " " + mc.f_28396371.f_21201587);
         this.sendChatMessage(n);
      }
   }

   public int getMinIntersectingWaterLevel() {
      C_82690114 entityBoundingBox = mc.f_28396371.m_41837471();
      int n = C_45510667.m_80489169(entityBoundingBox.f_87518512);
      int n2 = C_45510667.m_80489169(entityBoundingBox.f_89130367 + 1.0);
      int n3 = C_45510667.m_80489169(entityBoundingBox.f_80314167);
      int n4 = C_45510667.m_80489169(entityBoundingBox.f_98553650 + 1.0);
      int n5 = C_45510667.m_80489169(entityBoundingBox.f_85940458);
      int n6 = C_45510667.m_80489169(entityBoundingBox.f_24562106 + 1.0);
      C_55814880 pos = new C_55814880();
      int n7 = Integer.MAX_VALUE;

      for (int i = n; i < n2; i++) {
         for (int j = n3; j < n4; j++) {
            for (int k = n5; k < n6; k++) {
               C_15815210 blockState = mc.f_26407825.m_77852500(pos.m_53471696(i, j, k));
               if (blockState.m_41958956().m_80029306() == C_89604096.f_99458234) {
                  int value = (Integer)blockState.m_55588988(C_13709197.f_64120905);
                  double d = j + 1;
                  if (value < 8) {
                     d = j + 1 - value / 8.0;
                  }

                  if (d >= entityBoundingBox.f_80314167 && value <= n7) {
                     n7 = value;
                  }
               }
            }
         }
      }

      return n7;
   }
}
