package poo.main;

import java.util.Comparator;

public class StudentSorter implements Comparator<Student> {
	private Mat aMat; 														// Matiere qu'on doit utiliser pour comparer
	
	// Constructeur
	public StudentSorter(Mat aMat) {
		this.aMat = aMat;													// Affecter la matiere
	}
	
	// M�thode de comparator pour comparer deux �tudiants
	public int compare(Student stu1, Student stu2) {
		int result = 0;														// Par defaut, le score est a 0.
		if (stu1.getSchoolYear() != stu2.getSchoolYear()) {								// Si ils ne sont pas de la meme annee, alors on mets d'abord les plus anciens
			result = stu2.getSchoolYear() - stu1.getSchoolYear();						// Affectation du resultat a result
		} else {															// Sinon, ils sont de la meme annee donc on compare leurs scores
			result = (int) (stu1.getScore(aMat) - stu2.getScore(aMat));		// Affectation du resultat a result
		}
		return result;														// Retour du r�sultat
	}
}