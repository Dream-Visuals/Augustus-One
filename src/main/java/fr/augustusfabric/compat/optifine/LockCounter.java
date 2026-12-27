package fr.augustusfabric.compat.optifine;

/** Compteur de verrou d'OptiFine : jamais verrouillé sans OptiFine. */
public class LockCounter {
	private int count;
	public LockCounter() {}
	public boolean lock() { return ++count == 1; }
	public boolean unlock() { if (count > 0) count--; return count == 0; }
	public boolean isLocked() { return count > 0; }
}
