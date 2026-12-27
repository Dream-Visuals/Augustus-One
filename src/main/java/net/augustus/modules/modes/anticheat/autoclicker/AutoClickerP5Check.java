package net.augustus.modules.modes.anticheat.autoclicker;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;

public class AutoClickerP5Check extends ModuleMode {
   private int attacksThisTick;
   private int violationLevel;
   private int swingsThisTick = 0;

   @Override
   public void resetState() {
      this.violationLevel = 0;
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerInteractEntityC2SPacket && ((PlayerInteractEntityC2SPacket)packet).getAction() == Action.ATTACK) {
         this.attacksThisTick++;
      }

      if (packet instanceof ArmSwingC2SPacket) {
         this.swingsThisTick++;
      }

      if (packet instanceof PlayerMoveC2SPacket) {
         if (mc.interactionManager.hasXpBar()
            && (
               this.attacksThisTick > 0 && this.swingsThisTick > this.attacksThisTick
                  || this.attacksThisTick > this.swingsThisTick
                  || this.attacksThisTick == 0 && this.swingsThisTick > 1 && !mc.interactionManager.isMiningBlock
            )) {
            this.violationLevel++;
            ChatUtil.sendChat("AutoClickerP5 lv: " + this.violationLevel);
         }

         this.attacksThisTick = 0;
         this.swingsThisTick = 0;
      }
   }

   public AutoClickerP5Check(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.attacksThisTick = 0;
      this.violationLevel = 0;
      this.visibleInGui = true;
   }

   @Override
   public void onTick() {
   }
}
