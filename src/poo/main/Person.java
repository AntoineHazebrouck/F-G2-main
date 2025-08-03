package poo.main;

// Classe abstraite de person pour avoir tous les attributs basiques
public abstract class Person {
	private String name; 															// Nom de la personne
	private String firstname; 														// Pr�nom de la personne

	// Constructeur pleinement sp�cifi�
	public Person(String name, String firstname) {
		this.name = name;															// Affecter le nom
		this.firstname = firstname;													// Affecter le pr�nom
	}
	
	public String getName() { return this.name; }									// R�cup�rer le nom
	public String getFirstname() { return this.firstname; }							// R�cup�rer le pr�nom
	
	// public void setName(String name) { this.name = name; }							// Modifier le nom
	// public void setFirstname(String firstname) { this.firstname = firstname; }		// Modifier le pr�nom

	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Person other = (Person) obj;
		return firstname.equals(other.firstname) && name.equals(other.name);
	}

	public String toString() {
		return this.getName()+" "+this.getFirstname();	// M�thode pour afficher une personne
	}

	public String interfaceToString() {
		return getName() + " " + getFirstname();
	}
}
