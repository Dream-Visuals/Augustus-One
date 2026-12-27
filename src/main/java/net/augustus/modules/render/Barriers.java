package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;

public class Barriers extends Module {
   public Barriers() {
      super("Barriers", "Barrieren", new Color(93, 98, 227), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      mc.f_48619021.m_12518137();
   }

   @Override
   public void onDisable() {
      mc.f_48619021.m_12518137();
   }

   @Override
   public void updateEventSubscriptions() {
   }
}
