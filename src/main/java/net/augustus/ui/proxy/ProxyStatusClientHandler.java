package net.augustus.ui.proxy;

import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_09234308;
import net.minecraft.unmapped.C_38271450;
import net.minecraft.unmapped.C_52280265;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;

public final class ProxyStatusClientHandler implements C_09234308 {
   public final boolean[] reachableFlag;
   public final C_05587068 networkManager;

   public void m_13942618(C_95231345 component) {
   }

   public ProxyStatusClientHandler(boolean[] flags, C_05587068 networkManager2) {
      this.reachableFlag = flags;
      this.networkManager = networkManager2;
   }

   public void m_71997204(C_38271450 packet) {
   }

   public void m_17483587(C_52280265 packet) {
      this.reachableFlag[0] = true;
      this.networkManager.m_13595665(new C_69136080("Finished"));
   }
}
