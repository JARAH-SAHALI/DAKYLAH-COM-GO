
package ComAndGoBackend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ComputerController {

    private final DataSource dataSource;

    public ComputerController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // GET ALL COMPUTERS
    @GetMapping("/computers")
    public List<Map<String, Object>> getComputers() {

        String sql = """
            SELECT computer_id, status, created_at, updated_at
            FROM public.computers
            ORDER BY computer_id
        """;

        List<Map<String, Object>> computers = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Map<String, Object> computer = new HashMap<>();

                computer.put("computerId",
                    result.getString("computer_id"));

                computer.put("status",
                    result.getString("status"));

                computer.put("createdAt",
                    result.getTimestamp("created_at").toString());

                computer.put("updatedAt",
                    result.getTimestamp("updated_at").toString());

                computers.add(computer);
            }

            return computers;

        } catch (SQLException e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to retrieve computers from database.",
                e
            );
        }
    }

    // CHANGE COMPUTER STATUS
    @PutMapping("/computers/{computerId}/status")
    public Map<String, String> updateComputerStatus(
        @PathVariable String computerId,
        @RequestBody Map<String, String> request
    ) {

        String newStatus = request.get("status");

        if (newStatus == null ||
            !(newStatus.equalsIgnoreCase("Available")
            || newStatus.equalsIgnoreCase("Occupied")
            || newStatus.equalsIgnoreCase("Defective"))) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid computer status."
            );
        }

        newStatus = capitalizeStatus(newStatus);

        try (Connection connection = dataSource.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String checkSql = """
                    SELECT status
                    FROM public.computers
                    WHERE computer_id = ?
                    FOR UPDATE
                """;

                String currentStatus;

                try (PreparedStatement check =
                    connection.prepareStatement(checkSql)) {

                    check.setString(1, computerId);

                    try (ResultSet result = check.executeQuery()) {

                        if (!result.next()) {
                            throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Computer not found."
                            );
                        }

                        currentStatus = result.getString("status");
                    }
                }

                if (newStatus.equals("Occupied")
                    && !currentStatus.equalsIgnoreCase("Occupied")) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Use the student booking process to occupy a computer."
                    );
                }

                if (newStatus.equals("Available")
                    && currentStatus.equalsIgnoreCase("Occupied")) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "End the active student session before making this computer available."
                    );
                }

                if (newStatus.equals("Defective")
                    && currentStatus.equalsIgnoreCase("Occupied")) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "End the active student session before marking this computer defective."
                    );
                }

                String updateSql = """
                    UPDATE public.computers
                    SET status = ?, updated_at = CURRENT_TIMESTAMP
                    WHERE computer_id = ?
                """;

                try (PreparedStatement update =
                    connection.prepareStatement(updateSql)) {

                    update.setString(1, newStatus);
                    update.setString(2, computerId);
                    update.executeUpdate();
                }

                connection.commit();

                return Map.of(
                    "message", "Computer status updated successfully.",
                    "computerId", computerId,
                    "status", newStatus
                );

            } catch (Exception e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to update computer status.",
                e
            );
        }
    }

    // END ACTIVE STUDENT SESSION
    @PostMapping("/computers/{computerId}/checkout")
    public Map<String, String> checkoutStudent(
        @PathVariable String computerId
    ) {

        try (Connection connection = dataSource.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String checkSql = """
                    SELECT status
                    FROM public.computers
                    WHERE computer_id = ?
                    FOR UPDATE
                """;

                try (PreparedStatement check =
                    connection.prepareStatement(checkSql)) {

                    check.setString(1, computerId);

                    try (ResultSet result = check.executeQuery()) {

                        if (!result.next()) {
                            throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Computer not found."
                            );
                        }

                        if (!"Occupied".equalsIgnoreCase(
                            result.getString("status"))) {

                            throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "This computer is not currently occupied."
                            );
                        }
                    }
                }

                String checkoutSql = """
                    UPDATE public.student_usage
                    SET status = 'Completed',
                        actual_time_out = CURRENT_TIMESTAMP
                    WHERE computer_id = ?
                    AND status = 'Active'
                """;

                int updated;

                try (PreparedStatement checkout =
                    connection.prepareStatement(checkoutSql)) {

                    checkout.setString(1, computerId);
                    updated = checkout.executeUpdate();
                }

                if (updated == 0) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No active student session was found."
                    );
                }

                String computerSql = """
                    UPDATE public.computers
                    SET status = 'Available',
                        updated_at = CURRENT_TIMESTAMP
                    WHERE computer_id = ?
                """;

                try (PreparedStatement update =
                    connection.prepareStatement(computerSql)) {

                    update.setString(1, computerId);
                    update.executeUpdate();
                }

                connection.commit();

                return Map.of(
                    "message", "Student session ended successfully.",
                    "computerId", computerId,
                    "status", "Available"
                );

            } catch (Exception e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to end student session.",
                e
            );
        }
    }

    private String capitalizeStatus(String status) {

        String lower = status.toLowerCase();

        return Character.toUpperCase(lower.charAt(0))
            + lower.substring(1);
    }
}
