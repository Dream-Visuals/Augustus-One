package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P200AttackSprintCheck extends ModuleMode {
   private int attackSprintAlignCount;
   private boolean sprintedOnAttack;
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private int ticksSinceAttack = 0;

   public Intave14P200AttackSprintCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.sprintedOnAttack = false;
      this.attackSprintAlignCount = 0;
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(200, "sprint-toggles aligned with attacks", AntiCheatCategory.KILLAURA);
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
