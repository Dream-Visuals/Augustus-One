package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_35870192;

public class JumpOnSlime extends Module implements MoveInputListener {
   private final BooleanValue inInv = new BooleanValue(this, "InInv", false);

   public JumpOnSlime() {
      super("JumpOnSlime", "SpringeAufSchleim", new Color(35, 52, 45), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if ((mc.f_70816363 == null || this.inInv.getValue())
         && mc.f_28396371.f_47825615
         && mc.f_26407825.m_77852500(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941)).m_41958956() instanceof C_35870192
         )
       {
         event.setJump(true);
      }
   }
}
