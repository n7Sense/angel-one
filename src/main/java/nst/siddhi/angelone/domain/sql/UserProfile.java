package nst.siddhi.angelone.domain.sql;

// ============================================
// UserProfile.java - Entity/DTO
// ============================================

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    @JsonProperty("clientcode")
    private String clientCode;

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("mobileno")
    private String mobile;

    @JsonProperty("exchanges")
    private String[] exchanges;

    @JsonProperty("products")
    private String[] products;

    @JsonProperty("lastlogintime")
    private String lastLoginTime;

    @JsonProperty("broker")
    private String broker;

    // Additional fields
    private String dpId;
    private String memberSince;
    private String accountStatus;
    private String panCard;

    // Computed fields
    private LocalDateTime fetchedAt;
}