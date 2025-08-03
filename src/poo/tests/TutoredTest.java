package poo.tests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import poo.criterion.CanBeCompared;
import poo.main.Mat;
import poo.main.Tutor;
import poo.main.Tutored;

class TutoredTest {

	Tutored t1 = new Tutored("BRENNE", "Gurvann", 1, 0);
	Tutor t2 = new Tutor("DEUDON", "Alexandre", 2, 0, Mat.ALGO, 15.0);
	
	@BeforeEach
	void init() {
		t1.addAverage(Mat.ALGO, 8.0);
	}
	
	@Test
	void getTutorsTest() {
		assertEquals(new HashMap<Mat, Tutor>(), t1.getTutors());
	}
	
	@Test
	void averagesTest() {
		assertEquals(t1.getAverages().size(), 1);
		t1.addAverage(Mat.ALGO, 9.0);
		t1.addAverage(Mat.BDD, 5.0);
		
		Map<Mat, Double> averagesTest1 = new HashMap<Mat, Double>();
		averagesTest1.put(Mat.ALGO, 9.0);
		averagesTest1.put(Mat.BDD, 5.0);

		assertEquals(t1.getAverages(), averagesTest1);
		assertEquals(t1.getAverages().size(), 2);
		assertEquals(t1.getAverage(Mat.BDD), 5.0);
		assertEquals(t1.getAverage(Mat.ALGO), 9.0);
		t1.addAverage(Mat.BDD, 7.0);
		assertEquals(t1.getAverage(Mat.BDD), 7.0);
		
		Map<Mat, Double> averagesTest2 = new HashMap<Mat, Double>();
		averagesTest2.put(Mat.ALGO, 6.0);
		averagesTest2.put(Mat.BDD, 9.0);
		t1.setAverages(averagesTest2);
		assertEquals(t1.getAverages().size(), 2);
		assertEquals(t1.getAverage(Mat.BDD), 9.0);
		assertEquals(t1.getAverage(Mat.ALGO), 6.0);
		
		t1.setAverages(new HashMap<Mat, Double>());
		t1.addAverage(Mat.GPO, 8.0);
		t1.addAverage(Mat.GRAPH, 0.0);
		t1.addAverages(averagesTest2);
	}
	
	@Test
	void allTutoredsTest() {
		int size = Tutored.getAllTutoreds().size();
		// Tutored t2 = new Tutored("", "", 1, 0);
		assertEquals(Tutored.getAllTutoreds().size(), (size+1));
	}

	@Test 
	void isAffectedTestAndTutors() {
		assertFalse(t1.isAffected(Mat.ALGO));
		assertEquals(t1.getTutors().size(), 0);
		t1.addTutor(t2);
		assertEquals(t1.getTutors().size(), 1);
		assertTrue(t2.getTutoreds().contains(t1));
		t1.removeTutor(Mat.ALGO);
	}
	
	@Test
	void isTutorTest() {
		assertTrue(t2.isTutor());
		assertFalse(t1.isTutor());
	}
	
	@Test
	void toStringTest() {
		assertEquals(t1.toString(), "BRENNE Gurvann - 1 annee - 0 absences - Moyennes : {ALGO=8.0}");
	}
	
	@Test
	void getToCompareValueTest() {
		assertEquals(t1.getToCompareValue(CanBeCompared.AVG, Mat.ALGO), 8.0);
		t1.addAverage(Mat.ALGO, 7.0);
		assertEquals(t1.getToCompareValue(CanBeCompared.AVG, Mat.ALGO), 7.0);
	}	
}
