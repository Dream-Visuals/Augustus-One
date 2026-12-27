package baritone.pathing.movement;

import baritone.api.utils.BetterBlockPos;
import baritone.pathing.movement.movements.MovementAscend;
import baritone.pathing.movement.movements.MovementDescend;
import baritone.pathing.movement.movements.MovementDiagonal;
import baritone.pathing.movement.movements.MovementDownward;
import baritone.pathing.movement.movements.MovementFall;
import baritone.pathing.movement.movements.MovementParkour;
import baritone.pathing.movement.movements.MovementPillar;
import baritone.pathing.movement.movements.MovementTraverse;
import baritone.utils.pathing.MutableMoveResult;
import net.minecraft.unmapped.C_28786548;

public enum Moves {
   DOWNWARD(0, -1, 0) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementDownward(calculationContext.getBaritone(), betterBlockPos, betterBlockPos.down2());
      }

      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementDownward.cost(calculationContext, n, n2, n3);
      }
   },
   PILLAR(0, 1, 0) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementPillar(calculationContext.getBaritone(), betterBlockPos, betterBlockPos.up2());
      }

      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementPillar.cost(calculationContext, n, n2, n3);
      }
   },
   TRAVERSE_NORTH(0, 0, -1) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementTraverse(calculationContext.getBaritone(), betterBlockPos, betterBlockPos.north2());
      }

      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementTraverse.cost(calculationContext, n, n2, n3, n, n3 - 1);
      }
   },
   TRAVERSE_SOUTH(0, 0, 1) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementTraverse.cost(calculationContext, n, n2, n3, n, n3 + 1);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementTraverse(calculationContext.getBaritone(), betterBlockPos, betterBlockPos.south2());
      }
   },
   TRAVERSE_EAST(1, 0, 0) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementTraverse.cost(calculationContext, n, n2, n3, n + 1, n3);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementTraverse(calculationContext.getBaritone(), betterBlockPos, betterBlockPos.east2());
      }
   },
   TRAVERSE_WEST(-1, 0, 0) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementTraverse.cost(calculationContext, n, n2, n3, n - 1, n3);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementTraverse(calculationContext.getBaritone(), betterBlockPos, betterBlockPos.west2());
      }
   },
   ASCEND_NORTH(0, 1, -1) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementAscend.cost(calculationContext, n, n2, n3, n, n3 - 1);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementAscend(
            calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(betterBlockPos.x2, betterBlockPos.y2 + 1, betterBlockPos.z2 - 1)
         );
      }
   },
   ASCEND_SOUTH(0, 1, 1) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementAscend.cost(calculationContext, n, n2, n3, n, n3 + 1);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementAscend(
            calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(betterBlockPos.x2, betterBlockPos.y2 + 1, betterBlockPos.z2 + 1)
         );
      }
   },
   ASCEND_EAST(1, 1, 0) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementAscend.cost(calculationContext, n, n2, n3, n + 1, n3);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementAscend(
            calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(betterBlockPos.x2 + 1, betterBlockPos.y2 + 1, betterBlockPos.z2)
         );
      }
   },
   ASCEND_WEST(-1, 1, 0) {
      @Override
      public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
         return MovementAscend.cost(calculationContext, n, n2, n3, n - 1, n3);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return new MovementAscend(
            calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(betterBlockPos.x2 - 1, betterBlockPos.y2 + 1, betterBlockPos.z2)
         );
      }
   },
   DESCEND_EAST(1, -1, 0, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return (Movement)(mutableMoveResult.y == betterBlockPos.y2 - 1
            ? new MovementDescend(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            )
            : new MovementFall(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            ));
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDescend.cost(calculationContext, n, n2, n3, n + 1, n3, mutableMoveResult);
      }
   },
   DESCEND_WEST(-1, -1, 0, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return (Movement)(mutableMoveResult.y == betterBlockPos.y2 - 1
            ? new MovementDescend(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            )
            : new MovementFall(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            ));
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDescend.cost(calculationContext, n, n2, n3, n - 1, n3, mutableMoveResult);
      }
   },
   DESCEND_NORTH(0, -1, -1, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return (Movement)(mutableMoveResult.y == betterBlockPos.y2 - 1
            ? new MovementDescend(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            )
            : new MovementFall(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            ));
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDescend.cost(calculationContext, n, n2, n3, n, n3 - 1, mutableMoveResult);
      }
   },
   DESCEND_SOUTH(0, -1, 1, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return (Movement)(mutableMoveResult.y == betterBlockPos.y2 - 1
            ? new MovementDescend(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            )
            : new MovementFall(
               calculationContext.getBaritone(), betterBlockPos, new BetterBlockPos(mutableMoveResult.x, mutableMoveResult.y, mutableMoveResult.z)
            ));
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDescend.cost(calculationContext, n, n2, n3, n, n3 + 1, mutableMoveResult);
      }
   },
   DIAGONAL_NORTHEAST(1, 0, -1, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return new MovementDiagonal(
            calculationContext.getBaritone(), betterBlockPos, C_28786548.f_85894169, C_28786548.f_13837784, mutableMoveResult.y - betterBlockPos.y2
         );
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDiagonal.cost(calculationContext, n, n2, n3, n + 1, n3 - 1, mutableMoveResult);
      }
   },
   DIAGONAL_NORTHWEST(-1, 0, -1, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return new MovementDiagonal(
            calculationContext.getBaritone(), betterBlockPos, C_28786548.f_85894169, C_28786548.f_22873477, mutableMoveResult.y - betterBlockPos.y2
         );
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDiagonal.cost(calculationContext, n, n2, n3, n - 1, n3 - 1, mutableMoveResult);
      }
   },
   DIAGONAL_SOUTHEAST(1, 0, 1, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return new MovementDiagonal(
            calculationContext.getBaritone(), betterBlockPos, C_28786548.f_69435489, C_28786548.f_13837784, mutableMoveResult.y - betterBlockPos.y2
         );
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDiagonal.cost(calculationContext, n, n2, n3, n + 1, n3 + 1, mutableMoveResult);
      }
   },
   DIAGONAL_SOUTHWEST(-1, 0, 1, false, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         MutableMoveResult mutableMoveResult = new MutableMoveResult();
         this.apply(calculationContext, betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, mutableMoveResult);
         return new MovementDiagonal(
            calculationContext.getBaritone(), betterBlockPos, C_28786548.f_69435489, C_28786548.f_22873477, mutableMoveResult.y - betterBlockPos.y2
         );
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementDiagonal.cost(calculationContext, n, n2, n3, n - 1, n3 + 1, mutableMoveResult);
      }
   },
   PARKOUR_NORTH(0, 0, -4, true, true) {
      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementParkour.cost(calculationContext, n, n2, n3, C_28786548.f_85894169, mutableMoveResult);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return MovementParkour.cost(calculationContext, betterBlockPos, C_28786548.f_85894169);
      }
   },
   PARKOUR_SOUTH(0, 0, 4, true, true) {
      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementParkour.cost(calculationContext, n, n2, n3, C_28786548.f_69435489, mutableMoveResult);
      }

      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return MovementParkour.cost(calculationContext, betterBlockPos, C_28786548.f_69435489);
      }
   },
   PARKOUR_EAST(4, 0, 0, true, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return MovementParkour.cost(calculationContext, betterBlockPos, C_28786548.f_13837784);
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementParkour.cost(calculationContext, n, n2, n3, C_28786548.f_13837784, mutableMoveResult);
      }
   },
   PARKOUR_WEST(-4, 0, 0, true, true) {
      @Override
      public Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
         return MovementParkour.cost(calculationContext, betterBlockPos, C_28786548.f_22873477);
      }

      @Override
      public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
         MovementParkour.cost(calculationContext, n, n2, n3, C_28786548.f_22873477, mutableMoveResult);
      }
   };

   public final boolean dynamicXZ;
   public final boolean dynamicY;
   public final int xOffset;
   public final int yOffset;
   public final int zOffset;

   public void apply(CalculationContext calculationContext, int n, int n2, int n3, MutableMoveResult mutableMoveResult) {
      if (!this.dynamicXZ && !this.dynamicY) {
         mutableMoveResult.x = n + this.xOffset;
         mutableMoveResult.y = n2 + this.yOffset;
         mutableMoveResult.z = n3 + this.zOffset;
         mutableMoveResult.cost = this.cost(calculationContext, n, n2, n3);
      } else {
         throw new UnsupportedOperationException();
      }
   }

   private Moves(int n, int n2, int n3, boolean flag, boolean flag2) {
      this.xOffset = n;
      this.yOffset = n2;
      this.zOffset = n3;
      this.dynamicXZ = flag;
      this.dynamicY = flag2;
   }

   public abstract Movement apply0(CalculationContext calculationContext, BetterBlockPos betterBlockPos);

   public double cost(CalculationContext calculationContext, int n, int n2, int n3) {
      throw new UnsupportedOperationException();
   }

   private Moves(int n, int n2, int n3) {
      this(n, n2, n3, false, false);
   }
}
