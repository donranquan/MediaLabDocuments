package ui.controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

public class NotificationController {

    @FXML
    private ListView<String> notificationsList;

    public void setNotifications(List<String> notifications) {
        notificationsList.setItems(FXCollections.observableArrayList(notifications));
    }

    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) notificationsList.getScene().getWindow();
        stage.close();
    }
}
