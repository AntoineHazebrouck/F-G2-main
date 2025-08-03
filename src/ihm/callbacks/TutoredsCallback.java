package ihm.callbacks;

import ihm.MainController;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.Cell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeItem;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;
import poo.main.Student;
import poo.main.Tutored;

public class TutoredsCallback<T extends ListView<Student>, J extends ListCell<Student>>
        implements Callback<ListView<Student>, ListCell<Student>> {

    private static MainController instance;

    public TutoredsCallback(MainController anInstance) {
        instance = anInstance;
    }

    @Override
    public ListCell<Student> call(ListView<Student> arg0) {
        ListCell<Student> listCell = new ListCell<Student>() {
            @Override
            protected void updateItem(Student item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setStyle("-fx-background-color: " + "none" + ";");
                    setStyle("-fx-text-fill: " + "black" + ";");
                } else {
                    setText(item.interfaceToString());
                    if (!((Tutored) item).isAffected(instance.currentRessource))
                        setStyle("-fx-background-color: " + "red" + ";");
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
            listCell.setStyle("-fx-background-color: white;");
            listCell.setStyle("-fx-text-fill: " + "black" + ";");
        });

        listCell.setOnMousePressed(new EventHandler<Event>() {

            @Override
            public void handle(Event arg0) {
                instance.currentTutoredBox.setDisable(false);
                instance.currentTutorBox.setDisable(true);
                instance.unasignButton.setDisable(true);

                instance.currentTutored = new TreeItem<>(listCell.getItem());

                instance.currentTutoredLabel.setText(listCell.getItem().interfaceToString());
                instance.tutoredAbsences.setText("" + listCell.getItem().getNbAbs());
                instance.tutoredAverage
                        .setText("" + ((Tutored) listCell.getItem()).getAverage(MainController.currentRessource));

                if (((Tutored) listCell.getItem()).isAffected(MainController.currentRessource)) {
                    instance.currentTutorBox.setDisable(false);

                    instance.unasignButton.setDisable(false);
                    instance.currentTutor = new TreeItem<>(
                            ((Tutored) listCell.getItem()).getTutors().get(MainController.currentRessource));

                    instance.currentTutorLabel.setText(((Tutored) listCell.getItem()).getTutors()
                            .get(MainController.currentRessource).interfaceToString());
                    instance.tutorAbsences.setText("" + ((Tutored) listCell.getItem()).getTutors()
                            .get(MainController.currentRessource).getNbAbs());
                    instance.tutorAverage.setText("" + ((Tutored) listCell.getItem()).getTutors()
                            .get(MainController.currentRessource).getAverage());
                    instance.tutorYear.setText("" + ((Tutored) listCell.getItem()).getTutors()
                            .get(MainController.currentRessource).getSchoolYear());

                    instance.score.setText("" + (instance.currentTutor.getValue().getScore(MainController.currentRessource)
                            + instance.currentTutored.getValue().getScore(MainController.currentRessource)));
                }
            }

        });

        return listCell;
    }
}
