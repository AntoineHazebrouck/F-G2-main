package json;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;

import poo.exceptions.DoesNotValidCriteria;
import poo.main.Mat;
import poo.main.Student;
import poo.main.Tutor;
import poo.main.Tutored;

public abstract class jsonTools {
	
	private static Map<Student,String> studentAsStrings  = new HashMap<>();;
	private static Map<String,Student> stringToStudent = new HashMap<>();;
	private static JSONObject outputJson = new JSONObject();
	
	public static void init() {
		int idx = 0;
		String key;
		for(Tutored tutored : Tutored.getAllTutoreds()) {
			key = "tutored"+idx++;
			outputJson.put(key,toJsonString(tutored));
			studentAsStrings.put(tutored, key);
		}
		outputJson.put("howManyTutoreds", idx);
		idx = 0;
		for(Tutor tutor : Tutor.getAllTutors()) {
			key = "tutor"+idx++;
			outputJson.put(key,toJsonString(tutor));
			studentAsStrings.put(tutor, key);
		}
		outputJson.put("howManyTutors", idx);
		for (Student value: studentAsStrings.keySet()) {
			stringToStudent.put(studentAsStrings.get(value), value);
		}
	}
	
	public static void importAllStudents(File aFile) {
		String content = "";
		try {
			content = Files.readString(aFile.toPath());
		} catch (IOException e) {
			e.printStackTrace();
		}
		JSONObject myJson = new JSONObject(content);
		JSONObject attribs;
		int howMany = myJson.getInt("howManyTutors");
		for (int i = 0; i < howMany; i++) {
			attribs = new JSONObject(myJson.getString("tutor"+i));
			Mat tutorMat = Mat.valueOf(attribs.getString("tutorMat"));
			Double average = attribs.getDouble("average");
			int year = attribs.getInt("year");
			int nbAbs = attribs.getInt("nbAbs");
			String name = attribs.getString("name");
			String firstname = attribs.getString("firstname");
			new Tutor(name, firstname, year, nbAbs, tutorMat, average);
		}
		howMany = myJson.getInt("howManyTutoreds");
		for (int i = 0; i < howMany; i++) {
			attribs = new JSONObject(myJson.getString("tutored"+i));
			int year = attribs.getInt("year");
			int nbAbs = attribs.getInt("nbAbs");
			String name = attribs.getString("name");
			String firstname = attribs.getString("firstname");
			JSONObject averages = new JSONObject(""+attribs.get("averages"));
			Map<Mat,Double> averagesMap = new HashMap<>();
			for (String key : averages.keySet()){
				averagesMap.put(Mat.valueOf(key), averages.getDouble(key));
			}
			Tutored tmp = new Tutored(name, firstname, year, nbAbs, averagesMap);
		}
		jsonTools.init();
	}
	
	public static void importAllAffectations(File aFile) throws DoesNotValidCriteria {
		if (studentAsStrings.isEmpty()) init();
		String content = "";
		try {
			content = Files.readString(aFile.toPath());
		} catch (IOException e) {
			e.printStackTrace();
		}
		Tutor tmp;
		JSONObject myJson = new JSONObject(content);
		for (String key : myJson.keySet()) {
			tmp = (Tutor) stringToStudent.get(key);
			JSONArray jsonArray = (JSONArray) myJson.get(key);
			for (int i=0; i<jsonArray.length(); i++) {
			    tmp.addTutored((Tutored) stringToStudent.get(jsonArray.getString(i)));
			}
			
		}
	}
	
	public static String toJsonString(Object o){
		StringBuilder outputString = new StringBuilder("{");
		for (Field field : getAllFields(o.getClass())) {
			if (!Modifier.toString(field.getModifiers()).contains("transient") &&
				!Modifier.toString(field.getModifiers()).contains("static")) {
				try {
					field.setAccessible(true);
					if (field.get(o) instanceof Set) {} else if (field.get(o) instanceof Map) {
						Object sample = new Object();
						Map aMap = (Map<Object,Object>)field.get(o);
						for (Object object : aMap.keySet()) {sample = aMap.get(object);break;}
						if (!(sample instanceof Student)) {
							outputString.append(field.getName()+":"+mapToJsonString(aMap)+",");
						}
					} else {
						outputString.append(field.getName()+":"+field.get(o).toString()+",");
					}
				} catch (IllegalAccessException e) {
					e.printStackTrace();
				}
			}
		}
		outputString.setCharAt(outputString.length()-1, '}');
		return outputString.toString();
	}
	
	public static String setToJsonString(Set<? extends Student> myCollection) {
		if (myCollection.size()<1) return "[]";
		StringBuilder outputString = new StringBuilder("[");
		for (Student student : myCollection) {
			outputString.append(studentAsStrings.get(student)+",");
		}
		outputString.setCharAt(outputString.length()-1, ']');
		return outputString.toString();
	}
	
	public static <t1,t2> String mapToJsonString(Map<t1,t2> myMap) {
		String value;
		if (myMap.isEmpty()) return "{}";
		StringBuilder outputString = new StringBuilder("{");
		for (Map.Entry<t1, t2> entry : myMap.entrySet()) {
			if (entry.getValue() instanceof Student) {
				value = studentAsStrings.get(entry.getValue());
			} else {
				value = entry.getValue().toString();
			}
			outputString.append(entry.getKey()+":"+value+",");
			
		}
		outputString.setCharAt(outputString.length()-1, '}');
		return outputString.toString();
	}

	public static Field[] getAllFields(Class<?> myClass) {
		if (myClass.getSuperclass().equals(Object.class)) {
			return myClass.getDeclaredFields();    		
		} else {
			return joinFieldsArrays(myClass.getDeclaredFields(),getAllFields(myClass.getSuperclass()));
		}
	}

	public static Field[] joinFieldsArrays(Field[] t1, Field[] t2){
		Field[]	outputArray = new Field[t1.length+t2.length];
		int idx = 0;
		for (Field field : t1) {
			outputArray[idx] = field;
			idx++;
		}
		for (Field field : t2) {
			outputArray[idx] = field;
			idx++;
		}
		return outputArray;
	}

	public static void exportAllStudents(File aFile) throws FileNotFoundException {
		if (studentAsStrings.isEmpty()) init();
		PrintWriter printwriter = new PrintWriter(aFile);
		outputJson.write(printwriter); 
		printwriter.close();
	}
	
	public static void exportAllAffectations(File aFile) throws FileNotFoundException {
		if (studentAsStrings.isEmpty()) init();
		PrintWriter printwriter = new PrintWriter(aFile);
		JSONObject outputJson = new JSONObject(jsonOfAllAffecteds());
		outputJson.write(printwriter); 
		printwriter.close();
	}
	
	public static String jsonOfAllAffecteds() {
		StringBuilder outputString = new StringBuilder("{");
		for (Tutor tutor : Tutor.getAllTutors()) {
			outputString.append(studentAsStrings.get(tutor)+":"+setToJsonString(tutor.getTutoreds())+",");			
		}
		outputString.setCharAt(outputString.length()-1, '}');
		return outputString.toString();
	}

}