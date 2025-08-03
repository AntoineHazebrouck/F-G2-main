package poo.main;

// Classe pour les professeurs, il g�rent une mati�re et sont des personnes
public class Teacher extends Person {
	private Mat inCharge; 												// Matiere que le professeur gere

	// Constructeur
	public Teacher(String name, String firstname, Mat inCharge) {
		super(name, firstname);											// On appelle le contructeur herite
		this.inCharge = inCharge;										// On affecte la variable ajoutee
		inCharge.setTeacher(this);
	}

	// Getters
	public Mat getInCharge() { return this.inCharge; }					// Recuperer la matiere en charge

	// Setters
	public void setInCharge(Mat aMat) { this.inCharge = aMat; }			// Changer la matiere en charge
	
	@Override
	public String toString() {
		return super.toString()+" - En charge : "+this.inCharge.getLabel();
	}
}
