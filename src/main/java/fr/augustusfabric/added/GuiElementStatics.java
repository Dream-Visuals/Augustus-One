package fr.augustusfabric.added;

import net.minecraft.unmapped.C_23014920;

public final class GuiElementStatics {
   public static void drawCenteredString(C_23014920 fontRenderer, String str, int n, int n2, int n3) {
      fontRenderer.m_27673420(str, n - fontRenderer.m_09235706(str) / 2, n2, n3);
   }
}
