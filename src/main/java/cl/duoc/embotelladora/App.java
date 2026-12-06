package cl.duoc.embotelladora;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/duoc/embotelladora/view/main-view.fxml"));
        Parent raiz = cargador.load();
        Scene escena = new Scene(raiz);
        stage.setTitle("Embotelladora Los Andes");
        stage.setScene(escena);
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.show();
    }
}
