
package ComAndGoBackend;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    private final DataSource dataSource;

    public DatabaseController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/database-test")
    public String testDatabase() {
        try (Connection connection = dataSource.getConnection()) {

            return "SUCCESS! Connected to Supabase PostgreSQL.";

        } catch (SQLException e) {

            return "DATABASE CONNECTION FAILED: " + e.getMessage();
        }
    }
}
