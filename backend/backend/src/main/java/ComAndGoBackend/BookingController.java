
package ComAndGoBackend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.OffsetDateTime;

import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BookingController {

    private final DataSource dataSource;

    public BookingController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public record BookingRequest(
        String studentName,
        String studentNumber,
        OffsetDateTime timeIn,
        OffsetDateTime expectedTimeOut
    ) {}

    @PostMapping("/computers/{computerId}/book")
    public String bookComputer(
            @PathVariable String computerId,
            @RequestBody BookingRequest request) {

        if (request.studentName() == null ||
            request.studentName().isBlank() ||
            request.studentNumber() == null ||
            request.studentNumber().isBlank() ||
            request.timeIn() == null ||
            request.expectedTimeOut() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "All student and time fields are required."
            );
        }

        if (!request.expectedTimeOut().isAfter(request.timeIn())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Expected time-out must be later than time-in."
            );
        }

        String lockSQL = """
            SELECT status
            FROM public.computers
            WHERE computer_id = ?
            FOR UPDATE
        """;

        String insertSQL = """
            INSERT INTO public.student_usage
            (computer_id, student_name, student_number,
             time_in, expected_time_out, status)
            VALUES (?, ?, ?, ?, ?, 'Active')
        """;

        String updateSQL = """
            UPDATE public.computers
            SET status = 'Occupied',
                updated_at = NOW()
            WHERE computer_id = ?
        """;

        try (Connection connection = dataSource.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String currentStatus;

                try (PreparedStatement lockStatement =
                        connection.prepareStatement(lockSQL)) {

                    lockStatement.setString(1, computerId);

                    try (ResultSet result = lockStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Computer not found."
                            );
                        }

                        currentStatus = result.getString("status");
                    }
                }

                if (!"Available".equals(currentStatus)) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This computer is not available."
                    );
                }

                try (PreparedStatement insertStatement =
                        connection.prepareStatement(insertSQL)) {

                    insertStatement.setString(1, computerId);
                    insertStatement.setString(2, request.studentName().trim());
                    insertStatement.setString(3, request.studentNumber().trim());
                    insertStatement.setTimestamp(
                        4, Timestamp.from(request.timeIn().toInstant()));
                    insertStatement.setTimestamp(
                        5, Timestamp.from(request.expectedTimeOut().toInstant()));

                    insertStatement.executeUpdate();
                }

                try (PreparedStatement updateStatement =
                        connection.prepareStatement(updateSQL)) {

                    updateStatement.setString(1, computerId);
                    updateStatement.executeUpdate();
                }

                connection.commit();

                return "Booking successful for " + computerId;

            } catch (Exception e) {

                connection.rollback();

                if (e instanceof ResponseStatusException rse) {
                    throw rse;
                }

                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (ResponseStatusException e) {

            throw e;

        } catch (Exception e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Booking failed. Please try again.",
                e
            );
        }
    }
}
