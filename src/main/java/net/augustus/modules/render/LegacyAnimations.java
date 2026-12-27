package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;

public class LegacyAnimations extends Module {
   private final StringValue heartAnimationMode = new StringValue(this, "HeartAnimationMode", "Default", new String[]{"Default", "Legacy", "Minimal"});
   private final BooleanValue damageAnimation = new BooleanValue(this, "DamageAnimation", true);
   private final BooleanValue itemHeld = new BooleanValue(this, "ItemHeld", false);
   private final BooleanValue swing = new BooleanValue(this, "Swing", true);
   private final BooleanValue debugHitBox = new BooleanValue(this, "DebugHitBox", true);
   private final BooleanValue rod = new BooleanValue(this, "Rod", true);

   public LegacyAnimations() {
      super("LegacyAnimations", "AlteAnimationen", new Color(50, 168, 104), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public boolean isDamageAnimationEnabled() {
      return this.isToggled() && this.damageAnimation.getValue();
   }

   public boolean isMinimalHeartAnimation() {
      return this.isToggled() && this.heartAnimationMode.getSelectedValue().equals("Minimal");
   }

   public boolean isLegacyHeartAnimation() {
      return this.isToggled() && this.heartAnimationMode.getSelectedValue().equals("Legacy");
   }

   public boolean isLegacyItemHeldEnabled() {
      return this.isToggled() && this.itemHeld.getValue();
   }

   public boolean isLegacyDebugHitBoxEnabled() {
      return this.isToggled() && this.debugHitBox.getValue();
   }

   public boolean isLegacyRodEnabled() {
      return this.isToggled() && this.rod.getValue();
   }

   public boolean shouldPlayLegacySwing() {
      return this.isToggled()
         && this.swing.getValue()
         && mc.f_28396371.m_01577449() != null
         && mc.f_28396371.f_02492148
         && !mc.f_28396371.m_96360515()
         && !mc.f_28396371.m_12809585();
   }
}
