package poo.main;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;

// enumeration de toutes les matieres
public enum Mat {
	POO("Programmation Orient�e Objets"),
	ALGO("Algorithmique"),
	BDD("Base de donnees"),
	NUM("Numerique"),
	GRAPH("Graphes"),
	GPO("Gestion de projets et des organisations");

	private String label; // Descriptif de la matiere

	private Teacher teacher;

	private Set<Criterion> criteria; // Liste des criteres associes (destines aux Tutor/Tutored), fixes par le
										// professeur
	private Map<CanBeCompared, Double> weights;

	// Constructeur
	private Mat(String label) {
		this.label = label;
		this.criteria = new HashSet<Criterion>();
		this.weights = new HashMap<CanBeCompared, Double>();

		// Tous les coefficients au m�me niveau
		for (CanBeCompared cbc : CanBeCompared.values()) {
			this.weights.put(cbc, 1.0);
		}
	}

	// Setter
	public void addCriterion(Criterion aCriterion) {
		this.criteria.add(aCriterion);
	}

	public void addCriteria(Set<Criterion> criteria) {
		for (Criterion aCriterion : criteria) {
			this.addCriterion(aCriterion);
		}
	}

	public void setTeacher(Teacher teacher) {
		teacher.setInCharge(this);
		this.teacher = teacher;
	}

	public void updateWeight(CanBeCompared cbc, Double newCoeff) {
		this.weights.put(cbc, newCoeff);
	}

	// Getter
	public String getLabel() {
		return this.label;
	}

	public int getCriteriaSize() {
		return this.criteria.size();
	}

	public Double getWeight(CanBeCompared cbc) {
		return this.weights.get(cbc);
	}

	public Map<CanBeCompared, Double> getWeights() {
		return this.weights;
	}

	public void clearCriteria() {
		this.criteria.clear();
	}

	public Teacher getTeacher() {
		return teacher;
	}

	// public void clearTutorsCriteria() {
	// 	for (Criterion criterion : criteria) {
	// 		if (criterion.isForTutors())
	// 		{
	// 			criteria.remove(criterion);
	// 		}
	// 	}
	// }
	public Set<Criterion> getTutorsCriteria() {
		Set<Criterion> criteria = new HashSet<>();
		for (Criterion criterion : this.criteria) {
			if (criterion.isForTutors()) {
				criteria.add(criterion);
			}
		}
		return criteria;
	}

	public Set<Criterion> getTutoredsCriteria() {
		Set<Criterion> criteria = new HashSet<>();
		for (Criterion criterion : this.criteria) {
			if (!criterion.isForTutors()) {
				criteria.add(criterion);
			}
		}
		return criteria;
	}

	// recup tout les tutoreds acceptes dans la ressource
	public Set<Student> getTutoreds() {
		Set<Student> tutoreds = new HashSet<>();
		for (Student student : Tutored.getAllTutoreds()) {
			// valide les criteres de matiere + demande tutorat dans X mat (possede une
			// entry mat/note pour X mat)
			if (student.validAllCriteria(this) && ((Tutored) student).getTutorMat().contains(this)) {
				tutoreds.add(student);
			}
		}
		return tutoreds;
	}

	public Set<Student> getTutors() {
		Set<Student> tutors = new HashSet<>();
		for (Student student : Tutor.getAllTutors()) {
			// valide les criteres de matiere + demande tutorat dans X mat
			if (student.validAllCriteria(this) && ((Tutor) student).getTutorMat() == this) {
				tutors.add(student);
			}
		}
		return tutors;
	}

	@Override
	public String toString() {
		return this.name();
	}

	public String interfaceToString() {
		String teacher = "unknown";
		if (this.teacher != null)
			teacher = this.teacher.interfaceToString();
		return label + ": " + teacher;
	}
}
