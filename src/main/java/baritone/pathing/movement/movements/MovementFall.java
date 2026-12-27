package baritone.pathing.movement.movements;

import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.pathing.movement.MovementTarget;
import baritone.utils.pathing.MutableMoveResult;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;

public class MovementFall extends Movement {
   private static final C_88708284 STACK_BUCKET_WATER = new C_88708284(C_97448347.f_13410684);
   private static final C_88708284 STACK_BUCKET_EMPTY = new C_88708284(C_97448347.f_11951439);

   private static BetterBlockPos[] buildPositionsToBreak(BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      int n = betterBlockPos.m_32364273() - betterBlockPos2.m_32364273();
      int n2 = betterBlockPos.m_23514936() - betterBlockPos2.m_23514936();
      BetterBlockPos[] betterBlockPosArr = new BetterBlockPos[betterBlockPos.m_62825721() - betterBlockPos2.m_62825721() + 2];

      for (int j = 0; j < betterBlockPosArr.length; j++) {
         betterBlockPosArr[j] = new BetterBlockPos(betterBlockPos.m_32364273() - n, betterBlockPos.m_62825721() + 1 - j, betterBlockPos.m_23514936() - n2);
      }

      return betterBlockPosArr;
   }

   private C_28786548 avoid() {
      for (int j = 0; j < 15; j++) {
         C_15815210 blockState = this.ctx.world().m_77852500(this.ctx.playerFeet().down2(j));
         if (blockState.m_41958956() == C_53524147.f_29789050) {
            return (C_28786548)blockState.m_55588988(C_22534799.f_29282944);
         }
      }

      return null;
   }

   public int getInventorySlot(C_88708284 stack) {
      for (int j = 0; j <= 8; j++) {
         C_88708284 stackInSlot = this.ctx.player().f_29439708.m_87969967(j);
         if (stackInSlot != null && stackInSlot.m_52048659(stack)) {
            return j;
         }
      }

      return 0;
   }

   private boolean willPlaceBucket() {
      CalculationContext calculationContext = new CalculationContext(this.baritone);
      MutableMoveResult mutableMoveResult = new MutableMoveResult();
      return MovementDescend.dynamicFallCost(
         calculationContext,
         this.src.x2,
         this.src.y2,
         this.src.z2,
         this.dest.x2,
         this.dest.z2,
         0.0,
         calculationContext.get(this.dest.x2, this.src.y2 - 2, this.dest.z2),
         mutableMoveResult
      );
   }

   public MovementFall(IBaritone baritone2, BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      super(baritone2, betterBlockPos, betterBlockPos2, buildPositionsToBreak(betterBlockPos, betterBlockPos2));
   }

   @Override
   public double calculateCost(CalculationContext calculationContext) {
      MutableMoveResult mutableMoveResult = new MutableMoveResult();
      MovementDescend.cost(calculationContext, this.src.x2, this.src.y2, this.src.z2, this.dest.x2, this.dest.z2, mutableMoveResult);
      return mutableMoveResult.y != this.dest.y2 ? 1000000.0 : mutableMoveResult.cost;
   }

   @Override
   public boolean safeToCancel(MovementState movementState) {
      return this.ctx.playerFeet().equals(this.src) || movementState.getStatus() != MovementStatus.RUNNING;
   }

   @Override
   public boolean prepared(MovementState movementState) {
      if (movementState.getStatus() == MovementStatus.WAITING) {
         return true;
      } else {
         for (int j = 0; j < 4 && j < this.positionsToBreak.length; j++) {
            if (!MovementHelper.canWalkThrough(this.ctx, this.positionsToBreak[j])) {
               return super.prepared(movementState);
            }
         }

         return true;
      }
   }

