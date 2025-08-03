package poo.criterion;

public enum CanBeCompared {
	AVG("Average"), ABS("Absences");

	private CanBeCompared(String label) {
		this.label = label;
	}

	private String label;

	@Override
	public String toString() {
		return label;
	}
}
