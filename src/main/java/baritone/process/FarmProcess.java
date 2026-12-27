package baritone.process;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.process.IFarmProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock.Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Plane;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.HitResult.Type;

public final class FarmProcess extends BaritoneProcessHelper implements IFarmProcess {
   private boolean active;
   private List locations;
   private int tickCount;
   private int range;
   private BlockPos center;
   private static final List FARMLAND_PLANTABLE = Arrays.asList(Items.MELON_SEEDS, Items.WHEAT_SEEDS, Items.PUMPKIN_SEEDS, Items.POTATO, Items.CARROT);
   private static final List PICKUP_DROPPED = Arrays.asList(
      Items.MELON_SEEDS,
      Items.MELON,
      Item.byBlock(Blocks.MELON_BLOCK),
      Items.WHEAT_SEEDS,
      Items.WHEAT,
      Items.PUMPKIN_SEEDS,
      Item.byBlock(Blocks.PUMPKIN),
      Items.POTATO,
      Items.CARROT,
      Items.NETHER_WART,
      Items.REEDS,
      Item.byBlock(Blocks.CACTUS)
   );

   @Override
   public boolean isActive() {
      return this.active;
   }

   private boolean readyForHarvest(World world, BlockPos pos, BlockState state) {
      for (FarmCrop farmCrop : FarmCrop.values()) {
         if (farmCrop.block == state.getBlock()) {
            return farmCrop.readyToHarvest(world, pos, state);
         }
      }

      return false;
   }

   @Override
   public PathingCommand onTick(boolean flag, boolean flag2) {
      ArrayList list = new ArrayList();

      for (FarmCrop farmCrop : FarmCrop.values()) {
         list.add(farmCrop.block);
      }

      if ((Boolean)Baritone.settings().replantCrops.value) {
         list.add(Blocks.FARMLAND);
         list.add(Blocks.LOG);
         if ((Boolean)Baritone.settings().replantNetherWart.value) {
            list.add(Blocks.SOUL_SAND);
         }
      }

      if ((Integer)Baritone.settings().mineGoalUpdateInterval.value != 0 && this.tickCount++ % (Integer)Baritone.settings().mineGoalUpdateInterval.value == 0) {
         Baritone.getThreadPool().execute(() -> this.locations = BaritoneAPI.getProvider().getInstance3().scanChunkRadius2(this.ctx, list, 256, 10, 10));
      }

      if (this.locations == null) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      }

      ArrayList list2 = new ArrayList();
      ArrayList list3 = new ArrayList();
      ArrayList list4 = new ArrayList();
      ArrayList list5 = new ArrayList();
      ArrayList list6 = new ArrayList();

      for (BlockPos pos : (Iterable<BlockPos>)(Iterable)this.locations) {
         if (this.range == 0 || !(this.distanceTo(new Vec3d(pos), new Vec3d(this.center.getX(), this.center.getY(), this.center.getZ())) > this.range)) {
            BlockState blockState = this.ctx.world().getBlockState(pos);
            boolean flag3 = this.ctx.world().getBlockState(pos.up()).getBlock() instanceof AirBlock;
            if (blockState.getBlock() == Blocks.FARMLAND) {
               if (flag3) {
                  list3.add(pos);
               }
            } else if (blockState.getBlock() == Blocks.SOUL_SAND) {
               if (flag3) {
                  list5.add(pos);
               }
            } else if (blockState.getBlock() == Blocks.LOG) {
               if (blockState.get(LogBlock.VARIANT) == Variant.JUNGLE) {
                  for (Direction facing : (Iterable<Direction>)(Iterable)Plane.HORIZONTAL) {
                     if (this.ctx.world().getBlockState(pos.offset(facing)).getBlock() instanceof AirBlock) {
                        list6.add(pos);
                        break;
                     }
                  }
               }
            } else if (this.readyForHarvest(this.ctx.world(), pos, blockState)) {
               list2.add(pos);
            } else if (blockState.getBlock() instanceof Fertilizable) {
               Fertilizable block = (Fertilizable)blockState.getBlock();
               if (block.canGrow(this.ctx.world(), pos, blockState, true) && block.canBeFertilized(this.ctx.world(), this.ctx.world().random, pos, blockState)) {
                  list4.add(pos);
               }
            }
         }
      }

      this.baritone.getInputOverrideHandler2().clearAllKeys();

