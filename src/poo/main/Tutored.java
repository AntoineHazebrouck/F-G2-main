package poo.main;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import poo.criterion.CanBeCompared;

public class Tutored extends Student {
	private Map<Mat, Tutor> tutors; // Tous les tutores qu'a le tuteur
	private Map<Mat, Double> averages; // Notes par matiere

	// Constructeurs
	public Tutored(String name, String firstname, int year, int nbAbs, Map<Mat, Double> averages,
			Map<Mat, Tutor> tutors) {
		super(name, firstname, year, nbAbs);
		this.tutors = tutors;
		this.averages = averages;
	}

	// Surcharge
	public Tutored(String name, String firstname, int year, int nbAbs, Map<Mat, Double> averages) {
		this(name, firstname, year, nbAbs, averages, new HashMap<Mat, Tutor>());
	}

	// Surcharge
	public Tutored(String name, String firstname, int year, int nbAbs) {
		this(name, firstname, year, nbAbs, new HashMap<Mat, Double>());
	}

	// Getter
	public Map<Mat, Tutor> getTutors() {
		return this.tutors;
	}

	public Map<Mat, Double> getAverages() {
		return this.averages;
	}

	public Double getAverage(Mat aMat) {
		return this.averages.get(aMat);
	}
	
	// Desistement
	public void withdraw(Mat aMat) {
		this.averages.remove(aMat);
		this.removeTutor(aMat);
	}
	
	public void withdrawAll() {
		List<Mat> toRemove = new ArrayList<Mat>();
		for (Mat aMat : this.averages.keySet()) {
			toRemove.add(aMat);
		}
		for (int idx = 0; idx<toRemove.size(); idx++) {
			this.withdraw(toRemove.get(idx));
		}
	}

	// retourne (normalement) les matieres ou le tutore demande (celles ou il a une note)
	public Set<Mat> getTutorMat() {
		Set<Mat> tutorMats = new HashSet<>();
		for (Mat mat : averages.keySet()) {
			if (averages.get(mat) != null)
				tutorMats.add(mat);
		}
		return tutorMats;
	}

	public static Set<Tutored> getAllTutoreds() {
		Set<Tutored> tutoreds = new HashSet<>();
		for (Student student : getAllStudent()) {
			if (!student.isTutor())
				tutoreds.add((Tutored) student);
		}
		return tutoreds;
	}


	// Setter
	public void setAverages(Map<Mat, Double> averages) { this.averages = averages; }				// Modifier les moyennes
	public void addAverages(Map<Mat, Double> averages) {
		for (Entry<Mat, Double> avg: averages.entrySet()) {
			this.addAverage(avg.getKey(), avg.getValue());
		}
	}
	public void addAverage(Mat aMat, double average) {
		if (this.averages.containsKey(aMat)) {
			this.averages.replace(aMat, average);
		} else {
			this.averages.put(aMat, average);
		}
	}

	// Savoir si une mati�re est d�j� attribu�e
	public boolean isAffected(Mat ressource) {
		return this.tutors.get(ressource) != null;
	}

	public void addTutor(Tutor tutor) {
		tutor.addTutored(this);
	}

	public void removeTutor(Mat ressource) {
		if (this.tutors.get(ressource) != null) {
			this.tutors.get(ressource).getTutoreds().remove(this);
			this.tutors.remove(ressource);
		}
	}

	// Miscelaneous
	public boolean isTutor() {
		return false;
	}

	@Override
	public String toString() {
		return super.toString()+" - Moyennes : "+this.getAverages().toString();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Tutored other = (Tutored) obj;
		return averages.equals(other.averages) && tutors.equals(other.tutors);
	}

	public Double getToCompareValue(CanBeCompared toCompare, Mat aMat) {
		Double result;
		if (toCompare == CanBeCompared.AVG) {
			// AVG -> Moyenne
			result = this.getAverage(aMat);
		} else {
			// C'est donc ABS -> Nombre d'absences
			result = Double.valueOf(this.getNbAbs());
		}
		return result;
	}

	public Tutored copyOf() {
		Tutored result = new Tutored(String.valueOf(this.getID()), this.getName()+" "+this.getFirstname(), this.getSchoolYear(), this.getNbAbs(), this.getAverages(), this.getTutors());
		result.isACopy(true);
		return result;
	}
}
