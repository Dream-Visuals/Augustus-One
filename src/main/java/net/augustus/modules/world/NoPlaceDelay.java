package net.augustus.modules.world;

import fr.augustusfabric.added.DirectionStatics;
import java.awt.Color;
import java.util.HashMap;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.NoPlaceDelayFacingOption;
import net.minecraft.unmapped.C_28786548;

public class NoPlaceDelay extends Module {
   public final MultiOptionSetting onlyOnTheseBlockFaces;
   private static final HashMap FACING_OPTIONS = new HashMap();

   public NoPlaceDelay() {
      super("NoPlaceDelay", "OhnePlazierungsDelay", new Color(235, 64, 52), Categorys.WORLD);
      NoPlaceDelayFacingOption[] noPlaceDelayFacingOptions = new NoPlaceDelayFacingOption[6];

      for (int i = 0; i < noPlaceDelayFacingOptions.length; i++) {
         noPlaceDelayFacingOptions[i] = new NoPlaceDelayFacingOption(DirectionStatics.getValues()[i], true);
         FACING_OPTIONS.put(DirectionStatics.getValues()[i], noPlaceDelayFacingOptions[i]);
      }

      ((NoPlaceDelayFacingOption)FACING_OPTIONS.get(C_28786548.f_59813843)).setSelected(false);
      this.onlyOnTheseBlockFaces = new MultiOptionSetting(this, "Only on these block faces", noPlaceDelayFacingOptions);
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

   public static boolean isFacingEnabled(C_28786548 facing) {
      return ((NoPlaceDelayFacingOption)FACING_OPTIONS.get(facing)).isSelected();
   }
}
