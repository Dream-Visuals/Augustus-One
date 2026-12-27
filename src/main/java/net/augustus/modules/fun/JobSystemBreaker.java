package net.augustus.modules.fun;

import com.google.common.collect.Sets;
import fr.augustusfabric.added.DirectionStatics;
import java.awt.Color;
import java.util.Set;
import net.augustus.events.EventRenderBlock;
import net.augustus.events.listeners.RenderBlockListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class JobSystemBreaker extends Module implements RenderBlockListener, TickListener {
   private static final Set GOLD_ORE_POSITIONS = Sets.newConcurrentHashSet();
   private final DoubleValue range = new DoubleValue(this, "Range", 6.0, 4.5, 6.0, 2);

   public JobSystemBreaker() {
      super("JobSystemBreaker", "JobTerminierere", new Color(66, 135, 245), Categorys.FUN);
   }

   @Override
   public void onEnable() {
      GOLD_ORE_POSITIONS.clear();
      mc.f_48619021.m_12518137();
   }

   @Override
   public void onDisable() {
      GOLD_ORE_POSITIONS.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(30);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onRenderBlock(EventRenderBlock event) {
      if (event.getBlockState() != null && event.getBlockState().m_41958956().equals(C_53524147.f_72600496)) {
         C_32594356 immutableBlockPos = event.getImmutableBlockPos();
         if (immutableBlockPos == null) {
            return;
         }

         GOLD_ORE_POSITIONS.add(immutableBlockPos);
      }
   }

   @Override
   public void onTick() {
      C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
      GOLD_ORE_POSITIONS.removeIf(
         obj -> {
            if (Math.sqrt(((C_32594356)obj).m_23389521(positionEyes.f_96140729, positionEyes.f_95060918, positionEyes.f_88390642))
               < Math.max(1.0, this.range.getValue())) {
               C_88014908 netHandler = mc.m_55181026();
               C_61305662 startdestroyblock = C_61305662.f_00180718;
               C_28786548[] values = DirectionStatics.getValues();
               RandomNumberGenerator instance = DefaultRandomGenerator.instance;
               int n = DirectionStatics.getValues().length - 1;
               netHandler.m_43500316(new C_98608386(startdestroyblock, (C_32594356)obj, values[instance.nextInt(0, n)]));
               netHandler = mc.m_55181026();
               startdestroyblock = C_61305662.f_86491769;
               values = DirectionStatics.getValues();
               instance = DefaultRandomGenerator.instance;
               int n2 = DirectionStatics.getValues().length - 1;
               netHandler.m_43500316(new C_98608386(startdestroyblock, (C_32594356)obj, values[instance.nextInt(0, n2)]));
               return true;
            } else {
               return false;
            }
         }
      );
   }
}
