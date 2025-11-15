package nst.siddhi.angelone.controller;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.domain.sql.TradeOrder;
import nst.siddhi.angelone.domain.sql.TradePosition;
import nst.siddhi.angelone.dto.StrikeOptionDTO;
import nst.siddhi.angelone.dto.TradeRequestDTO;
import nst.siddhi.angelone.repository.TradeOrderRepository;
import nst.siddhi.angelone.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trade")
@Slf4j
public class TradeController {

    private final AngelOneAuthService authService;
    private final MasterDataService masterDataService;
    private final NiftyOptionsService niftyOptionsService;
    private final PositionService positionService;
    private final TradeOrderRepository orderRepository;
    private final StrikeSelectionService strikeSelectionService;
    private final BrokerSyncService brokerSyncService;
    private final TradingViewService tradingViewService;
    private final ProfileService profileService;
    private final TokenManagerService tokenManager;

    public TradeController(AngelOneAuthService authService,
                           MasterDataService masterDataService,
                           NiftyOptionsService niftyOptionsService,
                           PositionService positionService,
                           TradeOrderRepository orderRepository,
                           StrikeSelectionService strikeSelectionService,
                           BrokerSyncService brokerSyncService,
                           TradingViewService tradingViewService,
                           ProfileService profileService,
                           TokenManagerService tokenManager) {
        this.authService = authService;
        this.masterDataService = masterDataService;
        this.niftyOptionsService = niftyOptionsService;
        this.positionService = positionService;
        this.orderRepository = orderRepository;
        this.strikeSelectionService = strikeSelectionService;
        this.brokerSyncService = brokerSyncService;
        this.tradingViewService = tradingViewService;
        this.profileService = profileService;
        this.tokenManager = tokenManager;
    }

