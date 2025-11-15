package nst.siddhi.angelone.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Login Request
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    private String clientcode;
    private String password;
    private String totp;
}