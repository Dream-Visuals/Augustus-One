package baritone.utils.player;

import baritone.Baritone;
import baritone.api.cache.IWorldData;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.IPlayerController;
import baritone.api.utils.Rotation;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;

public final class BaritonePlayerContext implements IPlayerContext {
   private final Baritone baritone;
   private final Minecraft mc;
   private final IPlayerController playerController;

   @Override
   public C_57778754 player() {
      return this.mc.f_28396371;
   }

   @Override
   public Minecraft getMc() {
      return this.mc;
   }

   @Override
   public IPlayerController playerController() {
      return this.playerController;
   }

   @Override
   public BetterBlockPos viewerPos() {
      C_42232651 renderViewEntity = this.mc.m_67314413();
      return renderViewEntity == null ? this.playerFeet() : BetterBlockPos.from(new C_32594356(renderViewEntity));
   }

   @Override
   public IWorldData worldData() {
      return this.baritone.getWorldProvider2().getCurrentWorld2();
   }

   public BaritonePlayerContext(Baritone baritone2, Minecraft mc2) {
      this.baritone = baritone2;
      this.mc = mc2;
      this.playerController = new BaritonePlayerController(mc2);
   }

   @Override
   public C_24654288 objectMouseOver() {
      return this.mc.f_81460813;
   }

   @Override
   public Rotation playerRotations() {
      return this.baritone.getLookBehavior2().getEffectiveRotation().orElseGet(() -> IPlayerContext.super.playerRotations());
   }

   @Override
   public C_64041439 world() {
      return this.mc.f_26407825;
   }
}
