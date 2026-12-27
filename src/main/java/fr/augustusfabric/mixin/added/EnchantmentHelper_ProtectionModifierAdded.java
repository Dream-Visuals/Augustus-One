package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_47465897.C_83657349;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_83657349.class)
public abstract class EnchantmentHelper_ProtectionModifierAdded {
   @Shadow private net.minecraft.unmapped.C_83334639 f_84291259;

   public int getDamageModifier(C_24720596 enchantment, int n) {
      return enchantment.m_43595178(n, this.f_84291259);
   }
}
