package poo.main;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import poo.criterion.CanBeCompared;

public class Tutor extends Student {
	private Set<Tutored> tutoreds; // Un tuteur peut avoir plusieurs tutores (3e annee)
	private Set<Tutored> avoidTutoreds; // tutorés a eviter
	
	private Mat tutorMat; // Mati�re o� le tuteur propose son aide
	private Double average;
	
	// Constructeur compl�tement sp�cifi�
	public Tutor(String name, String firstname, int year, int nbAbs, Mat tutorMat, Double average,
	Set<Tutored> tutoreds, Set<Tutored> avoidTutoreds) {
		super(name, firstname, year, nbAbs); // Appel au constructeur herite
		this.tutoreds = tutoreds; // Affecter la variable ajoutee
		this.tutorMat = tutorMat; // Affecter la variable ajoutee
		this.average = average; // Affecter la variable ajoutee
		this.avoidTutoreds = avoidTutoreds;
	}
	
	// Surcharge
	public Tutor(String name, String firstname, int year, int nbAbs, Mat tutorMat, Double average) {
		this(name, firstname, year, nbAbs, tutorMat, average, new HashSet<Tutored>(), new HashSet<>()); // Utilisation de la surcharge
	}
	
	// Getters
	public Set<Tutored> getTutoreds() {
		return this.tutoreds;
	} // Liste des tutor�s
	
	public Set<Tutored> getAvoidTutoreds() {
		return avoidTutoreds;
	}

	public Mat getTutorMat() {
		return this.tutorMat;
	}
	
	public Double getAverage() {
		return this.average;
	}
	
	public static Set<Tutor> getAllTutors() {
		Set<Tutor> tutors = new HashSet<>();
		for (Student student : getAllStudent()) {
			if (student.isTutor())
			tutors.add((Tutor) student);
		}
		return tutors;
	}
	
	// Setters
	public void setTutoreds(Set<Tutored> tutoreds) {
		this.tutoreds = tutoreds;
	} // Modifier les tutor�s

	public void setTutorMat(Mat aMat) {
		this.tutorMat = aMat;
	}

	public void setAverage(Double average) {
		this.average = average;
	}

	public boolean addTutored(Tutored tutored) {
		boolean result = false;
		if (!tutored.validAllCriteria(tutorMat)) {
			System.out.println("Le tutor� ne valide pas les crit�res.");
		} else {
			if (canBeAdded(tutored)) {
				// Soit deuxi�me ann�e avec aucun tutor�, soit troisi�me ann�e qui n'a pas d�j�
				// un tuteur dans la mati�re
				result = this.tutoreds.add(tutored);
				tutored.getTutors().put(this.tutorMat, this);
			} else {
				System.out.println("Le tuteur ne peut pas accueillir plus de tutor�s.");
			}
		}
		return result;
	}
	
	// Desistement
	public void withdraw() {
		for (Tutored tutored : this.tutoreds) {
			tutored.removeTutor(this.tutorMat);
		}
		this.tutorMat = null;
	}

	// pour savoir en dragOver si le couple Tutored/Tutor est ok
	public boolean canBeAdded(Tutored aTutored) {
		if (!aTutored.validAllCriteria(tutorMat) || avoidTutoreds.contains(aTutored))
			return false;
		return (getSchoolYear() == 2 && getTutoreds().isEmpty()) ||
				(getSchoolYear() == 3 && !aTutored.isAffected(tutorMat));
	}

	public void removeAllTutoreds() {
		List<Tutored> toRemove = new ArrayList<Tutored>();
		for (Tutored tutored : this.tutoreds) {
			toRemove.add(tutored);
		}
		removeTutoreds(toRemove);
	}

	public void removeTutoreds(List<Tutored> tutoreds) {
		for (int idx = 0; idx < tutoreds.size(); idx++) {
			removeTutored(tutoreds.get(idx));
		}
	}

	public void removeTutored(Tutored toRemove) {
		this.tutoreds.remove(toRemove);
		toRemove.getTutors().remove(this.getTutorMat(), this);
	}

	public Tutor copyOf() {
		Tutor result = new Tutor(String.valueOf(this.getID()), this.getName()+" "+this.getFirstname(), this.getSchoolYear(), this.getNbAbs(), this.getTutorMat(), this.getAverage());
		result.isACopy(true);
		return result;
	}

	public boolean isTutor() {
		return true;
	}

	public String toString() {
		return super.toString() + " - Matiere : " + this.tutorMat + " - Moyenne : " + this.getAverage();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Tutor other = (Tutor) obj;
		return average.equals(other.average) && tutorMat == other.tutorMat
				&& tutoreds.equals(other.tutoreds);
	}

	public Double getToCompareValue(CanBeCompared toCompare, Mat aMat) {
		Double result = null;
		if (toCompare == CanBeCompared.AVG) {
			// AVG -> Moyenne
			result = this.average;
		} else {
			// C'est donc ABS -> Nombre d'absences
			result = Double.valueOf(this.getNbAbs());
		}
		return result;
	}
}
