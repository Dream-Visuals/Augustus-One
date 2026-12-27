package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.world.HitResult.Type;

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
         && (!mc.player.armSwinging || mc.player.armSwingingTicks >= mc.player.getArmSwingDuration() / 2 || mc.player.armSwingingTicks < 0)) {
         mc.player.armSwingingTicks = -1;
         mc.player.armSwinging = true;
      }
   }

   private boolean shouldTriggerExtraSwing() {
      return mc.isNotInGui()
         && !mc.player.isSwordBlocking()
         && (
            this.whileKillAura.getValue()
                  && ClientManagers.moduleManager.killAura.isToggled()
                  && !ClientManagers.moduleManager.killAura.noSwing.getValue()
                  && ClientManagers.moduleManager.killAura.target != null
                  && (
                     mc.player.getDistanceToEntityBox(ClientManagers.moduleManager.killAura.target)
                              < ClientManagers.moduleManager.killAura.preAimRange.getLastValue()
                           && mc.player.getDistanceToEntityBox(ClientManagers.moduleManager.killAura.target)
                              < ClientManagers.moduleManager.killAura.preHitRange.getLastValue()
                           && ClientManagers.moduleManager.killAura.preHit.getValue()
                        || mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY
                  )
               || this.whileAutoClicker.getValue()
                  && ClientManagers.moduleManager.autoClicker.isToggled()
                  && (!ClientManagers.moduleManager.autoClicker.onlyOnClick.getValue() || MouseInputUtil.isButtonDown(0))
               || this.whileLeftClick.getValue() && MouseInputUtil.isButtonDown(0)
         );
   }
}
