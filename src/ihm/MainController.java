package ihm;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import org.controlsfx.control.CheckComboBox;

import ihm.callbacks.StudentListChangeListener;
import ihm.callbacks.TutoredsCallback;
import ihm.callbacks.TutorsCallback;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import json.jsonTools;
import poo.criterion.CanBeCompared;
import poo.criterion.Criterion;
import poo.exceptions.HasNoTutorForThisRessourceException;
import poo.graph.Graph;
import poo.main.Mat;
import poo.main.Student;
import poo.main.Teacher;
import poo.main.Tutor;
import poo.main.Tutored;

public class MainController
        implements Initializable {

    public static Mat currentRessource = Mat.ALGO;
    @FXML
    public Label currentRessourceLabel;

    @FXML
    public TreeView<Student> tutors;
    public TreeItem<Student> root = new TreeItem<>(null);

    @FXML
    public ListView<Student> tutoreds;

    @FXML
    public Label currentTutoredLabel;
    public TreeItem<Student> currentTutored;

    @FXML
    public Label currentTutorLabel;
    public TreeItem<Student> currentTutor;
    @FXML
    public VBox currentTutorBox;
    @FXML
    public VBox currentTutoredBox;

    @FXML
    public Label tutoredAverage;
    @FXML
    public Label tutoredAbsences;

    @FXML
    public Label tutorAverage;
    @FXML
    public Label tutorAbsences;
    @FXML
    public Label tutorYear;

    @FXML
    public Label score;

    @FXML
    public Button unasignButton;

    @FXML
    public CheckComboBox<Criterion> tutorsCriteria;

    @FXML
    public CheckComboBox<Criterion> tutoredsCriteria;

    // TEMP
    private static Map<Mat, Double> averages = new HashMap<>();
    static {
        averages.put(currentRessource, 17.0);
    }

    private static Map<Mat, Double> thresholdAverages = new HashMap<>();
    static {
        thresholdAverages.put(currentRessource, 8.0);
    }

    private static Map<Mat, Double> bddAverages = new HashMap<>();
    static {
        bddAverages.put(Mat.BDD, 15.0);
    }

    private static File studentsFile = new File(System.getProperty("user.dir") +
                File.separator + "res" +
                File.separator + "json" +
                File.separator + "Students.json");
    static {
        studentsFile.getParentFile().mkdirs();
    }

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        // TEACHER
        new Teacher("Nongaillard", "Antoine", Mat.ALGO);
        new Teacher("Mathieu", "Philipe", Mat.BDD);
        currentRessourceLabel.setText(currentRessource.interfaceToString());
        
        // FILES
        jsonTools.importAllStudents(studentsFile);
        

        // CRITERES TEMP TODO
        ObservableList<Criterion> criteria = FXCollections.observableArrayList();
        criteria.addAll(
                new Criterion("<", 12.0, CanBeCompared.AVG, false),
                new Criterion("<", 5, CanBeCompared.ABS, false),

                new Criterion(">", 10.0, CanBeCompared.AVG, true),
                new Criterion("<", 5, CanBeCompared.ABS, true));
        for (Criterion criterion : criteria) {
            if (criterion.isForTutors()) {
                tutorsCriteria.getItems().add(criterion);
            } else {
                tutoredsCriteria.getItems().add(criterion);
            }
        }


        // init lists
        tutors.setShowRoot(false);
        tutors.setRoot(root);

        currentRessource.getTutors().forEach(s -> {
            root.getChildren().add(new TreeItem<>(s));
        });
        tutoreds.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tutoreds.getItems().addAll(currentRessource.getTutoreds());

        // cellfactory
        tutors.setCellFactory(new TutorsCallback<>(this));
        tutoreds.setCellFactory(new TutoredsCallback<>(this));

        // criteres listeners
        tutorsCriteria.getCheckModel().getCheckedItems().addListener(new StudentListChangeListener<Criterion>(this));
        tutoredsCriteria.getCheckModel().getCheckedItems().addListener(new StudentListChangeListener<Criterion>(this));
    }

    @FXML
    public void refresh() {
        updateLists();
    }

    @FXML
    public void autoAsign() { // TODO ca marche pas bien
        int maxSize = Integer.min(root.getChildren().size(), this.tutoreds.getItems().size());
        List<Student> tutoreds = new ArrayList<>();
        List<Student> tutors = new ArrayList<>();
       
        for (Student student : currentRessource.getTutors()) {
            if (tutors.size() < maxSize) {
                tutors.add(student);
            }
        }
        for (Student student : currentRessource.getTutoreds()) {
            if (tutoreds.size() < maxSize) {
                tutoreds.add(student);
            }
        }

        System.out.println(root.getChildren().size() + "|||" + this.tutoreds.getItems().size());
        System.out.println(tutors.size() + "|||" + tutoreds.size());
        Graph.addAllCouples(Graph.getAffectation(tutors, tutoreds, currentRessource));
        
        updateLists();
    }

    @FXML
    public void autoUnasign() {
        for (Student student : currentRessource.getTutoreds()) {
            Tutored tutored = (Tutored) student;
            tutored.removeTutor(currentRessource);
        }
        updateLists();
    }

    @FXML
    public void unasignStudent() throws HasNoTutorForThisRessourceException {
        currentTutorBox.setDisable(true); // suppr les details du tutor
        unasignButton.setDisable(true); // on suppr le bouton
        ((Tutored) currentTutored.getValue()).removeTutor(currentRessource); // on suppr l'association
        updateLists();
    }

    @FXML
    public void goToSettings() throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("settings.fxml"));
            Parent root = (Parent) loader.load();
            Stage stage = new Stage();

            stage.setTitle("Parametres d'affectation auto.");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            System.out.println("Can't load settings");
            e.printStackTrace();
        }
    }

    @FXML
    public void useAlgo() {
        switchRessource(Mat.ALGO);
    }

    @FXML
    public void useBdd() {
        switchRessource(Mat.BDD);
    }

    @FXML
    public void useNum() {
        switchRessource(Mat.NUM);
    }

    @FXML
    public void useGraph() {
        switchRessource(Mat.GRAPH);
    }

    @FXML
    public void useGpo() {
        switchRessource(Mat.GPO);
    }

    private void switchRessource(Mat ressource) {
        currentRessource = ressource;
        currentRessourceLabel.setText(currentRessource.interfaceToString());
        updateLists();
    }

    public void updateLists() {
        // TODO
        tutoreds.getItems().clear();
        for (Student student : currentRessource.getTutoreds()) {
            // Tutored tutored = (Tutored) student;
            if (student.validAllCriteria(currentRessource) && !student.isACopy()) {
                tutoreds.getItems().add(student);
            }
        }

        // on clear les tutors
        root.getChildren().clear();
        // on add les tutors
        for (Student student : currentRessource.getTutors()) {
            TreeItem<Student> temp = new TreeItem<>(student);
            // on add les tutoreds des tutors
            for (Tutored tutored : ((Tutor) student).getTutoreds()) {
                temp.getChildren().clear();
                // if (tutored.validAllCriteria(currentRessource))
                    temp.getChildren().add(new TreeItem<>(tutored));
            }
            if (!student.isACopy())
                root.getChildren().add(temp);
        }
    }
}
