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
	opens View to javafx.graphics, javafx.fxml;
	
}