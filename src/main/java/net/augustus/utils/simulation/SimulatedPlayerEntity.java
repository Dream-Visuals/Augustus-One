package net.augustus.utils.simulation;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88014908;

public class SimulatedPlayerEntity extends C_57778754 {
   public SimulatedPlayerEntity(Minecraft mc2, C_64041439 world, C_88014908 netHandlerPlayClient, C_00535600 statFileWriter) {
      super(mc2, world, netHandlerPlayClient, statFileWriter);
   }
}
