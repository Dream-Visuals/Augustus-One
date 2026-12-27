package baritone.utils.player;

import baritone.api.utils.IPlayerController;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_06007608.C_36868821;

public final class BaritonePlayerController implements IPlayerController {
   private final Minecraft mc;

   @Override
   public C_36868821 getGameType() {
      return this.mc.f_17639899.m_01999747();
   }

   @Override
   public boolean onPlayerDamageBlock(C_32594356 pos, C_28786548 facing) {
      return this.mc.f_17639899.m_16761237(pos, facing);
   }

   @Override
   public C_88708284 windowClick(int n, int n2, int n3, int n4, C_40996800 player) {
      return this.mc.f_17639899.m_01117962(n, n2, n3, n4, player);
   }

   public BaritonePlayerController(Minecraft mc2) {
      this.mc = mc2;
   }

   @Override
   public boolean hasBrokenBlock() {
      return this.mc.f_17639899.f_51411759.m_62825721() == -1;
   }

   @Override
   public boolean clickBlock(C_32594356 pos, C_28786548 facing) {
      return this.mc.f_17639899.m_60676490(pos, facing);
   }

   @Override
   public boolean processRightClickBlock(C_57778754 player, C_34399650 world, C_88708284 stack, C_32594356 pos, C_28786548 facing, C_94584382 vec) {
      return this.mc.f_17639899.m_10759796(player, world, stack, pos, facing, vec);
   }

   @Override
   public void syncHeldItem() {
      this.mc.f_17639899.m_52287065();
   }

   @Override
   public boolean processRightClick(C_40996800 player, C_64041439 world, C_88708284 stack) {
      return this.mc.f_17639899.m_85917970(player, world, stack);
   }

   @Override
   public void setHittingBlock(boolean flag) {
      this.mc.f_17639899.f_02920086 = flag;
   }

   @Override
   public void resetBlockRemoving() {
      this.mc.f_17639899.m_43278352();
   }
}
