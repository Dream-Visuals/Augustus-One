package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.Box;

public class SafeWalk extends Module implements SafeWalkListener, MoveInputListener {
   private final StringValue mode = new StringValue(this, "Mode", "Basic", new String[]{"Basic", "Sneak"});
   private final BooleanValue inAir = (BooleanValue)new BooleanValue(this, "InAir", true).withDisplayName("In air");
   private final BooleanValue edgeCheck;
   private final BooleanValue activateOnlyIfLookingDown;
   private final DoubleValue pitchToActivate;

   public SafeWalk() {
      super("SafeWalk", "SichererWeg", new Color(115, 135, 26), Categorys.MOVEMENT);
      BooleanValue booleanValue2 = new BooleanValue(this, "EdgeCheck", true);
      BooleanValue inAir2 = this.inAir;
      this.edgeCheck = (BooleanValue)((BooleanValue)booleanValue2.withVisibility(() -> inAir2.getValue())).withDisplayName("Edge Check");
      this.activateOnlyIfLookingDown = new BooleanValue(this, "Activate only if looking down", false);
      this.pitchToActivate = new DoubleValue(this, "Pitch to activate", 70.0, 0.0, 90.0, 0);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(33);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
      if (this.passesPitchCondition()) {
         Block block = mc.world.getBlockState(mc.player.x, mc.player.y - 1.0, mc.player.z).getBlock();
         Block block2 = mc.world.getBlockState(mc.player.x, mc.player.y - 2.0, mc.player.z).getBlock();
         if (mc.player.onGround) {
            if (this.mode.getSelectedValue().equals("Basic")) {
               event.setSafeWalk(true);
            }
         } else if (this.inAir.getValue() && (block instanceof AirBlock && block2 instanceof AirBlock || !this.edgeCheck.getValue())) {
            event.setSafeWalk(true);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.mode.getSelectedValue().equals("Sneak") && !this.passesPitchCondition()) {
         Block block = mc.world.getBlockState(mc.player.x, mc.player.y - 1.0, mc.player.z).getBlock();
         Block block2 = mc.world.getBlockState(mc.player.x, mc.player.y - 2.0, mc.player.z).getBlock();
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
         float f = mc.player.width / 2.0F;
         Box box = new Box(doubles[0] - f, doubles[1], doubles[2] - f, doubles[0] + f, doubles[1] + mc.player.height, doubles[2] + f);
         boolean flag = false;
         if (!mc.player.onGround && block instanceof AirBlock && block2 instanceof AirBlock || !this.edgeCheck.getValue()) {
            box.moved(0.0, mc.player.lastGroundY - mc.player.getShape().minY, 0.0);
            flag = true;
         }

         if (mc.player.onGround) {
            flag = true;
         }

         if (flag && mc.world.getCollisions(mc.player, box.moved(0.0, -0.51, 0.0).grown(-0.22, 0.0, -0.22)).isEmpty()) {
            event.setSneak(true);
         }
      }
   }

   private boolean passesPitchCondition() {
      return !this.activateOnlyIfLookingDown.getValue() || mc.player.pitch <= this.pitchToActivate.getValue();
   }
}
