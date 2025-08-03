package ihm;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;

import ihm.callbacks.TutoredsCallback;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Cell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Slider;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;
import poo.criterion.CanBeCompared;
import poo.main.Student;
import poo.main.Tutor;
import poo.main.Tutored;

public class SettingsController extends MainController
// implements Initializable
{
    @FXML
    Slider absencesRate;
    @FXML
    Slider averageRate;

    @FXML
    TreeView<Student> unlinkedTutors;
    TreeItem<Student> root2 = new TreeItem<>(null);

    @FXML
    ListView<Student> unlinkedTutoreds;

    // Map<Tutor, Set<Tutored>> unlinked = new HashMap<>();

    @Override
    public void updateLists() {
        root2.getChildren().clear();
        // on add tout les tutors
        for (Student student : currentRessource.getTutors()) {
            Tutor tutor = (Tutor) student;
            TreeItem<Student> currentTreeItem = new TreeItem<>(student);
            for (Tutored tutored : tutor.getAvoidTutoreds()) {
                currentTreeItem.getChildren().add(new TreeItem<>(tutored));
            }
            root2.getChildren().add(currentTreeItem);
        }

        // on add tout les tutoreds
        unlinkedTutoreds.getItems().clear();
        unlinkedTutoreds.getItems().addAll(currentRessource.getTutoreds());

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        absencesRate.setValue(MainController.currentRessource.getWeight(CanBeCompared.ABS));
        absencesRate.valueProperty().addListener(new ChangeListener<Number>() {

            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldValue, Number newValue) {
                MainController.currentRessource.updateWeight(CanBeCompared.ABS, absencesRate.getValue());
            }

        });

        averageRate.setValue(MainController.currentRessource.getWeight(CanBeCompared.AVG));
        averageRate.valueProperty().addListener(new ChangeListener<Number>() {

            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldValue, Number newValue) {
                MainController.currentRessource.updateWeight(CanBeCompared.ABS, absencesRate.getValue());
            }

        });

        // ===============================
        // TUTORS
        unlinkedTutors.setShowRoot(false);
        unlinkedTutors.setRoot(root2);

        // TUTOREDS
        unlinkedTutoreds.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        updateLists();

        // // cellfactory
        unlinkedTutors.setCellFactory(new Callback<TreeView<Student>, TreeCell<Student>>() {

            @Override
            public TreeCell<Student> call(TreeView<Student> arg0) {
                TreeCell<Student> treeCell = new TreeCell<>() {
                    @Override
                    protected void updateItem(Student item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setText(null);
                        } else {
                            setText(item.interfaceToString());
                        }
                    }
                };

                treeCell.setOnDragDetected((MouseEvent event) -> {
                    Dragboard db = treeCell.startDragAndDrop(TransferMode.ANY);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(treeCell.getItem().toString());
                    db.setContent(content);
                    event.consume();
                });

                treeCell.setOnDragEntered((DragEvent event) -> {
                    treeCell.setStyle("-fx-background-color: aqua;");
                });

                treeCell.setOnDragExited((DragEvent event) -> {
                    treeCell.setStyle("");
                });

                treeCell.setOnDragOver((DragEvent event) -> {
                    Dragboard db = event.getDragboard();

                    // System.out.println("source: " + event.getGestureSource());
                    // System.out.println("target: " + event.getTarget());

                    Cell<Student> source = (Cell<Student>) event.getGestureSource();

                    if (db.hasString()
                            && !treeCell.equals(source) // on l'ajoute pas a lui meme
                            && treeCell.getTreeItem().getValue().isTutor() // on add sur un tuteur
                            && !source.getItem().isTutor() // on add un tutored
                    // && !((Tutored) source.getItem()).isAffected(currentRessource)
                            && !((Tutor) treeCell.getItem()).getAvoidTutoreds().contains((Tutored) source.getItem())) {
                        event.acceptTransferModes(TransferMode.ANY);
                    }

                    event.consume();
                });

                treeCell.setOnDragDropped((DragEvent event) -> {
                    Dragboard db = event.getDragboard();
                    boolean success = false;

                    ListCell<Student> source = (ListCell<Student>) event.getGestureSource();

                    if (db.hasString()) {
                        // ajouter au tree
                        treeCell.getTreeItem().getChildren().add(new TreeItem<Student>(source.getItem()));
                        treeCell.getTreeItem().setExpanded(true);

                        ((Tutor) treeCell.getItem()).getAvoidTutoreds().add((Tutored) source.getItem());
                        // unlinked.get(treeCell.getTreeItem().getValue()).add((Tutored)
                        // source.getItem());
                        System.out.println(((Tutor) treeCell.getItem()).getAvoidTutoreds());

                        success = true;
                    }
                    event.setDropCompleted(success);
                    event.consume();
                });

                return treeCell;
            };
        });
        unlinkedTutoreds.setCellFactory(new Callback<>() {
            @Override
            public ListCell<Student> call(ListView<Student> arg0) {
                ListCell<Student> listCell = new ListCell<Student>() {
                    @Override
                    protected void updateItem(Student item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setText(null);
                        } else {
                            setText(item.interfaceToString());
                        }
                    }
                };

                listCell.setOnDragDetected((MouseEvent event) -> {
                    Dragboard db = listCell.startDragAndDrop(TransferMode.ANY);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(listCell.getItem().toString());
                    db.setContent(content);
                    event.consume();
                });

                listCell.setOnDragEntered((DragEvent event) -> {
                    // listCell.setStyle("-fx-background-color: aqua;");
                });

                listCell.setOnDragExited((DragEvent event) -> {
                    // listCell.setStyle("");
                });

                listCell.setOnDragOver((DragEvent event) -> {
                    Dragboard db = event.getDragboard();

                    Cell<Student> source = (Cell<Student>) event.getGestureSource();

                    // if (db.hasString()
                    // && source.getParent() != arg0 // on add pas dans sois meme
                    // && !source.getItem().isTutor()
                    // ) {
                    // event.acceptTransferModes(TransferMode.ANY);
                    // // if (event.getGestureSource() instanceof ListCell<Student>) {
                    // // System.out.print("liste!!!!");
                    // // }
                    // }

                    // ON PEUT RIEN DROP DANS LES TUTOREDS

                    event.consume();
                });

                // listCell.setOnDragDropped((DragEvent event) -> {
                // // System.out.println("listCell.setOnDragDropped");
                // Dragboard db = event.getDragboard();
                // boolean success = false;
                // if (db.hasString()) {

                // success = true;
                // }
                // event.setDropCompleted(success);
                // event.consume();
                // });

                listCell.setOnDragDone((DragEvent event) -> {
                    listCell.setStyle("-fx-background-color: orange;");
                    listCell.setStyle("-fx-text-fill: " + "black" + ";");
                });

                // listCell.setOnMousePressed(new EventHandler<Event>() {

                //     @Override
                //     public void handle(Event arg0) {
                //         // TODO
                //         instance.currentTutoredBox.setDisable(false);
                //         instance.currentTutorBox.setDisable(true);
                //         instance.unasignButton.setDisable(true);

                //         instance.currentTutoredLabel.setText(listCell.getItem().interfaceToString());
                //         instance.tutoredAbsences.setText("" + listCell.getItem().getNbAbs());
                //         instance.tutoredAverage
                //                 .setText("" + ((Tutored) listCell.getItem()).getAverage(instance.currentRessource));

                //         // // si il est affecte: on enable le tutorBox + unasignButton
                //         // if (((Tutored) listCell.getItem()).isAffected(instance.currentRessource)) {
                //         // instance.unasignButton.setDisable(false);
                //         // instance.currentTutorBox.setDisable(true);

                //         // }
                //     }

                // });

                return listCell;
            }
        });
    }

    @FXML
    public void reset() {
        for (Student student : currentRessource.getTutors()) {
            ((Tutor) student).getAvoidTutoreds().clear();
        }
        updateLists();
    }
}
