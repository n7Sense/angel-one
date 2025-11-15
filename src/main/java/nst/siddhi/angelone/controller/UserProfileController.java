package nst.siddhi.angelone.controller;

import nst.siddhi.angelone.domain.sql.UserProfile;
import nst.siddhi.angelone.service.BalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Controller example
@RestController
@RequestMapping("/api")
public class UserProfileController {

    @Autowired
    private BalanceService balanceService;

    // Endpoint for margin info
    @GetMapping("/balance/margin-info")
    public ResponseEntity<BalanceService.MarginInfo> getMarginInfo() {
        BalanceService.MarginInfo info = balanceService.getMarginInfo();
        return ResponseEntity.ok(info);
    }

    // Endpoint for user profile (you may need to create this)
    @GetMapping("/user/profile")
    public ResponseEntity<UserProfile> getUserProfile() {
        // Fetch user profile from AngelOne API
        // Return user details
        return null;
    }
}