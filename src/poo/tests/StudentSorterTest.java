package poo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import poo.main.Mat;
import poo.main.Student;
import poo.main.StudentSorter;
import poo.main.Tutor;
import poo.main.Tutored;

class StudentSorterTest {
	List<Student> students = new ArrayList<Student>();
	Tutor t4 = new Tutor("HAZEBROUCK", "Antoine", 3, 0, Mat.ALGO, 14.0);
	Tutor t3 = new Tutor("AUTRE", "Tuteur", 3, 2, Mat.BDD, 15.0);
	Tutor t2 = new Tutor("DEUDON", "Alexandre", 2, 0, Mat.ALGO, 15.0);
	Tutored t1 = new Tutored("BRENNE", "Gurvann", 1, 0);
	
	// Ordre normal : t4 > t3 > t2 > t1
	
	@Test
	void sortTest() {
		students.add(t3); students.add(t1); students.add(t4); students.add(t2);
		assertEquals(students.size(), 4);
		assertEquals(students.get(0), t3);
		assertEquals(students.get(1), t1);
		assertEquals(students.get(2), t4);
		assertEquals(students.get(3), t2);
		Collections.sort(students, new StudentSorter(Mat.ALGO));
		assertEquals(students.size(), 4);
		assertEquals(students.get(0), t4);
		assertEquals(students.get(1), t3);
		assertEquals(students.get(2), t2);
		assertEquals(students.get(3), t1);
	}
	
}
