package poo.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.ulille.but.sae2_02.graphes.Arete;
import fr.ulille.but.sae2_02.graphes.CalculAffectation;
import fr.ulille.but.sae2_02.graphes.GrapheNonOrienteValue;
import poo.main.Mat;
import poo.main.Student;
import poo.main.StudentSorter;
import poo.main.Tutor;
import poo.main.Tutored;

public abstract class Graph {
	private final static int MULTIPLE_TUTOR_YEAR = 3;
	
    public static List<List<Student>> fitsize(List<Student> tutors, List<Student> tutoreds, Mat aMat) {    	
    	/*
    	 Cas o� il faut modifier les tableaux et leur r�solution :
    	 - Moins de tuteurs que de tutor�s
    	 	- Si il y a des tuteurs de 3e ann�e, ajouter autant de troisi�me ann�e que de tuteurs manquants
    	 	- Si il n'y a pas de tuteur de 3e ann�e, couper la liste des tutor�s et garder seulement les plus 'faibles'
    	 - Autant
    	 	- On ne fait rien
    	 - Plus de tuteurs que de tutor�s
    	  	- On coupe la liste en ne gardant que les troisi�mes ann�e en priorit� et par ordre de score
    	 */
    	
    	List<Student> modifiedTutors = new ArrayList<Student>(tutors);
    	List<Student> modifiedTutoreds = new ArrayList<Student>(tutoreds);

    	List<Student> tutorsToRemove = new ArrayList<Student>();
    	for (Student tutor: modifiedTutors) {
    		Tutor toTryTutor = (Tutor) tutor;
			if (toTryTutor.getScore(aMat) == -1 || (toTryTutor.getSchoolYear() == 2 && toTryTutor.getTutoreds().size() != 0) || toTryTutor.getTutorMat() != aMat) {
				// On le supprime si : score n�gatif (ne valide pas les crit�res) ou bien si c'est un �tudiant de deuxi�me ann�e qui a d�j� un tutor� en charge
				// Ou bien si il ne s'est pas inscrit dans la mati�re
				tutorsToRemove.add(toTryTutor);
			}
		}
    	modifiedTutors.removeAll(tutorsToRemove);
    	
    	List<Student> tutoredsToRemove = new ArrayList<Student>();
    	for (Student tutored: modifiedTutoreds) {
    		Tutored toTryTutored = (Tutored) tutored;
			if (toTryTutored.getScore(aMat) == -1 || ((Tutored) toTryTutored).getTutors().get(aMat) != null || !toTryTutored.getAverages().containsKey(aMat)) {
				// Score invalide ou d�j� un tuteur dans la mati�re ou si il n'est pas inscrit dans la mati�re
				tutoredsToRemove.add(toTryTutored);
			}
		}
    	modifiedTutoreds.removeAll(tutoredsToRemove);
    	
    	Collections.sort(modifiedTutors, new StudentSorter(aMat));
    	Collections.sort(modifiedTutoreds, new StudentSorter(aMat));
    	if (modifiedTutors.size() > modifiedTutoreds.size()) {
    		// Plus de tuteurs que de tutor�s
    		modifiedTutors = modifiedTutors.subList(0, modifiedTutoreds.size());
    	} else if (modifiedTutors.size() < modifiedTutoreds.size()) {
    		// Moins de tuteurs que de tutor�s
    		List<Student> thirdYearTutors = new ArrayList<Student>();
    		for (Student stu : modifiedTutors) {
    			if (stu.getSchoolYear() == Graph.MULTIPLE_TUTOR_YEAR) {
    				thirdYearTutors.add(stu.copyOf());
    			}
    		}
    		if (thirdYearTutors.isEmpty()) {
    			modifiedTutoreds = modifiedTutoreds.subList(0, modifiedTutors.size());
    		} else {
	    		int totalAdd = 0;
	    		while (modifiedTutors.size() < modifiedTutoreds.size()) {
	    			modifiedTutors.add(thirdYearTutors.get(totalAdd%thirdYearTutors.size()));
	    			totalAdd++;
	    		}
    		}
    		Collections.sort(modifiedTutors, new StudentSorter(aMat));
    	}
    	List<List<Student>> result = new ArrayList<List<Student>>();
    	result.add(modifiedTutors);
    	result.add(modifiedTutoreds);
    	return result;
    }
    
    public static CalculAffectation<Student> getAffectation(List<Student> tutors, List<Student> tutoreds, Mat aMat) {
    	GrapheNonOrienteValue<Student> association = new GrapheNonOrienteValue<Student>();
    	for (Student tutor: tutors) {
    		for (Student tutored: tutoreds) {
    			association.ajouterSommet(tutor);
    			association.ajouterSommet(tutored);
    			association.ajouterArete(tutor, tutored, tutor.getScore(aMat)+tutored.getScore(aMat));
    		}
    	}
    	
    	CalculAffectation<Student> calcul = new CalculAffectation<Student>(association, tutors, tutoreds);
    	return calcul;
    }
    
    public static Student getStudent(int ID) {
    	Student result = null;
    	for (Student stu : Student.getAllStudent()) {
    		if (stu.getID() == ID) {
    			result = stu;
    		}
    	}
    	return result;
    }
    
    public static void addAllCouples(CalculAffectation<Student> calcul) {
    	for (Arete<Student> arete : calcul.getAffectation()) {
    		Tutor tutor = null;
    		Tutored tutored = null;
    		if (arete.getExtremite1().isTutor()) {
    			tutor = (Tutor) arete.getExtremite1();
    		} else {
    			tutored = (Tutored) arete.getExtremite1();
    		}
    		if (arete.getExtremite2().isTutor()) {
    			tutor = (Tutor) arete.getExtremite2();
    		} else {
    			tutored = (Tutored) arete.getExtremite2();
    		}
    		if (tutor.isACopy()) {
    			tutor = (Tutor) Graph.getStudent(Integer.valueOf(tutor.getName()));
    		}
			tutor.addTutored(tutored);
    	}
    }
}