      for (BlockPos pos2 : (Iterable<BlockPos>)(Iterable)list2) {
         Optional optional = RotationUtils.reachable(this.ctx, pos2);
         if (optional.isPresent() && flag2) {
            this.baritone.getLookBehavior2().updateTarget((Rotation)optional.get(), true);
            MovementHelper.switchToBestToolFor(this.ctx, this.ctx.world().getBlockState(pos2));
            if (this.ctx.isLookingAt(pos2)) {
               this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_LEFT, true);
            }

            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         }
      }

      ArrayList list7 = new ArrayList(list3);
      list7.addAll(list5);

      for (BlockPos pos3 : (Iterable<BlockPos>)(Iterable)list7) {
         boolean flag4 = list5.contains(pos3);
         Optional optional2 = RotationUtils.reachableOffset2(
            this.ctx, pos3, new Vec3d(pos3.getX() + 0.5, pos3.getY() + 1, pos3.getZ() + 0.5), this.ctx.playerController().getBlockReachDistance(), false
         );
         if (optional2.isPresent()
            && flag2
            && this.baritone
               .getInventoryBehavior()
               .throwaway(
                  true,
                  flag4
                     ? stack -> stack != null && stack.getItem() != null && stack.getItem().equals(Items.NETHER_WART)
                     : stack2 -> FARMLAND_PLANTABLE.contains(stack2.getItem())
               )) {
            HitResult hit = RayTraceUtils.rayTraceTowards(this.ctx.player(), (Rotation)optional2.get(), this.ctx.playerController().getBlockReachDistance());
            if (hit.type == Type.BLOCK && hit.face == Direction.UP) {
               this.baritone.getLookBehavior2().updateTarget((Rotation)optional2.get(), true);
               if (this.ctx.isLookingAt(pos3)) {
                  this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }
      }

      for (BlockPos pos4 : (Iterable<BlockPos>)(Iterable)list6) {
         for (Direction facing2 : (Iterable<Direction>)(Iterable)Plane.HORIZONTAL) {
            if (this.ctx.world().getBlockState(pos4.offset(facing2)).getBlock() instanceof AirBlock) {
               Vec3d vec = new Vec3d(pos4).add(0.5, 0.5, 0.5).add(new Vec3d(facing2.getNormal()).scale(0.5));
               Optional optional3 = RotationUtils.reachableOffset2(this.ctx, pos4, vec, this.ctx.playerController().getBlockReachDistance(), false);
               if (optional3.isPresent() && flag2 && this.baritone.getInventoryBehavior().throwaway(true, stack3 -> this.isCocoa(stack3))) {
                  HitResult hit2 = RayTraceUtils.rayTraceTowards(
                     this.ctx.player(), (Rotation)optional3.get(), this.ctx.playerController().getBlockReachDistance()
                  );
                  if (hit2.type == Type.BLOCK && hit2.face == facing2) {
                     this.baritone.getLookBehavior2().updateTarget((Rotation)optional3.get(), true);
                     if (this.ctx.isLookingAt(pos4)) {
                        this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
                     }

                     return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                  }
               }
            }
         }
      }

      for (BlockPos pos5 : (Iterable<BlockPos>)(Iterable)list4) {
         Optional optional4 = RotationUtils.reachable(this.ctx, pos5);
         if (optional4.isPresent()
            && flag2
            && this.baritone
               .getInventoryBehavior()
               .throwaway(true, stack4 -> stack4 != null && stack4.getItem() instanceof DyeItem && DyeColor.byMetadata(stack4.getMetadata()) == DyeColor.WHITE)
            )
          {
            this.baritone.getLookBehavior2().updateTarget((Rotation)optional4.get(), true);
            if (this.ctx.isLookingAt(pos5)) {
               this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
            }

            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         }
      }

      if (flag) {
         this.logDirect2("Farm failed");
         if ((Boolean)Baritone.settings().notificationOnFarmFail.value) {
            this.logNotification("Farm failed", true);
         }

         this.onLostControl();
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      } else {
         ArrayList list8 = new ArrayList();

         for (BlockPos pos6 : (Iterable<BlockPos>)(Iterable)list2) {
            list8.add(new GoalBreak(pos6));
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, stack5 -> FARMLAND_PLANTABLE.contains(stack5.getItem()))) {
            for (BlockPos pos7 : (Iterable<BlockPos>)(Iterable)list3) {
               list8.add(new GoalBlock(pos7.up()));
            }
         }

         if (this.baritone
            .getInventoryBehavior()
            .throwaway(false, stack6 -> stack6 != null && stack6.getItem() != null && stack6.getItem().equals(Items.NETHER_WART))) {
            for (BlockPos pos8 : (Iterable<BlockPos>)(Iterable)list5) {
               list8.add(new GoalBlock(pos8.up()));
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, stack7 -> this.isCocoa(stack7))) {
            for (BlockPos pos9 : (Iterable<BlockPos>)(Iterable)list6) {
               for (Direction facing3 : (Iterable<Direction>)(Iterable)Plane.HORIZONTAL) {
                  if (this.ctx.world().getBlockState(pos9.offset(facing3)).getBlock() instanceof AirBlock) {
                     list8.add(new GoalGetToBlock(pos9.offset(facing3)));
                  }
               }
            }
         }

         if (this.baritone
            .getInventoryBehavior()
            .throwaway(false, stack8 -> stack8 != null && stack8.getItem() instanceof DyeItem && DyeColor.byMetadata(stack8.getMetadata()) == DyeColor.WHITE)) {
            for (BlockPos pos10 : (Iterable<BlockPos>)(Iterable)list4) {
               list8.add(new GoalBlock(pos10));
            }
         }

         for (Entity entity : (Iterable<Entity>)(Iterable)this.ctx.world().entities) {
            if (entity instanceof ItemEntity && entity.onGround) {
               ItemEntity entityItem = (ItemEntity)entity;
               if (PICKUP_DROPPED.contains(entityItem.getItem().getItem()) || this.isCocoa(entityItem.getItem())) {
                  list8.add(new GoalBlock(new BlockPos(entity.x, entity.y + 0.1, entity.z)));
               }
            }
         }

         return new PathingCommand(new GoalComposite((Goal[])list8.toArray(new Goal[0])), PathingCommandType.SET_GOAL_AND_PATH);
      }
   }

   private boolean isCocoa(ItemStack stack) {
      return stack != null && stack.getItem() instanceof DyeItem && DyeColor.byMetadata(stack.getMetadata()) == DyeColor.BROWN;
   }

   @Override
   public String displayName0() {
      return "Farming";
   }

   @Override
   public void farm(int n, BlockPos pos) {
      if (pos == null) {
         this.center = this.baritone.getPlayerContext().playerFeet();
      } else {
         this.center = pos;
      }

      this.range = n;
      this.active = true;
      this.locations = null;
   }

   private float distanceTo(Vec3d vec, Vec3d vec2) {
      return (float)Math.sqrt(vec.squaredDistanceTo(vec2));
   }

   public FarmProcess(Baritone baritone2) {
      super(baritone2);
   }

   @Override
   public void onLostControl() {
      this.active = false;
   }

   public static class InnerEntry {
   }
}
