package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class MoreSwing extends Module implements ClickListener {
   private final BooleanValue whileKillAura = new BooleanValue(this, "WhileKillAura", true);
   private final BooleanValue whileAutoClicker = new BooleanValue(this, "WhileAutoClicker", true);
   private final BooleanValue whileLeftClick = new BooleanValue(this, "WhileLeftClick", false);

   public MoreSwing() {
      super("MoreSwing", "MehrSchwingen", new Color(50, 168, 164), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7, 1000000);
   }

   @Override
   public void onClick(EventClick event) {
      if (this.shouldTriggerExtraSwing()
         && (!mc.f_28396371.f_02492148 || mc.f_28396371.f_06061990 >= mc.f_28396371.m_81297517() / 2 || mc.f_28396371.f_06061990 < 0)) {
         mc.f_28396371.f_06061990 = -1;
         mc.f_28396371.f_02492148 = true;
      }
   }

   private boolean shouldTriggerExtraSwing() {
      return mc.isNotInGui()
         && !mc.f_28396371.m_12809585()
         && (
            this.whileKillAura.getValue()
                  && ClientManagers.moduleManager.killAura.isToggled()
                  && !ClientManagers.moduleManager.killAura.noSwing.getValue()
                  && ClientManagers.moduleManager.killAura.target != null
                  && (
                     mc.f_28396371.getDistanceToEntityBox(ClientManagers.moduleManager.killAura.target)
                              < ClientManagers.moduleManager.killAura.preAimRange.getLastValue()
                           && mc.f_28396371.getDistanceToEntityBox(ClientManagers.moduleManager.killAura.target)
                              < ClientManagers.moduleManager.killAura.preHitRange.getLastValue()
                           && ClientManagers.moduleManager.killAura.preHit.getValue()
                        || mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796
                  )
               || this.whileAutoClicker.getValue()
                  && ClientManagers.moduleManager.autoClicker.isToggled()
                  && (!ClientManagers.moduleManager.autoClicker.onlyOnClick.getValue() || MouseInputUtil.isButtonDown(0))
               || this.whileLeftClick.getValue() && MouseInputUtil.isButtonDown(0)
         );
   }
}
