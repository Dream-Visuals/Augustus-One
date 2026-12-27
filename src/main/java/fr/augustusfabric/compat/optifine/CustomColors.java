package fr.augustusfabric.compat.optifine;

/** Sans OptiFine : pas de couleurs personnalisées, on garde la couleur demandée. */
public final class CustomColors {
	private CustomColors() {}
	public static int getTextColor(int index, int color) { return color; }
}
