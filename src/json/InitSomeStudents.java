package json;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;

import poo.main.Mat;
import poo.main.Teacher;
import poo.main.Tutor;
import poo.main.Tutored;

public abstract class InitSomeStudents {

    private static File studentsFile = new File(System.getProperty("user.dir") +
                File.separator + "res" +
                File.separator + "json" +
                File.separator + "Students.json");
    static {
        studentsFile.getParentFile().mkdirs();
    }

    private static Map<Mat, Double> averages1 = new HashMap<>();
    static {
        averages1.put(Mat.ALGO, 15.0);
    }

    private static Map<Mat, Double> averages2 = new HashMap<>();
    static {
        averages2.put(Mat.BDD, 15.0);
        averages2.put(Mat.ALGO, 13.0);
    }

    private static Map<Mat, Double> averages3 = new HashMap<>();
    static {
        averages2.put(Mat.BDD, 1.0);
        averages2.put(Mat.ALGO, 14.0);
    }

    private static Map<Mat, Double> averages4 = new HashMap<>();
    static {
        averages3.put(Mat.BDD, 15.0);
        averages3.put(Mat.ALGO, 1.0);
    }

    public static void initSomeStudents() {
        // TUTORS ALGO
        new Tutor("Hazebrouck", "Antoine", 3, 2, Mat.ALGO, 14.0);
        new Tutor("Deudon", "Alexandre", 2, 1, Mat.ALGO, 1.0);
        new Tutor("Brenne", "Gurvann", 2, 0, Mat.ALGO, 5.0);
        new Tutor("Jordon", "Jack", 3, 0, Mat.ALGO, 18.0);
        new Tutor("Wise", "Gordon", 2, 0, Mat.ALGO, 13.0);

        // TUTORS BDD
        new Tutor("Moreno", "Amie", 2, 0, Mat.BDD, 20.0);
        new Tutor("Handley", "Zubair", 2, 0, Mat.BDD, 17.0);
        new Tutor("Gillespie", "Ariella", 3, 0, Mat.BDD, 14.0);
        new Tutor("Lord", "Saim", 3, 0, Mat.BDD, 9.0);
        new Tutor("Blackwell", "Evelyn", 3, 0, Mat.BDD, 7.0);

        new Tutored("Jean", "Luc", 1, 0, averages1, new HashMap<>());
        new Tutored("Ezekiel", "Eva", 1, 4, averages2, new HashMap<>());
        new Tutored("Ezekiel", "Hubbard", 1, 0, averages3, new HashMap<>());
        new Tutored("Henna", "Lopez", 1, 7, averages4, new HashMap<>());
        new Tutored("Andrade", "Giorgia", 1, 3, averages1, new HashMap<>());
        new Tutored("Pritchard", "Anita", 1, 4, averages2, new HashMap<>());
        new Tutored("Hartley", "Jasmin", 1, 1, averages3, new HashMap<>());
        new Tutored("Parra", "Lopez", 1, 2, averages4, new HashMap<>());
    }

    public static void main(String[] args) {
        initSomeStudents();

        try {
            jsonTools.exportAllStudents(studentsFile);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
}
