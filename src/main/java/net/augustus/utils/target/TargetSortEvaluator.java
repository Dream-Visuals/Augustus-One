package net.augustus.utils.target;

import java.util.function.ToDoubleFunction;
import net.augustus.utils.rotation.Rotation;
import net.minecraft.entity.Entity;

public interface TargetSortEvaluator {
   ToDoubleFunction createKeyExtractor(Rotation var1, Entity var2, double var3, boolean var5);
}
