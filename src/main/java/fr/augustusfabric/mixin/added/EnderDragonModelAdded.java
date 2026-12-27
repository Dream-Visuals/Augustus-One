package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_21753396;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_83946278;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_21753396.class)
public abstract class EnderDragonModelAdded extends C_21753396 {
   protected EnderDragonModelAdded() {
      super(0.0F);
   }

   @Shadow private net.minecraft.unmapped.C_94760802 f_05667523;
   @Shadow private net.minecraft.unmapped.C_94760802 f_07240566;
   @Shadow private net.minecraft.unmapped.C_94760802 f_07448219;
   @Shadow private net.minecraft.unmapped.C_94760802 f_22559192;
   @Shadow private net.minecraft.unmapped.C_94760802 f_25672826;
   @Shadow private net.minecraft.unmapped.C_94760802 f_28391604;
   @Shadow private net.minecraft.unmapped.C_94760802 f_33410198;
   @Shadow private net.minecraft.unmapped.C_94760802 f_35930222;
   @Shadow private net.minecraft.unmapped.C_94760802 f_54185914;
   @Shadow private net.minecraft.unmapped.C_94760802 f_63992902;
   @Shadow private net.minecraft.unmapped.C_94760802 f_96827930;
   @Shadow private net.minecraft.unmapped.C_94760802 f_97792254;
   @Shadow private float f_98099799;
   @Shadow protected abstract float m_78341484(double d);

   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
      C_37925375.m_55305366();
      C_83946278 entityDragon = (C_83946278)entity;
      float f7 = entityDragon.f_27615520 + (entityDragon.f_13564458 - entityDragon.f_27615520) * this.f_98099799;
      this.f_33410198.f_15806199 = (float)(Math.sin(f7 * (float) Math.PI * 2.0F) + 1.0) * 0.2F;
      float f8 = (float)(Math.sin(f7 * (float) Math.PI * 2.0F - 1.0F) + 1.0);
      f8 = (f8 * f8 * 1.0F + f8 * 2.0F) * 0.05F;
      C_37925375.m_36201038(0.0F, f8 - 2.0F, -3.0F);
      C_37925375.m_51248307(f8 * 2.0F, 1.0F, 0.0F, 0.0F);
      float f9 = -30.0F;
      float f10 = 0.0F;
      float f11 = 1.5F;
      double[] movementOffsets = entityDragon.m_99796688(6, this.f_98099799);
      float f12 = this.m_78341484(entityDragon.m_99796688(5, this.f_98099799)[0] - entityDragon.m_99796688(10, this.f_98099799)[0]);
      float f13 = this.m_78341484(entityDragon.m_99796688(5, this.f_98099799)[0] + f12 / 2.0F);
      f9 += 2.0F;
      float f14 = f7 * (float) Math.PI * 2.0F;
      f9 = 20.0F;
      float f15 = -12.0F;

      for (int i = 0; i < 5; i++) {
         double[] movementOffsets2 = entityDragon.m_99796688(5 - i, this.f_98099799);
         float f16 = (float)Math.cos(i * 0.45F + f14) * 0.15F;
         this.f_35930222.f_79014262 = this.m_78341484(movementOffsets2[0] - movementOffsets[0]) * (float) Math.PI / 180.0F * f11;
         this.f_35930222.f_15806199 = f16 + (float)(movementOffsets2[1] - movementOffsets[1]) * (float) Math.PI / 180.0F * f11 * 5.0F;
         this.f_35930222.f_52640217 = -this.m_78341484(movementOffsets2[0] - f13) * (float) Math.PI / 180.0F * f11;
         this.f_35930222.f_84162593 = f9;
         this.f_35930222.f_99846060 = f15;
         this.f_35930222.f_79022849 = f10;
         f9 = (float)(f9 + Math.sin(this.f_35930222.f_15806199) * 10.0);
         f15 = (float)(f15 - Math.cos(this.f_35930222.f_79014262) * Math.cos(this.f_35930222.f_15806199) * 10.0);
         f10 = (float)(f10 - Math.sin(this.f_35930222.f_79014262) * Math.cos(this.f_35930222.f_15806199) * 10.0);
         this.f_35930222.m_71968273(f6);
      }

