package poo.tests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;
import poo.main.Mat;
import poo.main.Tutor;
import poo.main.Tutored;

class TutorTest {

	Tutor t1 = new Tutor("BRENNE", "Gurvann", 2, 0, Mat.ALGO, 15.0);
	Tutored t2 = new Tutored("DEUDON", "Alexandre", 1, 0, null);
	Tutored t3 = new Tutored("HAZEBROUCK", "Antoine", 1, 0, null);
	Tutor t4 = new Tutor("BRENNE", "Gurvann", 3, 0, Mat.ALGO, 15.0);
	
	@BeforeEach
	void init() {
		Map<Mat, Double> t2Averages = new HashMap<Mat, Double>();
		t2Averages.put(Mat.ALGO, 2.0);
		t2Averages.put(Mat.BDD, 12.0);
		
		Map<Mat, Double> t3Averages = new HashMap<Mat, Double>();
		t3Averages.put(Mat.ALGO, 5.0);
		t3Averages.put(Mat.BDD, 8.0);
		
		t2.setAverages(t2Averages);
		t3.setAverages(t3Averages);
		
		Mat.ALGO.addCriterion(new Criterion(">", 10.0, CanBeCompared.AVG, true));
		Mat.BDD.addCriterion(new Criterion(">", 15.0, CanBeCompared.AVG, true));
		Mat.ALGO.addCriterion(new Criterion("<", 10.0, CanBeCompared.AVG, false));
		Mat.ALGO.addCriterion(new Criterion("<", 10.0, CanBeCompared.AVG, false));
	}
	
	@Test
	void getTutoredsTest() {
		assertEquals(t1.getTutoreds(), new HashSet<Tutored>());
	}
	
	@Test
	void schoolYearTest() {
		assertEquals(t1.getSchoolYear(), 2);
		t1.setYear(3);
		assertEquals(t1.getSchoolYear(), 3);
		t1.setYear(2);
		assertEquals(t1.getSchoolYear(), 2);
	}
	
	@Test
	void nbAbsTest() {
		assertEquals(t1.getNbAbs(), 0);
		t1.setNbAbs(1);
		assertEquals(t1.getNbAbs(), 1);
		t1.setNbAbs(0);
		assertEquals(t1.getNbAbs(), 0);
	}
	
	@Test
	void isTutorTest() {
		assertTrue(t1.isTutor());
	}
	
	@Test
	void toStringTest() {
		assertEquals("BRENNE Gurvann - 2 annee - 0 absences - Matiere : ALGO - Moyenne : 15.0", t1.toString());
	}
	
	@Test
	void tutorMatTest() {
		assertEquals(t1.getTutorMat(), Mat.ALGO);
		t1.setTutorMat(Mat.BDD);
		assertEquals(t1.getTutorMat(), Mat.BDD);
		t1.setTutorMat(Mat.ALGO);
		assertEquals(t1.getTutorMat(), Mat.ALGO);
	}
	
	@Test
	void averageTest() {
		assertEquals(t1.getAverage(), 15.0);
		t1.setAverage(18.0);
		assertEquals(t1.getAverage(), 18.0);
		t1.setAverage(15.0);
		assertEquals(t1.getAverage(), 15.0);
	}
	
	@Test
	void validAllCriteriaTest() {
		assertTrue(t1.validAllCriteria(Mat.ALGO));
		assertFalse(t1.validAllCriteria(Mat.BDD));
		t1.setAverage(16.0);
		assertTrue(t1.validAllCriteria(Mat.BDD));
		t1.setAverage(15.0);
	}
	
	@Test
	void addRemoveTutoredTest() {
		assertTrue(t1.addTutored(t2));
		assertFalse(t1.addTutored(t3));
		assertEquals(t1.getTutoreds().size(), 1);
		t1.removeAllTutoreds();
		assertEquals(t1.getTutoreds().size(), 0);
		t3.addAverage(Mat.ALGO, 12.0);
		assertFalse(t1.addTutored(t3)); // t3 ne passe pas les crit�res de s�lection fix�s
		t3.addAverage(Mat.ALGO, 8.0); // On le fait passer les crit�res (Doit �tre < � 10.0)
		assertTrue(t1.addTutored(t3));
		assertEquals(t1.getTutoreds().size(), 1);
		assertFalse(t1.addTutored(t2));
		t1.removeTutored(t3);
		assertTrue(t1.getTutoreds().isEmpty());
		assertFalse(t2.isAffected(t1.getTutorMat()));
		assertTrue(t2.getAverages().containsKey(t1.getTutorMat()));
		assertTrue(t2.validAllCriteria(t1.getTutorMat()));
		
		assertTrue(t1.addTutored(t2));
		assertEquals(t2.getTutors().size(), 1);
		assertFalse(t4.addTutored(t2));
		assertTrue(t4.addTutored(t3));
		assertEquals(t4.getTutoreds().size(), 1);
		t1.removeTutored(t2);
		assertTrue(t4.addTutored(t2));
		assertEquals(t4.getTutoreds().size(), 2);
		t4.removeAllTutoreds();
		assertTrue(t4.getTutoreds().isEmpty());
	}
	
	@Test
	void getToCompareValue() {
		assertEquals(t1.getToCompareValue(CanBeCompared.AVG, Mat.ALGO), 15.0);
		t1.setAverage(13.0);
		assertEquals(t1.getToCompareValue(CanBeCompared.AVG, Mat.ALGO), 13.0);
	}
}
