package poo.main;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;

// Classe abstraite Student pour avoir les notes et moyennes sans commencer directement avec les tuteurs / tutores
public abstract class Student extends Person implements Score<Student> {
	private static Set<Student> allStudent = new HashSet<>();
	private static int increment = 1;
	private final int ID;
	private int year; // Annee d'etude (Par defaut : 1, 2, ou 3)
	private int nbAbs; // Nombre d'absences pour voir s'il est motive
	private boolean isACopy = false;

	// Constructeur
	public Student(String name, String firstname, int year, int nbAbs) {
		super(name, firstname); // Faire appel au constructeur h�rit�
		this.year = year; // Mettre l'ann�e
		this.nbAbs = nbAbs; // Mettre le nombre d'absences
		this.ID = Student.increment++;
		Student.allStudent.add(this);
	}

	// Getters
	public int getSchoolYear() {
		return this.year;
	} // R�cup�rer l'ann�e

	public int getNbAbs() {
		return this.nbAbs;
	} // R�cup�rer le nombre d'absences

	public int getID() {
		return this.ID;
	}

	public static Set<Student> getAllStudent() {
		return allStudent;
	}
	
	public boolean isACopy() {
		return this.isACopy;
	}

	// Setters
	public void setYear(int year) {
		this.year = year;
	} // Modifier l'ann�e

	public void setNbAbs(int nbAbs) {
		this.nbAbs = nbAbs;
	} // Modifier le nombre d'absences

	public void quit() {
		allStudent.remove(this);
	}
	
	public void isACopy(boolean isACopy) {
		this.isACopy = isACopy;
	}

	// � impl�menter pour les enfants
	public abstract boolean isTutor();

	public String toString() {
		return super.toString() + " - " + this.getSchoolYear() + " annee - " + this.getNbAbs() + " absences";
	}

	@Override
	public String interfaceToString() {
		if (!this.isTutor())
			return super.interfaceToString();
		return super.interfaceToString() + ", " + getSchoolYear();
	}

	// CriteriaCompare
	public boolean validAllCriteria(Mat aMat) {
		List<Criterion> criteria = new ArrayList<>();
		if (this.isTutor()) {
			criteria.addAll(aMat.getTutorsCriteria());
		} else {
			criteria.addAll(aMat.getTutoredsCriteria());
		}

		int idx = 0;
		boolean result = true;
		while (result && idx < criteria.size()) {
			if (this.getToCompareValue(criteria.get(idx).getToCompare(), aMat) == null) {
				result = false;
			} else {
				switch (criteria.get(idx).getSign()) {
					case "<":
						// Signe : <
						if (this.getToCompareValue(criteria.get(idx).getToCompare(), aMat) >= criteria
								.get(idx).getTreshold()) {
							result = false;
						}
						break;
					case ">":
						// Signe : >
						if (this.getToCompareValue(criteria.get(idx).getToCompare(), aMat) <= criteria
								.get(idx).getTreshold()) {
							result = false;
						}
						break;
					case "<=":
						// Signe : <=
						if (this.getToCompareValue(criteria.get(idx).getToCompare(), aMat) > criteria
								.get(idx).getTreshold()) {
							result = false;
						}
						break;
					case ">=":
						// Signe : >=
						if (this.getToCompareValue(criteria.get(idx).getToCompare(), aMat) < criteria
								.get(idx).getTreshold()) {
							result = false;
						}
						break;
				}
			}
			idx++;
		}
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Student other = (Student) obj;
		return ID == other.ID && nbAbs == other.nbAbs && year == other.year;
	}

	public abstract Double getToCompareValue(CanBeCompared toCompare, Mat aMat);

	public abstract Student copyOf();
}
