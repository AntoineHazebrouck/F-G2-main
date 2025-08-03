package poo.main;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import json.jsonTools;
import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;
import poo.graph.Graph;

public class Scenario {
	public static void main(String[] args) {
		
		List<Student> tutors = new ArrayList<Student>();
		List<Student> tutoreds = new ArrayList<Student>();
		
		// Initialisons plusieurs tutor�s
		Tutored gurvannTutored = new Tutored("BRENNE", "Gurvann", 1, 2); // Demande un tutorat en POO et BDD
		Tutored alexandreTutored = new Tutored("DEUDON", "Alexandre", 1, 0); // Demande un tutorat en BDD
		Tutored antoineTutored = new Tutored("HAZEBROUCK", "Antoine", 1, 0); // Demande un tutorat en POO et BDD
		Tutored otherTutored = new Tutored("O", "Ther", 1, 8); // Demande un tutorat en POO
		
		tutoreds.add(gurvannTutored);
		tutoreds.add(alexandreTutored);
		tutoreds.add(antoineTutored);
		tutoreds.add(otherTutored);
		
		// On ajoute les notes uniquement dans les mati�res auxquelles il veut �tre tutor�
		gurvannTutored.addAverage(Mat.POO, 2.0);
		gurvannTutored.addAverage(Mat.BDD, 8.0);
		alexandreTutored.addAverage(Mat.BDD, 11.0);
		antoineTutored.addAverage(Mat.POO, 8.0);
		antoineTutored.addAverage(Mat.BDD, 5.0);
		otherTutored.addAverage(Mat.POO, 6.5);
		
		// Quelques tuteur de 2e ann�e
		Tutor gurvannTutor = new Tutor("BRENNE", "Gurvann", 2, 0, Mat.POO, 15.0);
		Tutor alexandreTutor = new Tutor("DEUDON", "Alexandre", 2, 2, Mat.BDD, 12.0);
		Tutor antoineTutor = new Tutor("HAZEBROUCK", "Antoine", 2, 0, Mat.BDD, 18.0);
		
		// Et quelques tuteurs de 3e ann�e
		Tutor otherTutor = new Tutor("O", "Ther", 2, 3, Mat.POO, 7.0);
		
		tutors.add(gurvannTutor);
		tutors.add(alexandreTutor);
		tutors.add(antoineTutor);
		tutors.add(otherTutor);
		
		// Et on mets des crit�res pour les mati�res
		Mat.POO.addCriterion(new Criterion("<", 12.0, CanBeCompared.AVG, false));
		Mat.POO.addCriterion(new Criterion("<=", 5, CanBeCompared.ABS, false));	 // otherTutored ne passe pas ce crit�re	
		Mat.BDD.addCriterion(new Criterion("<", 10.0, CanBeCompared.AVG, false)); // alexandreTutored ne passe pas ce crit�re
		Mat.BDD.addCriterion(new Criterion("<", 7, CanBeCompared.ABS, false)); // otherTutored ne passe pas ce crit�re
		
		Mat.POO.addCriterion(new Criterion(">", 10.0, CanBeCompared.AVG, true)); // otherTutor ne passe pas ce crit�re
		Mat.POO.addCriterion(new Criterion("<=", 5, CanBeCompared.ABS, true));
		Mat.BDD.addCriterion(new Criterion(">", 8.0, CanBeCompared.AVG, true)); // alexandreTutor ne passe pas ce crit�re
		Mat.BDD.addCriterion(new Criterion("<", 7, CanBeCompared.ABS, true));
		
		// Faisons une affectation automatique pour la POO :
		/* R�sultat attendu : 
		 * En tuteurs : gurvannTutor passe les crit�res
		 * En demandeur de tutorat : gurvannTutored et antoineTutored passent les crit�res (et demandent un tutorat en POO)
		 * Donc il faudrait un total de 1 arr�te entre gurvannTutor et le plus faible des �l�ves en POO : gurvannTutored.
		 */
		
		List<List<Student>> fitsizeResult = Graph.fitsize(tutors, tutoreds, Mat.POO);
		System.out.println(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO).getAffectation());
		