    /**
     * Trading Dashboard Page
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            // Ensure logged in
            if (!authService.isLoggedIn()) {
                authService.login();
            }

            model.addAttribute("loggedIn", authService.isLoggedIn());
            return "trade-dashboard";

        } catch (Exception e) {
            log.error("Error loading dashboard", e);
            model.addAttribute("error", "Failed to load dashboard");
            return "error";
        }
    }

    /**
     * Get ATM strikes automatically
     */
    @GetMapping("/api/get-atm-strikes")
    @ResponseBody
    public ResponseEntity<HashMap<String, ArrayList<Integer>>> getATMStrikes() {
        try {
            HashMap<String, ArrayList<Integer>> strikes = strikeSelectionService.getATMStrikes();
            return ResponseEntity.ok(strikes);
        } catch (Exception e) {
            log.error("Error getting ATM strikes", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get strike options with LTP
     */
    @PostMapping("/api/strikes")
    @ResponseBody
    public ResponseEntity<Map<String, List<StrikeOptionDTO>>> getStrikes(
            @RequestBody HashMap<String, ArrayList<Integer>> niftyStrikes) {
        try {
            HashMap<String, List<StrikeOptionDTO>> strikes =
                    niftyOptionsService.getStrikeOptions(niftyStrikes);
            return ResponseEntity.ok(strikes);
        } catch (Exception e) {
            log.error("Error fetching strikes", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Place trade order
     */
    @PostMapping("/api/place-order")
    @ResponseBody
    public ResponseEntity<Map<String, String>> placeOrder(
            @RequestBody TradeRequestDTO request) {
        try {
            log.info("Received trade request: {}", request);

            String orderId = niftyOptionsService.executeTrade(
                    request.getStrike(),
                    request.getOptionType(),
                    request.getTransactionType(),
                    request.getOrderType(),
                    request.getLimitPrice(),
                    request.getQuantity(),
                    request.getLtp()
            );

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("orderId", orderId);
            response.put("message", "Order placed successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error placing order", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Positions Page
     */
    @GetMapping("/positions")
    public String positions(Model model) {
        try {
            List<TradePosition> positions = positionService.syncPositions();
            model.addAttribute("positions", positions);
            return "positions";
        } catch (Exception e) {
            log.error("Error loading positions", e);
            model.addAttribute("error", "Failed to load positions");
            return "error";
        }
    }

    /**
     * Get positions API
     */
    @GetMapping("/api/positions")
    @ResponseBody
    public ResponseEntity<List<TradePosition>> getPositions() {
        try {
            List<TradePosition> positions = positionService.syncPositions();
            return ResponseEntity.ok(positions);
        } catch (Exception e) {
            log.error("Error fetching positions", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Exit position
     */
    @PostMapping("/api/exit-position")
    @ResponseBody
    public ResponseEntity<Map<String, String>> exitPosition(
            @RequestParam String tradingSymbol,
            @RequestParam String orderType,
            @RequestParam(required = false) String limitPrice,
            @RequestParam Integer quantity) {
        try {
            String orderId = niftyOptionsService.exitPosition(
                    tradingSymbol,
                    orderType,
                    limitPrice != null ? new java.math.BigDecimal(limitPrice) : null,
                    quantity
            );

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("orderId", orderId);
            response.put("message", "Exit order placed successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error exiting position", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Order Book Page
     */
    @GetMapping("/orderbook")
    public String orderbook(Model model) {
        try {
            List<TradeOrder> orders = orderRepository.findAllByOrderByOrderTimeDesc();
            model.addAttribute("orders", orders);
            return "orderbook";
        } catch (Exception e) {
            log.error("Error loading orderbook", e);
            model.addAttribute("error", "Failed to load orders");
            return "error";
        }
    }

    /**
     * Sync orders from broker
     */
    @PostMapping("/api/sync-orders")
    @ResponseBody
    public ResponseEntity<Map<String, String>> syncOrders() {
        try {
            brokerSyncService.syncOrdersFromBroker();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Orders synced successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error syncing orders", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Get open orders
     */
    @GetMapping("/api/open-orders")
    @ResponseBody
    public ResponseEntity<List<TradeOrder>> getOpenOrders() {
        try {
            List<TradeOrder> openOrders = tradingViewService.getOpenOrders();
            return ResponseEntity.ok(openOrders);
        } catch (Exception e) {
            log.error("Error fetching open orders", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get order history
     */
    @GetMapping("/api/order-history")
    @ResponseBody
    public ResponseEntity<List<TradeOrder>> getOrderHistory() {
        try {
            List<TradeOrder> history = tradingViewService.getOrderHistory();
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            log.error("Error fetching order history", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get positions with P&L
     */
    @GetMapping("/api/positions-with-pnl")
    @ResponseBody
    public ResponseEntity<List<TradingViewService.PositionWithPnL>> getPositionsWithPnL() {
        try {
            List<TradingViewService.PositionWithPnL> positions = tradingViewService.getPositions();
            return ResponseEntity.ok(positions);
        } catch (Exception e) {
            log.error("Error fetching positions with P&L", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get P&L summary
     */
    @GetMapping("/api/pnl-summary")
    @ResponseBody
    public ResponseEntity<TradingViewService.PnLSummary> getPnLSummary() {
        try {
            TradingViewService.PnLSummary summary = tradingViewService.getPnLSummary();
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            log.error("Error fetching P&L summary", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get profile with funds
     */
    @GetMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<ProfileService.ProfileWithFunds> getProfile() {
        try {
            ProfileService.ProfileWithFunds profile = profileService.getProfile();
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            log.error("Error fetching profile", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Logout from broker
     */
    @PostMapping("/api/logout")
    @ResponseBody
    public ResponseEntity<Map<String, String>> logout() {
        try {
            tokenManager.logout();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Logout successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error during logout", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Login to AngelOne
     */
    @PostMapping("/api/login")
    @ResponseBody
    public ResponseEntity<Map<String, String>> login() {
        try {
            boolean success = authService.login();
            Map<String, String> response = new HashMap<>();

            if (success) {
                response.put("status", "success");
                response.put("message", "Logged in successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "Login failed");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Get master data status
     */
    @GetMapping("/api/master-data-status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getMasterDataStatus() {
        try {
            long totalContracts = masterDataService.getMasterDataCount();
            boolean hasNiftyData = masterDataService.hasMasterData("NIFTY");

            Map<String, Object> status = new HashMap<>();
            status.put("dataExists", totalContracts > 0);
            status.put("totalContracts", totalContracts);
            status.put("hasNiftyData", hasNiftyData);

            if (totalContracts > 0) {
                status.put("message", "Master data available: " + totalContracts + " contracts");
            } else {
                status.put("message", "Master data not found. Please download.");
            }

            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("Error checking master data status", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Download master data
     */
    @PostMapping("/api/download-master-data")
    @ResponseBody
    public ResponseEntity<Map<String, String>> downloadMasterData() {
        try {
            masterDataService.downloadAndParseMasterData();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Master data downloaded successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}