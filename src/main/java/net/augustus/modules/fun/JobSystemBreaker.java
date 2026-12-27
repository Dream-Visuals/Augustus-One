package net.augustus.modules.fun;

import com.google.common.collect.Sets;
import java.awt.Color;
import java.util.Set;
import net.augustus.events.EventRenderBlock;
import net.augustus.events.listeners.RenderBlockListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class JobSystemBreaker extends Module implements RenderBlockListener, TickListener {
   private static final Set GOLD_ORE_POSITIONS = Sets.newConcurrentHashSet();
   private final DoubleValue range = new DoubleValue(this, "Range", 6.0, 4.5, 6.0, 2);

   public JobSystemBreaker() {
      super("JobSystemBreaker", "JobTerminierere", new Color(66, 135, 245), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      GOLD_ORE_POSITIONS.clear();
      mc.worldRenderer.reload();
   }

   @Override
   public void onDisable() {
      GOLD_ORE_POSITIONS.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(30);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onRenderBlock(EventRenderBlock event) {
      if (event.getBlockState() != null && event.getBlockState().getBlock().equals(Blocks.GOLD_ORE)) {
         BlockPos immutableBlockPos = event.getImmutableBlockPos();
         if (immutableBlockPos == null) {
            return;
         }

         GOLD_ORE_POSITIONS.add(immutableBlockPos);
      }
   }

   @Override
   public void onTick() {
      Vec3d positionEyes = mc.player.getEyePosition(1.0F);
      GOLD_ORE_POSITIONS.removeIf(obj -> {
         if (Math.sqrt(((BlockPos)obj).squaredDistanceToCenter(positionEyes.x, positionEyes.y, positionEyes.z)) < Math.max(1.0, this.range.getValue())) {
            ClientPlayNetworkHandler netHandler = mc.getNetworkHandler();
            Action startdestroyblock = Action.START_DESTROY_BLOCK;
            Direction[] values = Direction.getValues();
            RandomNumberGenerator instance = DefaultRandomGenerator.instance;
            int n = Direction.getValues().length - 1;
            netHandler.sendPacket(new PlayerHandActionC2SPacket(startdestroyblock, (BlockPos)obj, values[instance.nextInt(0, n)]));
            netHandler = mc.getNetworkHandler();
            startdestroyblock = Action.STOP_DESTROY_BLOCK;
            values = Direction.getValues();
            instance = DefaultRandomGenerator.instance;
            int n2 = Direction.getValues().length - 1;
            netHandler.sendPacket(new PlayerHandActionC2SPacket(startdestroyblock, (BlockPos)obj, values[instance.nextInt(0, n2)]));
            return true;
         } else {
            return false;
         }
      });
   }
}
