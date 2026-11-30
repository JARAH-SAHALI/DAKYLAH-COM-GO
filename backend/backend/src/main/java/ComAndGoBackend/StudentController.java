
package ComAndGoBackend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StudentController {

    private final DataSource dataSource;

    public StudentController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/students")
    public List<Map<String, Object>> getStudentRecords() {

        String sql = """
            SELECT
                id,
                computer_id,
                student_name,
                student_number,
                time_in,
                expected_time_out,
                actual_time_out,
                status,
                created_at
            FROM public.student_usage
            ORDER BY created_at DESC
        """;

        List<Map<String, Object>> records = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Map<String, Object> record = new LinkedHashMap<>();

                record.put("id", result.getObject("id").toString());
                record.put("computerId", result.getString("computer_id"));
                record.put("studentName", result.getString("student_name"));
                record.put("studentNumber", result.getString("student_number"));
                record.put("timeIn", result.getTimestamp("time_in").toString());
                record.put("expectedTimeOut",
                    result.getTimestamp("expected_time_out").toString());

                var actualTimeOut = result.getTimestamp("actual_time_out");

                record.put("actualTimeOut",
                    actualTimeOut == null ? null : actualTimeOut.toString());

                record.put("status", result.getString("status"));
                record.put("createdAt", result.getTimestamp("created_at").toString());

                records.add(record);
            }

            return records;

        } catch (SQLException e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unable to retrieve student records.",
                e
            );
        }
    }
}
