package be.kdg.integration2.mvpglobal.view.aboutscreen;

import be.kdg.integration2.mvpglobal.model.*;
import be.kdg.integration2.mvpglobal.view.UISettings;

public class AboutScreenPresenter {

    public AboutScreenPresenter(MVPModel model, AboutScreenView view, UISettings uiSettings) {
        view.getBtnOk().setOnAction(event -> view.getScene().getWindow().hide());
    }
}
