package one.digitalinnovation.persistence.migration;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.SQLException;

import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import static one.digitalinnovation.persistence.config.ConnectionConfig.getConnection;

@RequiredArgsConstructor
public class MigrationStrategy {
	private final Connection connection;

	public void executeMigration() throws SQLException, LiquibaseException {
	    try(PrintStream logStream = new PrintStream(new FileOutputStream("liquibase.log"))) {
	        redirectSystemStreams(logStream);

	        try(JdbcConnection jdbcConnection = new JdbcConnection(connection)) {
	            Liquibase liquibase = new Liquibase(
	                    "db/changelog/db.changelog-master.yml",
	                    new ClassLoaderResourceAccessor(),
	                    jdbcConnection
	            );
	            liquibase.update();
	        }

	    } catch(IOException e) {
	        e.printStackTrace();
	    } finally {
	        restoreSystemStreams();
	    }
	}

	private void redirectSystemStreams(PrintStream stream) {
	    System.setOut(stream);
	    System.setErr(stream);
	}

	private void restoreSystemStreams() {
	    System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out)));
	    System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err)));
	}
}
