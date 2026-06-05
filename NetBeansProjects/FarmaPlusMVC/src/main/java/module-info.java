module com.uacm.pf.farmaplus {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql; // Permite que tu DAO se conecte a MariaDB

    // Abrimos el paquete principal a JavaFX
    opens com.uacm.pf.farmaplus to javafx.fxml;
    
    // ¡NUEVO!: Abrimos la carpeta de controladores para que los FXML los encuentren
    opens com.uacm.pf.farmaplus.controller to javafx.fxml; 
    
    // ¡NUEVO!: Abrimos la carpeta de modelos para que las tablas (TableView) puedan leer los datos
    opens com.uacm.pf.farmaplus.model to javafx.base; 

    // Exportamos el paquete principal para que la app pueda arrancar
    exports com.uacm.pf.farmaplus;

    
    // EXTREMADAMENTE IMPORTANTE: Permite a JavaFX leer tus imágenes
    opens com.uacm.pf.farmaplus.imagenes to javafx.graphics, javafx.fxml; 
    

}

