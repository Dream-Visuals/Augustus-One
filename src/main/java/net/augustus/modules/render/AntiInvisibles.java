package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.TargetFilterPresets;
import net.minecraft.unmapped.C_42232651;

public class AntiInvisibles extends Module {
   private final TargetSelectionSettings entities = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilter())
      .withTargetsDisplayName("Entities");

   public AntiInvisibles() {
      super("AntiInvisibles", "GegenUnsichtbare", new Color(87, 247, 196), Categorys.RENDER);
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

   public boolean shouldRevealEntity(C_42232651 entity) {
      return this.entities.getTargetFilter().matches(entity);
   }
}
