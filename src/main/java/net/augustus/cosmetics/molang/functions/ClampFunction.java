package net.augustus.cosmetics.molang.functions;

import net.augustus.cosmetics.molang.MolangMathUtil;
import net.augustus.cosmetics.molang.ast.MolangValue;

public class ClampFunction extends MolangFunction {
   public ClampFunction(MolangValue[] molangValues, String str) throws Exception {
      super(molangValues, str);
   }

   @Override
   public double get() {
      return MolangMathUtil.clamp(this.getArg(0), this.getArg(1), this.getArg(2));
   }

   @Override
   public int getRequiredArguments() {
      return 3;
   }
}
