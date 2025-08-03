package poo.tests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;

class CriterionTest {

	Criterion c = new Criterion(">=", 10.0, CanBeCompared.AVG, true);
	
	@Test
	void signTest() {
		assertEquals(c.getSign(), ">=");
		c.setSign("<");
		assertEquals(c.getSign(), "<");		
	}
	
	@Test
	void tresholdTest() {
		assertEquals(c.getTreshold(), 10.0);
		c.setTreshold(8.0);
		assertEquals(c.getTreshold(), 8.0);
	}
	
	@Test
	void toCompareTest() {
		assertEquals(c.getToCompare(), CanBeCompared.AVG);
		c.setToCompare(CanBeCompared.ABS);
		assertEquals(c.getToCompare(), CanBeCompared.ABS);
	}
	
	@Test
	void forTutorsTest() {
		assertTrue(c.isForTutors());
		c.setForTutors(false);
		assertFalse(c.isForTutors());
	}
}
