package dao.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Credential {
    private int userId;
    private String username;
    private String password;
    private int patientId;
    private int doctorId;
}
