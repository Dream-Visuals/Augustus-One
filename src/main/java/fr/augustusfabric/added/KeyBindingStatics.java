package fr.augustusfabric.added;

import java.util.ArrayList;
import java.util.Set;
import net.augustus.Augustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_31402669;
import net.minecraft.unmapped.C_76792751;

public final class KeyBindingStatics {
   public static C_31402669 movementHash = new C_31402669();
   public static ArrayList pressedMovementKeys = new ArrayList();

   public static void rebuildMovementKeyMap() {
      C_76792751 gameSettings = Minecraft.m_20213497().f_58088711;
      if (gameSettings != null) {
         movementHash.m_17189520();
         pressedMovementKeys.clear();

         for (C_23708450 keyBinding : C_23708450.f_86625213) {
            int keyCode2 = keyBinding.f_57264828;
            if (keyCode2 == gameSettings.f_15607202.m_31350030()
               || keyCode2 == gameSettings.f_46759128.m_31350030()
               || keyCode2 == gameSettings.f_20678369.m_31350030()
               || keyCode2 == gameSettings.f_25268871.m_31350030()) {
               movementHash.m_84318402(keyBinding.f_57264828, keyBinding);
            }
         }
      }
   }

   public static void unPressKeysExcept(Set set) {
      Augustus.getInstance().getModuleManager().saveMoveKeys.savedKeyStates.clear();

      for (C_23708450 keyBinding : C_23708450.f_86625213) {
         if (set == null || !set.contains(keyBinding.f_57264828)) {
            Augustus.getInstance().getModuleManager().saveMoveKeys.saveKeyState(keyBinding);
            keyBinding.m_71844226();
         }
      }

      pressedMovementKeys.clear();
   }

   public static ArrayList getPressedMovementKeys() {
      return pressedMovementKeys;
   }
}
