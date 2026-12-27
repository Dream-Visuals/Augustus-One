package net.augustus.modules.modes.anticheat.aim;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import net.augustus.ClientManagers;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetSortMode;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.DoubleSampleWindow;
import net.augustus.utils.math.MathStatisticsUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94816707;

public class TargetSelectionCheck extends ModuleMode implements MC {
   private ArrayList matchRateWindows = new ArrayList();
   private ArrayList sortModes = new ArrayList();

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_94816707) {
         if (this.sortModes.isEmpty()) {
            for (TargetSortMode targetSortMode : TargetSortMode.values()) {
               this.matchRateWindows.add(new DoubleSampleWindow(100));
               this.sortModes.add(targetSortMode);
            }
         }

         int entityId = ((C_94816707)packet).getEntityId();
         List sortedTargets = ClientManagers.moduleManager.killAura.getSortedTargets();
         if (sortedTargets.size() == 1 && ((C_42232651)sortedTargets.get(0)).m_27036738() == entityId) {
            return;
         }

         for (int i = 0; i < this.sortModes.size(); i++) {
            TargetSortMode targetSortMode2 = (TargetSortMode)this.sortModes.get(i);
            ToDoubleFunction toDoubleFunction = ClientManagers.moduleManager
               .killAura
               .targetSelection
               .createTargetComparatorKey(
                  targetSortMode2, ClientManagers.moduleManager.killAura.getEffectiveRotation(), ClientManagers.moduleManager.killAura.currentRange
               );
            Optional optional = EntityTargetSelector.of(sortedTargets).sortBy(toDoubleFunction).findBest();
            if (optional.isPresent()) {
               if (((C_42232651)optional.get()).m_27036738() == entityId) {
                  ((DoubleSampleWindow)this.matchRateWindows.get(i)).add(1.0);
               } else {
                  ((DoubleSampleWindow)this.matchRateWindows.get(i)).add(0.0);
               }
            } else {
               ((DoubleSampleWindow)this.matchRateWindows.get(i)).add(0.0);
            }
         }

         StringBuilder sb = new StringBuilder();

         for (int j = 0; j < this.sortModes.size(); j++) {
            double d = ((DoubleSampleWindow)this.matchRateWindows.get(j)).mean();
            sb.append(((TargetSortMode)this.sortModes.get(j)).getDisplayName())
               .append(" - ")
               .append(MathStatisticsUtil.roundToDecimalPlaces(d * 100.0, 1))
               .append(" ");
         }

         ChatUtil.sendChat(sb.toString());
      }
   }

   public TargetSelectionCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }
}
