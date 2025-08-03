package poo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import poo.main.Mat;
import poo.main.Teacher;

class TeacherTest {

	Teacher t = new Teacher("BRENNE", "Gurvann", Mat.ALGO);
	
	@Test
	void inChargeTest() {
		assertEquals(t.getInCharge(), Mat.ALGO);
		t.setInCharge(Mat.BDD);
		assertEquals(t.getInCharge(), Mat.BDD);
	}
	
	@Test
	void toStringTest() {
		assertEquals("BRENNE Gurvann - En charge : Algorithmique", t.toString());
		t.setInCharge(Mat.BDD);
		assertEquals("BRENNE Gurvann - En charge : Base de donnees", t.toString());
	}
}
