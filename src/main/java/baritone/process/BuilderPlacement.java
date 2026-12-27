package baritone.process;

import baritone.api.utils.Rotation;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;

public class BuilderPlacement {
   private final int hotbarSelection;
   private final C_32594356 placeAgainst;
   private final C_28786548 side;
   private final Rotation rot;

   public static int getHotbarSelection(BuilderPlacement builderPlacement) {
      return builderPlacement.hotbarSelection;
   }

   public static Rotation getRot(BuilderPlacement builderPlacement) {
      return builderPlacement.rot;
   }

   public static C_32594356 getPlaceAgainst(BuilderPlacement builderPlacement) {
      return builderPlacement.placeAgainst;
   }

   public static C_28786548 getSide(BuilderPlacement builderPlacement) {
      return builderPlacement.side;
   }

   public BuilderPlacement(int n, C_32594356 pos, C_28786548 facing, Rotation rotation) {
      this.hotbarSelection = n;
      this.placeAgainst = pos;
      this.side = facing;
      this.rot = rotation;
   }
}