   @Override
   public MovementState updateState(MovementState movementState) {
      super.updateState(movementState);
      if (movementState.getStatus() != MovementStatus.RUNNING) {
         return movementState;
      } else {
         BetterBlockPos betterBlockPos = this.ctx.playerFeet();
         Rotation rotation = RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations());
         Rotation rotation2 = null;
         C_81592558 block = this.ctx.world().m_77852500(this.dest).m_41958956();
         boolean flag = block == C_53524147.f_21368115 || block == C_53524147.f_05793737;
         if (!flag && this.willPlaceBucket() && !betterBlockPos.equals(this.dest)) {
            if (!CalculationContext.hasWaterBucket(this.ctx.player()) || this.ctx.world().f_00524883.m_94051470() == -1) {
               return movementState.setStatus(MovementStatus.UNREACHABLE);
            }

            if (this.ctx.player().f_31030949 - this.dest.m_62825721() < this.ctx.playerController().getBlockReachDistance() && !this.ctx.player().f_47825615) {
               this.ctx.player().f_29439708.f_13682807 = this.getInventorySlot(STACK_BUCKET_WATER);
               rotation2 = new Rotation(rotation.getYaw(), 90.0F);
               if (this.ctx.isLookingAt(this.dest) || this.ctx.isLookingAt(this.dest.down2())) {
                  movementState.setInput(Input.CLICK_RIGHT, true);
               }
            }
         }

         if (rotation2 != null) {
            movementState.setTarget(new MovementTarget(rotation2, true));
         } else {
            movementState.setTarget(new MovementTarget(rotation, false));
         }

         if (betterBlockPos.equals(this.dest) && (this.ctx.player().f_31030949 - betterBlockPos.m_62825721() < 0.094 || flag)) {
            if (!flag) {
               return movementState.setStatus(MovementStatus.SUCCESS);
            }

            if (CalculationContext.hasWaterBucket(this.ctx.player())) {
               this.ctx.player().f_29439708.f_13682807 = this.getInventorySlot(STACK_BUCKET_EMPTY);
               if (this.ctx.player().f_35148123 >= 0.0) {
                  return movementState.setInput(Input.CLICK_RIGHT, true);
               }

               return movementState;
            }

            if (this.ctx.player().f_35148123 >= 0.0) {
               return movementState.setStatus(MovementStatus.SUCCESS);
            }
         }

         C_94584382 blockPosCenter = VecUtils.getBlockPosCenter(this.dest);
         if (Math.abs(this.ctx.player().f_78826675 + this.ctx.player().f_24826402 - blockPosCenter.f_96140729) > 0.1
            || Math.abs(this.ctx.player().f_97691941 + this.ctx.player().f_21201587 - blockPosCenter.f_88390642) > 0.1) {
            if (!this.ctx.player().f_47825615 && Math.abs(this.ctx.player().f_35148123) > 0.4) {
               movementState.setInput(Input.SNEAK, true);
            }

            movementState.setInput(Input.MOVE_FORWARD, true);
         }

         Object obj = Optional.ofNullable(this.avoid()).map(C_28786548::m_50026159).orElse(null);
         if (obj == null) {
            obj = this.src.m_28074946(this.dest);
         } else {
            double d = Math.abs(
                  ((C_93816630)obj).m_32364273() * (blockPosCenter.f_96140729 - ((C_93816630)obj).m_32364273() / 2.0 - this.ctx.player().f_78826675)
               )
               + Math.abs(((C_93816630)obj).m_23514936() * (blockPosCenter.f_88390642 - ((C_93816630)obj).m_23514936() / 2.0 - this.ctx.player().f_97691941));
            if (d < 0.6) {
               movementState.setInput(Input.MOVE_FORWARD, true);
            } else if (!this.ctx.player().f_47825615) {
               movementState.setInput(Input.SNEAK, false);
            }
         }

         if (rotation2 == null) {
            C_94584382 vec = new C_94584382(
               blockPosCenter.f_96140729 + 0.125 * ((C_93816630)obj).m_32364273(),
               blockPosCenter.f_95060918,
               blockPosCenter.f_88390642 + 0.125 * ((C_93816630)obj).m_23514936()
            );
            movementState.setTarget(new MovementTarget(RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), vec, this.ctx.playerRotations()), false));
         }

         return movementState;
      }
   }

   @Override
   public Set calculateValidPositions() {
      HashSet set = new HashSet();
      set.add(this.src);

      for (int j = this.src.y2 - this.dest.y2; j >= 0; j--) {
         set.add(this.dest.up2(j));
      }

      return set;
   }
}
