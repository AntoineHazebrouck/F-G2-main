package poo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;
import poo.main.Mat;

class MatTest {

	@Test
	void getLabelTest() {
		assertEquals(Mat.ALGO.getLabel(), "Algorithmique");
		assertEquals(Mat.BDD.getLabel(), "Base de donnees");
	}
	
	@Test
	void criteriaTest() {
		assertEquals(Mat.ALGO.getTutorsCriteria().size(), 0);
		assertEquals(Mat.BDD.getTutorsCriteria().size(), 0);
		Mat.ALGO.addCriterion(new Criterion(">", 10.0, CanBeCompared.AVG, true));
		assertEquals(Mat.ALGO.getTutorsCriteria().size(), 1);
		assertEquals(Mat.ALGO.getTutoredsCriteria().size(), 0);
		Mat.BDD.addCriterion(new Criterion("<", 12.0, CanBeCompared.ABS, false));
		Mat.BDD.addCriterion(new Criterion("<", 12.0, CanBeCompared.ABS, true));
		assertEquals(Mat.BDD.getTutorsCriteria().size(), 1);
		assertEquals(Mat.BDD.getTutoredsCriteria().size(), 1);
		Mat.ALGO.clearCriteria();
		Mat.BDD.clearCriteria();
		assertEquals(Mat.ALGO.getCriteriaSize(), 0);
		assertEquals(Mat.BDD.getCriteriaSize(), 0);
		Set<Criterion> criteria = new HashSet<Criterion>();
		criteria.add(new Criterion(">", 10.0, CanBeCompared.ABS, true));
		criteria.add(new Criterion("<", 12.0, CanBeCompared.ABS, true));
		criteria.add(new Criterion(">=", 8.0, CanBeCompared.ABS, true));
		criteria.add(new Criterion(">", 2.0, CanBeCompared.ABS, false));
		criteria.add(new Criterion("<", 15.0, CanBeCompared.ABS, false));
		criteria.add(new Criterion(">=", 1.0, CanBeCompared.ABS, false));
		criteria.add(new Criterion("<=", 10.0, CanBeCompared.ABS, false));
		Mat.ALGO.addCriteria(criteria);
		assertEquals(Mat.ALGO.getCriteriaSize(), 7);
		assertEquals(Mat.ALGO.getTutoredsCriteria().size(), 4);
		assertEquals(Mat.ALGO.getTutorsCriteria().size(), 3);
		Mat.ALGO.clearCriteria();
		assertEquals(Mat.ALGO.getCriteriaSize(), 0);
	}
	
	@Test
	void weightsTest() {
		assertEquals(Mat.ALGO.getWeights().size(), 2);
		assertEquals(Mat.ALGO.getWeight(CanBeCompared.AVG), 1.0);
		Mat.ALGO.updateWeight(CanBeCompared.AVG, 2.0);
		assertEquals(Mat.ALGO.getWeight(CanBeCompared.AVG), 2.0);
		assertEquals(Mat.ALGO.getWeight(CanBeCompared.ABS), 1.0);
	}
}
