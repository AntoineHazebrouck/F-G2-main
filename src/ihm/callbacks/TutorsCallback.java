package ihm.callbacks;

import ihm.MainController;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.Cell;
import javafx.scene.control.ListCell;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;
import poo.main.Student;
import poo.main.Tutor;
import poo.main.Tutored;

public class TutorsCallback<T extends TreeView<Student>, J extends TreeCell<Student>>
        implements Callback<TreeView<Student>, TreeCell<Student>> {

    private static MainController instance;

    public TutorsCallback(MainController anInstance) {
        instance = anInstance;
    }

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
                    && !((Tutored) source.getItem()).isAffected(instance.currentRessource)
            // TODO -> check avec canBeAdded(...)
                    && ((Tutor) treeCell.getTreeItem().getValue()).canBeAdded((Tutored) source.getItem())

            ) {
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

                // supprimer de la list view
                // source.getListView().getItems().remove(source.getItem());

                // le rendre affected
                // TODO!!! pb avec l addTutor sur les 2eme annee
                
                    ((Tutored) source.getItem()).addTutor((Tutor) treeCell.getTreeItem().getValue());


                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });

        treeCell.setOnMousePressed(new EventHandler<Event>() {

            @Override
            public void handle(Event arg0) {

                if (treeCell.getTreeItem().getValue().isTutor()) {
                    // si on click sur un tutor -> on update le tutor
                    instance.currentTutor = treeCell.getTreeItem();
                    instance.currentTutorLabel.setText(instance.currentTutor.getValue().interfaceToString());
                    instance.tutorAverage.setText("" + ((Tutor) instance.currentTutor.getValue()).getAverage());
                    instance.tutorAbsences.setText("" + instance.currentTutor.getValue().getNbAbs());
                    instance.tutorYear.setText("" + instance.currentTutor.getValue().getSchoolYear());
                    instance.currentTutorBox.setDisable(false);
                    instance.currentTutoredBox.setDisable(true);
                } else {
                    // si on click sur un tutored -> on update: le Tutored avec son Tutor
                    // on update les details Tutor
                    instance.currentTutor = (TreeItem<Student>) treeCell.getTreeItem().getParent();
                    instance.currentTutorLabel.setText(instance.currentTutor.getValue().interfaceToString());
                    instance.tutorAverage.setText("" + ((Tutor) instance.currentTutor.getValue()).getAverage());
                    instance.tutorAbsences.setText("" + instance.currentTutor.getValue().getNbAbs());
                    instance.tutorYear.setText("" + instance.currentTutor.getValue().getSchoolYear());

                    // on update les details Tutored
                    instance.currentTutored = (TreeItem<Student>) treeCell.getTreeItem();
                    instance.currentTutoredLabel.setText(instance.currentTutored.getValue().interfaceToString());
                    instance.tutoredAverage.setText(
                            "" + ((Tutored) instance.currentTutored.getValue()).getAverage(instance.currentRessource));
                    instance.tutoredAbsences.setText("" + instance.currentTutored.getValue().getNbAbs());

                    instance.score.setText( "" +
                        (instance.currentTutored.getValue().getScore(instance.currentRessource) +
                        instance.currentTutor.getValue().getScore(instance.currentRessource))
                    );

                    instance.currentTutoredBox.setDisable(false);
                    instance.currentTutorBox.setDisable(false);
                    instance.unasignButton.setDisable(false);
                }


            }

        });

        return treeCell;
    };
}
