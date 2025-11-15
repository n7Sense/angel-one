package nst.siddhi.angelone;

import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.init.InitOptionChain;
import nst.siddhi.angelone.service.AngelOneAuthService;
import nst.siddhi.angelone.service.MasterDataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Map;

@SpringBootApplication
@EnableScheduling
@Slf4j
@EnableAsync
public class AngelOneApplication {

    public static void main(String[] args) {
        SpringApplication.run(AngelOneApplication.class, args);
    }

    /**
     * Initialize application on startup
     */
    @Bean
    public CommandLineRunner init(AngelOneAuthService authService,
                                  MasterDataService masterDataService,
                                  InitOptionChain initOptionChain) {
        return args -> {
            log.info("========================================");
            log.info("  Siddhi Trading Platform Starting...  ");
            log.info("========================================");

            try {
                // Step 1: Login to AngelOne
                log.info("Step 1: Logging into AngelOne...");
                boolean loginSuccess = authService.login();

                if (loginSuccess) {
                    log.info("✅ Successfully logged into AngelOne");

                    // Step 2: Initialize Option Chain (populates filterMaster)
                    log.info("Step 2: Initializing Option Chain and FilterMaster...");
                    // Note: InitOptionChain.init() runs automatically via @PostConstruct
                    // We just need to ensure filterMaster is populated

                    // Wait a moment for InitOptionChain to complete
                    Thread.sleep(2000);

                    Map<String, String> filterMaster = initOptionChain.filterMaster;

                    filterMaster = initOptionChain.filterMaster;
                    /*if (filterMaster.isEmpty()) {
                        log.warn("FilterMaster is empty after InitOptionChain! Manually initializing...");
                        initOptionChain.init();
                        filterMaster = initOptionChain.filterMaster;
                    }*/

                    log.info("✅ FilterMaster initialized with {} symbols", filterMaster.size());

                    // Step 3: Check and refresh master data if expiry changed
                    log.info("Step 3: Checking master data expiry...");
                    masterDataService.refreshMasterDataIfExpiryChanged(filterMaster);

                    // Step 4: Check if master data exists, download if needed
                    log.info("Step 4: Verifying master data...");
                    long contractCount = masterDataService.getMasterDataCount();

                    if (contractCount == 0) {
                        log.warn("⚠️ Master data not found in database!");
                        log.info("📥 Auto-downloading master data (first time - takes 2-3 minutes)...");
                        masterDataService.downloadAndParseMasterData();
                        log.info("✅ Master data downloaded successfully");
                    } else {
                        log.info("✅ Master data already exists: {} contracts", contractCount);
                    }

                } else {
                    log.error("❌ Failed to login to AngelOne. Check credentials.");
                }

            } catch (Exception e) {
                log.error("❌ Initialization failed", e);
            }

            log.info("========================================");
            log.info("  Application Started Successfully!    ");
            log.info("  Access Dashboard: http://localhost:8085/trade/dashboard");
            log.info("========================================");
        };
    }
}