package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40633477;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44722841;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_40633477.class)
public abstract class HorseModelAdded extends C_40633477 {
   @Shadow private net.minecraft.unmapped.C_94760802 f_00405290;
   @Shadow private net.minecraft.unmapped.C_94760802 f_02843417;
   @Shadow private net.minecraft.unmapped.C_94760802 f_03685061;
   @Shadow private net.minecraft.unmapped.C_94760802 f_04376892;
   @Shadow private net.minecraft.unmapped.C_94760802 f_04455293;
   @Shadow private net.minecraft.unmapped.C_94760802 f_13752386;
   @Shadow private net.minecraft.unmapped.C_94760802 f_14595013;
   @Shadow private net.minecraft.unmapped.C_94760802 f_18378131;
   @Shadow private net.minecraft.unmapped.C_94760802 f_18742888;
   @Shadow private net.minecraft.unmapped.C_94760802 f_20056527;
   @Shadow private net.minecraft.unmapped.C_94760802 f_20197072;
   @Shadow private net.minecraft.unmapped.C_94760802 f_26198617;
   @Shadow private net.minecraft.unmapped.C_94760802 f_28550733;
   @Shadow private net.minecraft.unmapped.C_94760802 f_33929686;
   @Shadow private net.minecraft.unmapped.C_94760802 f_39398560;
   @Shadow private net.minecraft.unmapped.C_94760802 f_42873270;
   @Shadow private net.minecraft.unmapped.C_94760802 f_47400315;
   @Shadow private net.minecraft.unmapped.C_94760802 f_51495516;
   @Shadow private net.minecraft.unmapped.C_94760802 f_53740633;
   @Shadow private net.minecraft.unmapped.C_94760802 f_56964777;
   @Shadow private net.minecraft.unmapped.C_94760802 f_59163839;
   @Shadow private net.minecraft.unmapped.C_94760802 f_59838903;
   @Shadow private net.minecraft.unmapped.C_94760802 f_66159374;
   @Shadow private net.minecraft.unmapped.C_94760802 f_68621800;
   @Shadow private net.minecraft.unmapped.C_94760802 f_69181702;
   @Shadow private net.minecraft.unmapped.C_94760802 f_69308874;
   @Shadow private net.minecraft.unmapped.C_94760802 f_71878598;
   @Shadow private net.minecraft.unmapped.C_94760802 f_72809771;
   @Shadow private net.minecraft.unmapped.C_94760802 f_83094844;
   @Shadow private net.minecraft.unmapped.C_94760802 f_83377315;
   @Shadow private net.minecraft.unmapped.C_94760802 f_83557125;
   @Shadow private net.minecraft.unmapped.C_94760802 f_88625619;
   @Shadow private net.minecraft.unmapped.C_94760802 f_88855723;
   @Shadow private net.minecraft.unmapped.C_94760802 f_89871808;
   @Shadow private net.minecraft.unmapped.C_94760802 f_93943029;
   @Shadow private net.minecraft.unmapped.C_94760802 f_95932002;
   @Shadow private net.minecraft.unmapped.C_94760802 f_98616147;

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      C_44722841 entityHorse = (C_44722841)entity;
      int horseType = entityHorse.m_24899657();
      float grassEatingAmount = entityHorse.m_80258358(0.0F);
      boolean isAdultHorse = entityHorse.m_93954379();
      boolean flag2 = isAdultHorse && entityHorse.m_86223599();
      boolean flag3 = isAdultHorse && entityHorse.m_75141225();
      boolean flag4 = horseType == 1 || horseType == 2;
      float horseSize = entityHorse.m_42278555();
      boolean flag5 = entityHorse.f_31600557 != null;
      if (flag2) {
         this.f_14595013.m_71968273(f6);
         this.f_59163839.m_71968273(f6);
         this.f_66159374.m_71968273(f6);
         this.f_93943029.m_71968273(f6);
         this.f_69308874.m_71968273(f6);
         this.f_71878598.m_71968273(f6);
         this.f_33929686.m_71968273(f6);
         this.f_72809771.m_71968273(f6);
         this.f_42873270.m_71968273(f6);
         this.f_83377315.m_71968273(f6);
         if (flag5) {
            this.f_68621800.m_71968273(f6);
            this.f_20056527.m_71968273(f6);
         }
      }

      if (!isAdultHorse) {
         C_37925375.m_55305366();
         C_37925375.m_77345436(horseSize, 0.5F + horseSize * 0.5F, horseSize);
         C_37925375.m_36201038(0.0F, 0.95F * (1.0F - horseSize), 0.0F);
      }

      this.f_18378131.m_71968273(f6);
      this.f_88625619.m_71968273(f6);
      this.f_47400315.m_71968273(f6);
      this.f_18742888.m_71968273(f6);
      this.f_83557125.m_71968273(f6);
      this.f_03685061.m_71968273(f6);
      this.f_56964777.m_71968273(f6);
      this.f_59838903.m_71968273(f6);
      this.f_88855723.m_71968273(f6);
      this.f_00405290.m_71968273(f6);
      this.f_04455293.m_71968273(f6);
      this.f_28550733.m_71968273(f6);
      if (!isAdultHorse) {
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         C_37925375.m_77345436(horseSize, horseSize, horseSize);
         C_37925375.m_36201038(0.0F, 1.35F * (1.0F - horseSize), 0.0F);
      }

      this.f_69181702.m_71968273(f6);
      this.f_26198617.m_71968273(f6);
      this.f_39398560.m_71968273(f6);
      this.f_51495516.m_71968273(f6);
      this.f_83094844.m_71968273(f6);
      this.f_98616147.m_71968273(f6);
      if (!isAdultHorse) {
         C_37925375.m_23590488();
         C_37925375.m_55305366();
         float f7 = 0.5F + horseSize * horseSize * 0.5F;
         C_37925375.m_77345436(f7, f7, f7);
         if (grassEatingAmount <= 0.0F) {
            C_37925375.m_36201038(0.0F, 1.35F * (1.0F - horseSize), 0.0F);
         } else {
            C_37925375.m_36201038(
               0.0F,
               0.9F * (1.0F - horseSize) * grassEatingAmount + 1.35F * (1.0F - horseSize) * (1.0F - grassEatingAmount),
               0.15F * (1.0F - horseSize) * grassEatingAmount
            );
         }
      }

      if (flag4) {
         this.f_04376892.m_71968273(f6);
         this.f_95932002.m_71968273(f6);
      } else {
         this.f_20197072.m_71968273(f6);
         this.f_53740633.m_71968273(f6);
      }

      this.f_13752386.m_71968273(f6);
      if (!isAdultHorse) {
         C_37925375.m_23590488();
      }

      if (flag3) {
         this.f_02843417.m_71968273(f6);
         this.f_89871808.m_71968273(f6);
      }
   }
}
