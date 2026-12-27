package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.Ctors;
import net.augustus.ui.multiplayer.ServerListHost;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_11317765;
import net.minecraft.unmapped.C_16782368;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_70802293.C_67849684;
import net.minecraft.unmapped.C_90932323.C_14718929;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_11317765.class)
public abstract class MultiplayerServerListWidgetAdded extends C_11317765 {
   protected MultiplayerServerListWidgetAdded() {
      super((net.minecraft.unmapped.C_84978437)null, (net.minecraft.client.Minecraft)null, (int)0, (int)0, (int)0, (int)0, (int)0);
   }

   @Shadow @Final private net.minecraft.unmapped.C_84978437 f_34870526;
   @Shadow @Final private net.minecraft.unmapped.C_90932323.C_14718929 f_38737470;
   @Shadow @Final private java.util.List f_59814912;
   @Shadow private int f_71055592;

   public CopyOnWriteArrayList serverListLan;

   public int getSelectedSlotIndex() {
      return this.f_71055592;
   }

   public void loadInternetServers(C_57884255 serverList) {
      this.f_59814912.clear();

      for (int i = 0; i < serverList.m_39715249(); i++) {
         this.f_59814912.add(Ctors.new_ServerListEntryWidget((ServerListHost)this.f_34870526, serverList.m_74634226(i)));
      }
   }

   public void setLanServerList(List list) {
      this.serverListLan.clear();

      for (C_67849684 lanServer : (Iterable<C_67849684>)list) {
         this.serverListLan.add(new C_16782368(this.f_34870526, lanServer));
      }
   }

   public int augustus$patch$MultiplayerServerListWidget$getScrollbarPosition() {
      return super.m_11670522() + 30;
   }

   @Inject(method = "m_11670522()I", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getScrollbarPosition$0(CallbackInfoReturnable cir) {
      Integer integer = this.augustus$patch$MultiplayerServerListWidget$getScrollbarPosition();
      cir.setReturnValue(integer);
   }

   public int augustus$patch$MultiplayerServerListWidget$size() {
      return this.f_59814912.size() + 1 + this.serverListLan.size();
   }

   @Inject(method = "m_87897431()I", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$size$1(CallbackInfoReturnable cir) {
      Integer integer = this.augustus$patch$MultiplayerServerListWidget$size();
      cir.setReturnValue(integer);
   }

   public boolean augustus$patch$MultiplayerServerListWidget$isEntrySelected(int n) {
      return n == this.f_71055592;
   }

   @Inject(method = "m_62450030(I)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$isEntrySelected$2(int n, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$MultiplayerServerListWidget$isEntrySelected(n);
      cir.setReturnValue(result);
   }

   public int augustus$patch$MultiplayerServerListWidget$getRowWidth() {
      return super.m_77111189() + 85;
   }

   @Inject(method = "m_77111189()I", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getRowWidth$3(CallbackInfoReturnable cir) {
      Integer integer = this.augustus$patch$MultiplayerServerListWidget$getRowWidth();
      cir.setReturnValue(integer);
   }

   public C_14718929 augustus$patch$MultiplayerServerListWidget$getEntry(int n) {
      if (n < this.f_59814912.size()) {
         return (C_14718929)this.f_59814912.get(n);
      } else {
         n -= this.f_59814912.size();
         return n == 0 ? this.f_38737470 : (C_14718929)this.serverListLan.get(--n);
      }
   }

   @Inject(method = "m_35436980(I)Lnet/minecraft/unmapped/C_90932323$C_14718929;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getEntry$4(int n, CallbackInfoReturnable cir) {
      C_14718929 value = this.augustus$patch$MultiplayerServerListWidget$getEntry(n);
      cir.setReturnValue(value);
   }

   public void augustus$patch$MultiplayerServerListWidget$setCurrentServerIndex(int n) {
      this.f_71055592 = n;
   }

   @Inject(method = "m_57685626(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setCurrentServerIndex$5(int n, CallbackInfo ci) {
      this.augustus$patch$MultiplayerServerListWidget$setCurrentServerIndex(n);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_84978437;Lnet/minecraft/client/Minecraft;IIIII)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_84978437 value, Minecraft mc, int n, int n2, int n3, int n4, int n5, CallbackInfo ci) {
      this.serverListLan = new CopyOnWriteArrayList();
   }
}
