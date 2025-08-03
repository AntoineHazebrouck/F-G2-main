package poo.criterion;

public class Criterion {
	private String sign; // Signe (<, >, <= ou >=) pour la comparaison
	private double treshold; // Limite pour filtrer
	private CanBeCompared toCompare; // Chose a comparer (Moyenne ou nombre d'absences)
	private boolean forTutors;

	// Constructeur completement specifie
	public Criterion(String sign, double treshold, CanBeCompared toCompare, boolean forTutors) {
		this.sign = sign;
		this.treshold = treshold;
		this.toCompare = toCompare;
		this.forTutors = forTutors;
	}

	// Getter
	public String getSign() { return this.sign; }
	public double getTreshold() { return this.treshold; }
	public boolean isForTutors() { return this.forTutors; }
	public CanBeCompared getToCompare() { return this.toCompare; }

	// Setter
	public void setSign(String sign) { this.sign = sign; }
	public void setTreshold(double treshold) { this.treshold = treshold; }
	public void setToCompare(CanBeCompared aComp) { this.toCompare = aComp; }
	public void setForTutors(boolean forTutors) { this.forTutors = forTutors; }


	@Override
	public String toString() {
		return toCompare.toString() + " " + sign + " " + treshold;
	}
}
