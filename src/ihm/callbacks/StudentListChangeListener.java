package ihm.callbacks;

import ihm.MainController;
import javafx.collections.ListChangeListener;
import poo.criterion.Criterion;

public class StudentListChangeListener<T extends Criterion>
implements ListChangeListener<Criterion> {

    MainController instance;

    public StudentListChangeListener(MainController instance) {
        this.instance = instance;
    }



    @Override
    public void onChanged(Change<? extends Criterion> arg0) {
        MainController.currentRessource.clearCriteria();
        for (Criterion criterion : arg0.getList()) {
            MainController.currentRessource.addCriterion(criterion);
        }
        instance.updateLists();
    }
}
