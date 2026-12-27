package fr.augustusfabric.mixin.added;

import net.augustus.events.EventTimerUpdate;
import net.augustus.events.listeners.TimerUpdateListener;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82837181;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_82837181.class)
public abstract class TickTimerAdded extends C_82837181 {
   protected TickTimerAdded() {
      super(0.0F);
   }

   @Shadow private double f_09637459;
   @Shadow private long f_18784670;
   @Shadow private float f_22484848;
   @Shadow private long f_25427602;
   @Shadow private double f_42660533;
   @Shadow private long f_75312404;

   public void copyFrom(C_82837181 timer) {
      this.f_22484848 = ((TickTimerAdded)timer).f_22484848;
      this.f_92994442 = timer.f_92994442;
      this.f_09102819 = timer.f_09102819;
      this.f_15357361 = timer.f_15357361;
      this.f_42660533 = ((TickTimerAdded)timer).f_42660533;
      this.f_18784670 = ((TickTimerAdded)timer).f_18784670;
      this.f_75312404 = ((TickTimerAdded)timer).f_75312404;
      this.f_25427602 = ((TickTimerAdded)timer).f_25427602;
      this.f_18308006 = timer.f_18308006;
      this.f_09637459 = ((TickTimerAdded)timer).f_09637459;
   }

   public void augustus$patch$TickTimer$advance() {
      long systemTime = Minecraft.m_55160953();
      long l = systemTime - this.f_75312404;
      long l2 = System.nanoTime() / 1000000L;
      double d = l2 / 1000.0;
      if (l <= 1000L && l >= 0L) {
         this.f_25427602 += l;
         if (this.f_25427602 > 1000L) {
            long l3 = l2 - this.f_18784670;
            double d2 = (double)this.f_25427602 / l3;
            this.f_09637459 = this.f_09637459 + (d2 - this.f_09637459) * 0.2F;
            this.f_18784670 = l2;
            this.f_25427602 = 0L;
         }

         if (this.f_25427602 < 0L) {
            this.f_18784670 = l2;
         }
      } else {
         this.f_42660533 = d;
      }

      this.f_75312404 = systemTime;
      double d3 = (d - this.f_42660533) * this.f_09637459;
      this.f_42660533 = d;
      d3 = C_45510667.m_07556073(d3, 0.0, 1.0);
      this.f_15357361 = (float)(this.f_15357361 + d3 * this.f_18308006 * this.f_22484848);
      EventTimerUpdate event = TimerUpdateListener.onTimerUpdate(this.f_15357361, this.f_92994442);
      this.f_15357361 = event.getElapsedPartialTicks();
      this.f_92994442 = event.getElapsedTicks();
      this.f_92994442 = (int)this.f_15357361;
      this.f_15357361 = this.f_15357361 - this.f_92994442;
      if (this.f_92994442 > 10) {
         this.f_92994442 = 10;
      }

      this.f_09102819 = this.f_15357361;
   }

   @Inject(method = "m_32485346()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$advance$0(CallbackInfo ci) {
      this.augustus$patch$TickTimer$advance();
      ci.cancel();
   }
}