		// Changeons un peu les donn�es en mettant gurvannTutor en 3e ann�e :
		gurvannTutor.setYear(3);
		// Avec �a normalement, il ya aurait deux arr�tes : 1 entre gurvannTutor et gurvannTutored, et 1 entre une copie de gurvannTutor et antoineTutored (ou inversement biens�r)
		fitsizeResult = Graph.fitsize(tutors, tutoreds, Mat.POO);
		System.out.println(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO).getAffectation());
		
		
		// Le calcul d'affectation ne prend en compte que les tuteurs / tutor�s qui sont "libres", donc un �l�ve retardataire pourra avoir un tuteur sans modifier ceux d�j� faits.
		// Essayons :		
		
		// Affectation normale : 2 tuteurs pour 2 tutor�s -> 2 aretes
		fitsizeResult = Graph.fitsize(tutors, tutoreds, Mat.POO);
		System.out.println(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO).getAffectation());
		Graph.addAllCouples(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO));
		
		// On peut biensur enlever un couple tuteur / tutor� ici masi il sera reg�n�r� par la suite
		
		Tutored retardataire = new Tutored("RETARDA", "Clotaire", 1, 0);
		retardataire.addAverage(Mat.POO, 0.0);
		tutoreds.add(retardataire);
		
		// 2 tuteurs + 3 tutor�s mais uniquement 1 tutor� de libre et 1 tuteur de 3e ann�e -> 1 arete
		fitsizeResult = Graph.fitsize(tutors, tutoreds, Mat.POO);
		System.out.println(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO).getAffectation());
		// On a bel et bien uniquement le retardataire qui entre en compte dans l'affectation
		
		// R�initialisation des modifications
		for (Student stu : tutors) {
			Tutor toRemove = (Tutor) stu;
			toRemove.removeAllTutoreds();
		}
		tutoreds.remove(retardataire);
		gurvannTutor.setYear(2);
		
		// Pour la BDD :
		/*
		 * Tuteurs valides : alexandreTutor et antoineTutor
		 * Tutor�s valides : gurvannTutored et antoineTutored
		 * Il devrait y avoir deux aretes
		 */
		
		fitsizeResult = Graph.fitsize(tutors, tutoreds, Mat.BDD);
		System.out.println(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO).getAffectation());
		// Il y a bien uniquement 2 ar�tes
		
		// Maintenant, gurvannTutored se d�siste en ne veut plus de tutorat :
		gurvannTutored.withdrawAll();
		
		// Il ne devrait donc n'y avoir plus qu'une arete
		fitsizeResult = Graph.fitsize(tutors, tutoreds, Mat.BDD);
		System.out.println(Graph.getAffectation(fitsizeResult.get(0), fitsizeResult.get(1), Mat.POO).getAffectation());
		// Il y a bien uniquement 1 ar�te, gurvannTutored a donc bien quitt� le tutorat.
		
		// Fixons un tutorat par la force :
		
		// On remet gurvannTutored en tant que tutorable (qui recherche un tuteur)
		gurvannTutored.addAverage(Mat.POO, 2.0);
		gurvannTutored.addAverage(Mat.BDD, 8.0);
		
		// On l'affecte de force � gurvannTutor
		System.out.println(gurvannTutor.addTutored(gurvannTutored));
		
		// Voyons les scores
		gurvannTutored.addAverage(Mat.POO, 6.0);
		gurvannTutored.setNbAbs(2);
		// Son score doit donc normalement �tre de 8.
		System.out.println(gurvannTutored.getScore(Mat.POO));
		// C'est bien le cas. Maintenant, modifions les proportions
		
		// Passons � la modification des proportions de crit�res :
		Mat.POO.updateWeight(CanBeCompared.AVG, 2.0); // La moyenne comptera pour deux unit�s, par d�faut, c'est fix� � 1. Le nombre d'absence reste donc � 1
		// Le score devrait maintenant �tre de 14.0 (6*2 + 2)
		System.out.println(gurvannTutored.getScore(Mat.POO));
		// Le score est bien de 14.0
		
		// Tous les �l�ments de comparaison sont proportionnables, la moyenne comme le nombre d'absences
		Mat.POO.updateWeight(CanBeCompared.AVG, 1.0);
		Mat.POO.updateWeight(CanBeCompared.ABS, 6.0);
		
		// Le score devrait etre de 18 (6*1 + 2*6)
		System.out.println(gurvannTutored.getScore(Mat.POO));
		// Le score est bien de 18
		
		// Bien �videmment, il est possible d'enlever un crit�re du calcul de score en mettant son poids � 0.
		// Modifier les poids des �l�ments de comparaison (Moyenne, nombre d'absences...) modifiera aussi la mani�re dont est faite l'affectation.
		
		// ici on cr�e 2 fichiers pour y stocker les etudiants de la session et leurs affectations
		File studentsFile = new File(System.getProperty("user.dir")+
				File.separator+"res"+
				File.separator+"json"+
				File.separator+"Students.json");
		
		File affectationsFile = new File(System.getProperty("user.dir")+
				File.separator+"res"+
				File.separator+"json"+
				File.separator+"affectations.json");
		try { // on cr��e les fichiers si ils n'existent pas
			studentsFile.getParentFile().mkdirs(); 
			studentsFile.createNewFile();
			affectationsFile.getParentFile().mkdirs();
			affectationsFile.createNewFile();
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		// les methodes d'exportation peuvent propager des erreures de type FileNotFoundException
		// elle sont donc entour�es par un try
		try {
			/* cette methode vas recuperer les attributs de chacuns des tutor�s et les associ�e a une clef
			 * au format "Tutored"/"Tutor" suivit d'un numeros Automatique 
			 * exemple : Tutor0 : {name:dummy,firstname:demo} ect...
			 * et rajouter au json une clef contenant le num�ro du dernier enregistr� pour les 2 types
			 * si on enregistre 10 tuteur la clef "howManyTutors" permettra de recup�rer la valeur 9 
			 * (les numAuto commencants a 0) */
			jsonTools.exportAllStudents(studentsFile);
			
			jsonTools.exportAllAffectations(affectationsFile);
			/*cette methode vas exporter les Sets de tutor�s de chaque tuteurs
			 * mais au lieu de r��crire les �tudiants en entiers elle vas utilis� les clefs
			 * cr��es lors de l'eportation des etudiants */
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		
		// jsontools integre les m�thodes inverses : importAllStudents et importAllAffectations

	}
}