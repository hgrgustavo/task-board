package one.digitalinnovation.persistence.config;

import static lombok.AccessLevel.PRIVATE;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import lombok.NoArgsConstructor;

@NoArgsConstructor(access = PRIVATE)
public class ConnectionConfig {
	// TODO: get those values from .env file instead
	private static final String PASSWORD = "hgrgustavo@devpostgres69";
	private static final String USER = "hgrgustavo";
	private static final String URL = "jdbc:postgresql://localhost:5433/dev";

	public static Connection getConnection() throws SQLException {
		Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
		connection.setAutoCommit(false);
		return connection;
	}
}