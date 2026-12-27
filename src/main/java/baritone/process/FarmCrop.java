package baritone.process;

import baritone.Baritone;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_27773343;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_62147686;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_67629120;
import net.minecraft.unmapped.C_80821451;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_98800562;

public enum FarmCrop {
   WHEAT((C_62147686)C_53524147.f_58017041),
   CARROTS((C_62147686)C_53524147.f_65571658),
   POTATOES((C_62147686)C_53524147.f_69806006),
   PUMPKIN(C_53524147.f_51274940, obj -> true),
   MELON(C_53524147.f_17924149, obj -> true),
   NETHERWART(C_53524147.f_72030004, obj -> (Integer)((C_15815210)obj).m_55588988(C_27773343.f_25963615) >= 3),
   COCOA(C_53524147.f_62113962, obj -> (Integer)((C_15815210)obj).m_55588988(C_98800562.f_41819281) >= 2),
   SUGARCANE(C_53524147.f_39723352, null) {
      @Override
      public boolean readyToHarvest(C_64041439 world, C_32594356 pos, C_15815210 state) {
         return (Boolean)Baritone.settings().replantCrops.value ? world.m_77852500(pos.m_23145905()).m_41958956() instanceof C_67629120 : true;
      }
   },
   CACTUS(C_53524147.f_48033448, null) {
      @Override
      public boolean readyToHarvest(C_64041439 world, C_32594356 pos, C_15815210 state) {
         return (Boolean)Baritone.settings().replantCrops.value ? world.m_77852500(pos.m_23145905()).m_41958956() instanceof C_80821451 : true;
      }
   };

   public final C_81592558 block;
   public final Predicate readyToHarvest;

   private FarmCrop(C_81592558 block2, Predicate predicate) {
      this.block = block2;
      this.readyToHarvest = predicate;
   }

   private FarmCrop(C_62147686 blockCrops) {
      this(blockCrops, obj -> (Integer)((C_15815210)obj).m_55588988(C_62147686.f_02347137) >= 7);
   }

   public boolean readyToHarvest(C_64041439 world, C_32594356 pos, C_15815210 state) {
      return this.readyToHarvest.test(state);
   }
}
