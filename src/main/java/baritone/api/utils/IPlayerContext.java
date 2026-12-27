package baritone.api.utils;

import baritone.api.cache.IWorldData;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

public interface IPlayerContext {
   default C_94584382 playerHead() {
      return new C_94584382(this.player().f_78826675, this.player().f_31030949 + this.player().m_75246573(), this.player().f_97691941);
   }

   static double eyeHeight(boolean flag) {
      return flag ? 1.54 : 1.62;
   }

   default C_94584382 playerMotion() {
      return new C_94584382(this.player().f_24826402, this.player().f_35148123, this.player().f_21201587);
   }

   BetterBlockPos viewerPos();

   default C_94584382 playerFeetAsVec() {
      return new C_94584382(this.player().f_78826675, this.player().f_31030949, this.player().f_97691941);
   }

   C_24654288 objectMouseOver();

   default Rotation playerRotations() {
      return new Rotation(this.player().f_80130373, this.player().f_03549461);
   }

   IWorldData worldData();

   C_64041439 world();

   default Optional<C_32594356> getSelectedBlock() {
      C_24654288 hit = this.objectMouseOver();
      return hit != null && hit.f_92820457 == C_25850426.f_13890456 ? Optional.of(hit.m_76126067()) : Optional.empty();
   }

   C_57778754 player();

   Minecraft getMc();

   IPlayerController playerController();

   default boolean isLookingAt(C_32594356 pos) {
      return this.getSelectedBlock().equals(Optional.of(pos));
   }

   default BetterBlockPos playerFeet() {
      BetterBlockPos betterBlockPos = new BetterBlockPos(this.player().f_78826675, this.player().f_31030949 + 0.1251, this.player().f_97691941);

      try {
         if (this.world().m_77852500(betterBlockPos).m_41958956() instanceof C_60248056) {
            return betterBlockPos.up2();
         }
      } catch (NullPointerException e) {
      }

      return betterBlockPos;
   }
}
