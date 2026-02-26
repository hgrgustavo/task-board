package one.digitalinnovation;

import static one.digitalinnovation.persistence.config.ConnectionConfig.getConnection;

import java.sql.SQLException;

import liquibase.exception.LiquibaseException;
import one.digitalinnovation.persistence.migration.MigrationStrategy;
import one.digitalinnovation.ui.MainMenu;

public class App {
    public static void main(String[] args) throws SQLException, LiquibaseException {
    	try(var connection = getConnection()) {
    		new MigrationStrategy(connection).executeMigration();
    	}
    	new MainMenu().execute();
    }
}
