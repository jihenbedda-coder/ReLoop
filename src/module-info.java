/**
 * 
 */
/**
 * 
 */
module ReLoop {
	requires java.sql;
	requires javafx.controls;
	requires javafx.fxml;
	exports View;
	requires org.xerial.sqlitejdbc;
	opens View to javafx.graphics, javafx.fxml;
	
}