package net.augustus.utils.target;

import java.util.function.ToDoubleFunction;
import net.augustus.utils.rotation.Rotation;
import net.minecraft.unmapped.C_42232651;

public interface TargetSortEvaluator {
   ToDoubleFunction createKeyExtractor(Rotation rotation, C_42232651 value, double d, boolean flag);
}
