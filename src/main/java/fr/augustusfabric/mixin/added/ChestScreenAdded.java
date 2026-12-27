package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.Ctors;
import java.io.IOException;
import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85125467;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_80147496.class)
public abstract class ChestScreenAdded extends C_80147496 {
   protected ChestScreenAdded() {
      super((net.minecraft.unmapped.C_43616774)null, (net.minecraft.unmapped.C_43616774)null);
   }

   @Shadow private net.minecraft.unmapped.C_43616774 f_33189109;

   public void init() {
      this.m_41805697();
      if (ClientManagers.moduleManager.chestStealer.whereToSteal.getSelectedValue().equals("CustomChest")
         || ClientManagers.moduleManager.stealer.whereToSteal.getSelectedValue().equals("CustomChest")) {
         super.f_78519977.add(Ctors.new_ButtonWidget(187, super.f_86721753 + super.f_99871233, super.f_86953664, 40, 20, "Add", true));
         super.f_78519977.add(Ctors.new_ButtonWidget(188, super.f_86721753 + super.f_99871233, super.f_86953664 + 25, 40, 20, "Remove", true));
         super.f_78519977.add(Ctors.new_ButtonWidget(189, super.f_86721753 + super.f_99871233, super.f_86953664 + 50, 40, 20, "Clear", true));
      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      if ((
            !ClientManagers.moduleManager.chestStealer.isToggled()
               || !ClientManagers.moduleManager.chestStealer.silent.getValue()
               || !ClientManagers.moduleManager.chestStealer.shouldStealFromChest(this)
         )
         && (
            !ClientManagers.moduleManager.stealer.isToggled()
               || !ClientManagers.moduleManager.stealer.silent.getValue()
               || !ClientManagers.moduleManager.stealer.shouldStealFromChest(this)
         )) {
         this.m_93956703(mouseX, mouseY, partialTicks);
      }
   }

   public void buttonClicked(C_85125467 button) {
      this.m_30778170(button);
      if (button.f_92999450 == 187) {
         String name = this.f_31745499.m_98997855();
         if (!ClientManagers.moduleManager.chestStealer.chestStorage.contains(name)) {
            ClientManagers.moduleManager.chestStealer.chestStorage.add(name);
         }

         if (!ClientManagers.moduleManager.stealer.chestStorage.contains(name)) {
            ClientManagers.moduleManager.stealer.chestStorage.add(name);
         }
      } else if (button.f_92999450 == 188) {
         String name2 = this.f_31745499.m_98997855();
         ClientManagers.moduleManager.chestStealer.chestStorage.remove(name2);
         ClientManagers.moduleManager.stealer.chestStorage.remove(name2);
      } else if (button.f_92999450 == 189) {
         ClientManagers.moduleManager.chestStealer.chestStorage.clear();
         ClientManagers.moduleManager.stealer.chestStorage.clear();
      }
   }

   public void augustus$patch$ChestScreen$renderLabels(int n, int n2) {
      if (!ClientManagers.moduleManager.antiStrike.shouldHideChestNames()) {
         super.f_11884601.m_72964882(this.f_31745499.m_33641726().m_30058393(), 8, 6, 4210752);
         super.f_11884601.m_72964882(this.f_33189109.m_33641726().m_30058393(), 8, super.f_73003637 - 96 + 2, 4210752);
      }
   }

   @Inject(method = "m_22745008(II)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderLabels$0(int n, int n2, CallbackInfo ci) {
      this.augustus$patch$ChestScreen$renderLabels(n, n2);
      ci.cancel();
   }
}