      this.f_22559192.f_84162593 = f9;
      this.f_22559192.f_99846060 = f15;
      this.f_22559192.f_79022849 = f10;
      double[] movementOffsets3 = entityDragon.m_99796688(0, this.f_98099799);
      this.f_22559192.f_79014262 = this.m_78341484(movementOffsets3[0] - movementOffsets[0]) * (float) Math.PI / 180.0F * 1.0F;
      this.f_22559192.f_52640217 = -this.m_78341484(movementOffsets3[0] - f13) * (float) Math.PI / 180.0F * 1.0F;
      this.f_22559192.m_71968273(f6);
      C_37925375.m_55305366();
      C_37925375.m_36201038(0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(-f12 * f11 * 1.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_36201038(0.0F, -1.0F, 0.0F);
      this.f_54185914.f_52640217 = 0.0F;
      this.f_54185914.m_71968273(f6);

      for (int j = 0; j < 2; j++) {
         C_37925375.m_15324905();
         float f17 = f7 * (float) Math.PI * 2.0F;
         this.f_07448219.f_15806199 = 0.125F - (float)Math.cos(f17) * 0.2F;
         this.f_07448219.f_79014262 = 0.25F;
         this.f_07448219.f_52640217 = (float)(Math.sin(f17) + 0.125) * 0.8F;
         this.f_25672826.f_52640217 = -((float)(Math.sin(f17 + 2.0F) + 0.5)) * 0.75F;
         this.f_96827930.f_15806199 = 1.0F + f8 * 0.1F;
         this.f_63992902.f_15806199 = 0.5F + f8 * 0.1F;
         this.f_28391604.f_15806199 = 0.75F + f8 * 0.1F;
         this.f_07240566.f_15806199 = 1.3F + f8 * 0.1F;
         this.f_97792254.f_15806199 = -0.5F - f8 * 0.1F;
         this.f_05667523.f_15806199 = 0.75F + f8 * 0.1F;
         this.f_07448219.m_71968273(f6);
         this.f_07240566.m_71968273(f6);
         this.f_96827930.m_71968273(f6);
         C_37925375.m_77345436(-1.0F, 1.0F, 1.0F);
         if (j == 0) {
            C_37925375.m_87800947(1028);
         }
      }

      C_37925375.m_23590488();
      C_37925375.m_87800947(1029);
      C_37925375.m_96682108();
      float f18 = -((float)Math.sin(f7 * (float) Math.PI * 2.0F)) * 0.0F;
      f14 = f7 * (float) Math.PI * 2.0F;
      f9 = 10.0F;
      f15 = 60.0F;
      f10 = 0.0F;
      movementOffsets = entityDragon.m_99796688(11, this.f_98099799);

      for (int k = 0; k < 12; k++) {
         movementOffsets3 = entityDragon.m_99796688(12 + k, this.f_98099799);
         f18 = (float)(f18 + Math.sin(k * 0.45F + f14) * 0.05F);
         this.f_35930222.f_79014262 = (this.m_78341484(movementOffsets3[0] - movementOffsets[0]) * f11 + 180.0F) * (float) Math.PI / 180.0F;
         this.f_35930222.f_15806199 = f18 + (float)(movementOffsets3[1] - movementOffsets[1]) * (float) Math.PI / 180.0F * f11 * 5.0F;
         this.f_35930222.f_52640217 = this.m_78341484(movementOffsets3[0] - f13) * (float) Math.PI / 180.0F * f11;
         this.f_35930222.f_84162593 = f9;
         this.f_35930222.f_99846060 = f15;
         this.f_35930222.f_79022849 = f10;
         f9 = (float)(f9 + Math.sin(this.f_35930222.f_15806199) * 10.0);
         f15 = (float)(f15 - Math.cos(this.f_35930222.f_79014262) * Math.cos(this.f_35930222.f_15806199) * 10.0);
         f10 = (float)(f10 - Math.sin(this.f_35930222.f_79014262) * Math.cos(this.f_35930222.f_15806199) * 10.0);
         this.f_35930222.m_71968273(f6);
      }

      C_37925375.m_23590488();
   }
}
