package poo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import poo.criterion.CanBeCompared;
import poo.main.Mat;
import poo.main.Tutored;

class ScoreTest {

	Tutored t1 = new Tutored("BRENNE", "Gurvann", 1, 0);
	
	@Test
	void scoreTest() {
		t1.addAverage(Mat.ALGO, 2.0);
		t1.addAverage(Mat.BDD, 8.0);
		assertEquals(t1.getScore(Mat.ALGO), 2.0);
		assertEquals(t1.getScore(Mat.BDD), 8.0);
		t1.setNbAbs(2);
		assertEquals(t1.getScore(Mat.ALGO), 4.0);
		assertEquals(t1.getScore(Mat.BDD), 10.0);
		Mat.ALGO.updateWeight(CanBeCompared.AVG, 2.0);
		Mat.BDD.updateWeight(CanBeCompared.AVG, 3.0);
		assertEquals(t1.getScore(Mat.ALGO), 6.0);
		assertEquals(Mat.ALGO.getWeight(CanBeCompared.AVG), 2.0);
		assertEquals(t1.getScore(Mat.ALGO), 6);
		assertEquals(Mat.BDD.getWeight(CanBeCompared.AVG), 3.0);
		assertEquals(t1.getScore(Mat.BDD), 26.0);
		Mat.BDD.updateWeight(CanBeCompared.ABS, 0.5);
		assertEquals(Mat.BDD.getWeight(CanBeCompared.ABS), 0.5);
		assertEquals(t1.getScore(Mat.BDD), 25.0);		
	}
}
