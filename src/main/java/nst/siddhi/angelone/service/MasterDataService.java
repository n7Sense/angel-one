package nst.siddhi.angelone.service;


import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import nst.siddhi.angelone.config.AngelOneProperties;
import nst.siddhi.angelone.domain.sql.MasterContract;
import nst.siddhi.angelone.init.InitOptionChain;
import nst.siddhi.angelone.repository.MasterContractRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class MasterDataService {

    private final WebClient masterDataWebClient;
    private final AngelOneProperties properties;
    private final MasterContractRepository masterContractRepository;
    private final InitOptionChain initOptionChain;
    private final ObjectMapper objectMapper;
    private final JsonFactory jsonFactory;

    public MasterDataService(@Qualifier("masterDataWebClient") WebClient masterDataWebClient,
                             AngelOneProperties properties,
                             MasterContractRepository masterContractRepository,
                             InitOptionChain initOptionChain) {
        this.masterDataWebClient = masterDataWebClient;
        this.properties = properties;
        this.masterContractRepository = masterContractRepository;
        this.initOptionChain = initOptionChain;
        this.objectMapper = new ObjectMapper();
        this.jsonFactory = new JsonFactory();
    }

    /**
     * Refresh master data if expiry has changed in filterMaster
     * This method compares DB expiry with filterMaster expiry and re-downloads if different
     */
    @Transactional
    public void refreshMasterDataIfExpiryChanged(Map<String, String> filterMaster) {
        try {
            log.info("========================================");
            log.info("Checking for expiry changes in Master Data");
            log.info("========================================");

            if (filterMaster == null || filterMaster.isEmpty()) {
                log.warn("FilterMaster is empty. Skipping refresh check.");
                return;
            }

            // Get distinct name-expiry pairs from database
            List<Object[]> dbNameExpiries = masterContractRepository.findDistinctNameExpiry();

            Map<String, String> dbExpiryMap = new HashMap<>();
            for (Object[] row : dbNameExpiries) {
                String name = (String) row[0];
                String expiry = (String) row[1];
                dbExpiryMap.put(name, expiry);
            }

            log.info("Found {} unique symbols in database", dbExpiryMap.size());
            log.info("Found {} symbols in filterMaster", filterMaster.size());

            List<String> symbolsToRefresh = new ArrayList<>();

            // Check each symbol in filterMaster
            for (Map.Entry<String, String> entry : filterMaster.entrySet()) {
                String symbolName = entry.getKey();
                String newExpiry = entry.getValue();

                if (newExpiry == null || newExpiry.trim().isEmpty()) {
                    log.debug("Skipping {} - no expiry specified in filter", symbolName);
                    continue;
                }

                // Check if symbol exists in DB
                if (!dbExpiryMap.containsKey(symbolName)) {
                    log.info("Symbol {} not found in DB. Will fetch fresh data.", symbolName);
                    symbolsToRefresh.add(symbolName);
                    continue;
                }

                String oldExpiry = dbExpiryMap.get(symbolName);

                // Compare expiries
                if (!newExpiry.equalsIgnoreCase(oldExpiry)) {
                    log.info("⚠️ Expiry mismatch for {}: DB={}, Filter={}",
                            symbolName, oldExpiry, newExpiry);
                    symbolsToRefresh.add(symbolName);
                } else {
                    log.debug("✅ Expiry matches for {}: {}", symbolName, oldExpiry);
                }
            }

            if (symbolsToRefresh.isEmpty()) {
                log.info("✅ All expiries are up-to-date. No refresh needed.");
                return;
            }

            log.info("========================================");
            log.info("Symbols to refresh: {}", symbolsToRefresh);
            log.info("========================================");

            // Refresh each symbol
            for (String symbolName : symbolsToRefresh) {
                refreshSymbolData(symbolName, filterMaster.get(symbolName));
            }

            log.info("========================================");
            log.info("✅ Master Data Refresh Complete!");
            log.info("========================================");

        } catch (Exception e) {
            log.error("Error in refreshMasterDataIfExpiryChanged", e);
        }
    }

    /**
     * Refresh data for a specific symbol with new expiry
     */
    @Transactional
    protected void refreshSymbolData(String symbolName, String newExpiry) {
        try {
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("Refreshing data for: {} with expiry: {}", symbolName, newExpiry);

            // Step 1: Delete old records
            long deletedCount = masterContractRepository.deleteByName(symbolName);
            log.info("🗑️  Deleted {} old records for {}", deletedCount, symbolName);

            // Step 2: Fetch fresh data from API
            log.info("📥 Fetching fresh data from Master API...");

            Map<String, String> singleSymbolFilter = new HashMap<>();
            singleSymbolFilter.put(symbolName, newExpiry);

            AtomicInteger savedCount = new AtomicInteger(0);
            AtomicInteger skippedCount = new AtomicInteger(0);

            // Get flux of data buffers (streaming)
            Flux<DataBuffer> dataBufferFlux = masterDataWebClient.get()
                    .uri(properties.getMaster().getData().getUrl())
                    .retrieve()
                    .bodyToFlux(DataBuffer.class);

            // Convert to input stream
            InputStream inputStream = DataBufferUtils.join(dataBufferFlux)
                    .map(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);
                        return bytes;
                    })
                    .map(java.io.ByteArrayInputStream::new)
                    .block();

            if (inputStream == null) {
                log.error("Failed to get input stream from master data URL");
                return;
            }

            JsonParser jsonParser = jsonFactory.createParser(inputStream);

            if (jsonParser.nextToken() != JsonToken.START_ARRAY) {
                throw new IllegalStateException("Expected array start");
            }

            List<MasterContract> batchContracts = new ArrayList<>();
            final int BATCH_SIZE = 500;

            // Process each record
            while (jsonParser.nextToken() == JsonToken.START_OBJECT) {
                try {
                    JsonNode node = objectMapper.readTree(jsonParser);

                    String name = getTextSafely(node, "name");
                    String expiry = getTextSafely(node, "expiry");

                    // Only process records matching this symbol and expiry
                    if (shouldProcessRecord(name, expiry, singleSymbolFilter)) {
                        MasterContract contract = parseMasterContract(node);
                        batchContracts.add(contract);

                        if (batchContracts.size() >= BATCH_SIZE) {
                            masterContractRepository.saveAll(batchContracts);
                            savedCount.addAndGet(batchContracts.size());
                            batchContracts.clear();
                        }
                    } else {
                        skippedCount.incrementAndGet();
                    }

                } catch (Exception e) {
                    skippedCount.incrementAndGet();
                }
            }

            // Save remaining batch
            if (!batchContracts.isEmpty()) {
                masterContractRepository.saveAll(batchContracts);
                savedCount.addAndGet(batchContracts.size());
            }

            jsonParser.close();
            inputStream.close();

            log.info("✅ Saved {} new records for {}", savedCount.get(), symbolName);
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        } catch (Exception e) {
            log.error("❌ Failed to refresh data for {}", symbolName, e);
        }
    }

    /**
     * Get count of master contracts in database
     */
    public long getMasterDataCount() {
        return masterContractRepository.count();
    }

    /**
     * Check if master data exists for a symbol
     */
    public boolean hasMasterData(String symbol) {
        List<MasterContract> contracts = masterContractRepository
                .findBySymbolAndInstrumentType(symbol, "OPTIDX");
        return !contracts.isEmpty();
    }

    /**
     * Download and parse master data from AngelOne using STREAMING approach
     * Uses filterMaster from InitOptionChain
     */
    @Transactional
    public void downloadAndParseMasterData() {
        try {
            log.info("========================================");
            log.info("Starting Master Data Download (STREAMING MODE)");
            log.info("URL: {}", properties.getMaster().getData().getUrl());
            log.info("========================================");

            // Get filter from InitOptionChain
            Map<String, String> filterMaster = initOptionChain.filterMaster;

            if (filterMaster.isEmpty()) {
                log.warn("⚠️ FilterMaster is empty! InitOptionChain may not be initialized yet.");
                log.info("Initializing InitOptionChain...");
                initOptionChain.init();
                filterMaster = initOptionChain.filterMaster;
            }

            log.info("Filter symbols: {}", filterMaster.keySet());
            log.info("Filter details:");
            filterMaster.forEach((name, expiry) ->
                    log.info("  {} → expiry: {}", name, expiry.isEmpty() ? "ANY" : expiry)
            );

            AtomicInteger totalProcessed = new AtomicInteger(0);
            AtomicInteger totalSaved = new AtomicInteger(0);
            AtomicInteger totalUpdated = new AtomicInteger(0);
            AtomicInteger totalSkipped = new AtomicInteger(0);

            List<MasterContract> batchContracts = new ArrayList<>();
            final int BATCH_SIZE = 500;

            // Get flux of data buffers (streaming)
            Flux<DataBuffer> dataBufferFlux = masterDataWebClient.get()
                    .uri(properties.getMaster().getData().getUrl())
                    .retrieve()
                    .bodyToFlux(DataBuffer.class);

            // Convert flux to input stream
            InputStream inputStream = DataBufferUtils.join(dataBufferFlux)
                    .map(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);
                        return bytes;
                    })
                    .map(java.io.ByteArrayInputStream::new)
                    .block();

            if (inputStream == null) {
                log.error("Failed to get input stream from master data URL");
                return;
            }

            log.info("✅ Connected to master data stream. Starting to parse...");

            // Parse JSON using streaming parser
            JsonParser jsonParser = jsonFactory.createParser(inputStream);

            // Expect array start
            if (jsonParser.nextToken() != JsonToken.START_ARRAY) {
                throw new IllegalStateException("Expected array start");
            }

            // Process each object in the array
            while (jsonParser.nextToken() == JsonToken.START_OBJECT) {
                totalProcessed.incrementAndGet();

                try {
                    // Read the current object
                    JsonNode node = objectMapper.readTree(jsonParser);

                    // Check if this record matches our filter
                    String name = getTextSafely(node, "name");
                    String expiry = getTextSafely(node, "expiry");

                    if (shouldProcessRecord(name, expiry, filterMaster)) {
                        MasterContract contract = parseMasterContract(node);

                        // Check if contract already exists by token
                        Optional<MasterContract> existing = masterContractRepository.findByToken(contract.getToken());

                        if (existing.isPresent()) {
                            // Update existing record
                            MasterContract existingContract = existing.get();
                            updateContract(existingContract, contract);
                            masterContractRepository.save(existingContract);
                            totalUpdated.incrementAndGet();
                        } else {
                            // Add to batch for insert
                            batchContracts.add(contract);
                        }

                        // Batch save
                        if (batchContracts.size() >= BATCH_SIZE) {
                            masterContractRepository.saveAll(batchContracts);
                            totalSaved.addAndGet(batchContracts.size());
                            batchContracts.clear();

                            if (totalProcessed.get() % 10000 == 0) {
                                log.info("Progress: Processed={}, Saved={}, Updated={}, Skipped={}",
                                        totalProcessed.get(), totalSaved.get(), totalUpdated.get(), totalSkipped.get());
                            }
                        }
                    } else {
                        totalSkipped.incrementAndGet();
                    }

                } catch (Exception e) {
                    if (totalProcessed.get() % 10000 == 0) {
                        log.warn("Failed to parse contract at index {}: {}", totalProcessed.get(), e.getMessage());
                    }
                    totalSkipped.incrementAndGet();
                }
            }

            // Save remaining batch
            if (!batchContracts.isEmpty()) {
                masterContractRepository.saveAll(batchContracts);
                totalSaved.addAndGet(batchContracts.size());
            }

            jsonParser.close();
            inputStream.close();

            log.info("========================================");
            log.info("✅ Master Data Download Complete!");
            log.info("Total records processed: {}", totalProcessed.get());
            log.info("New contracts saved: {}", totalSaved.get());
            log.info("Existing contracts updated: {}", totalUpdated.get());
            log.info("Records skipped: {}", totalSkipped.get());
            log.info("========================================");

            // Log breakdown by symbol
            logSymbolBreakdown();

        } catch (Exception e) {
            log.error("Failed to download/parse master data", e);
            throw new RuntimeException("Master data download failed: " + e.getMessage(), e);
        }
    }

    /**
     * Check if record should be processed based on filterMaster from InitOptionChain
     */
    private boolean shouldProcessRecord(String name, String expiry, Map<String, String> filterMaster) {
        // Name must be in filter
        if (name == null || !filterMaster.containsKey(name)) {
            return false;
        }

        // Expiry must not be null or empty
        if (expiry == null || expiry.trim().isEmpty() || expiry.equalsIgnoreCase("null")) {
            return false;
        }

        // Get expected expiry from filter
        String filterExpiry = filterMaster.get(name);

        // If filter has empty expiry, accept any expiry
        if (filterExpiry == null || filterExpiry.trim().isEmpty()) {
            return true;
        }

        // Otherwise, expiry must match exactly
        return expiry.equalsIgnoreCase(filterExpiry);
    }

    /**
     * Update existing contract with new data
     */
    private void updateContract(MasterContract existing, MasterContract newData) {
        existing.setSymbol(newData.getSymbol());
        existing.setTradingSymbol(newData.getTradingSymbol());
        existing.setName(newData.getName());
        existing.setExpiry(newData.getExpiry());
        existing.setStrike(newData.getStrike());
        existing.setLotSize(newData.getLotSize());
        existing.setInstrumentType(newData.getInstrumentType());
        existing.setExchange(newData.getExchange());
        existing.setTickSize(newData.getTickSize());
        existing.setOptionType(newData.getOptionType());
    }

    /**
     * Log breakdown of saved contracts by symbol
     */
    private void logSymbolBreakdown() {
        try {
            Map<String, String> filterMaster = initOptionChain.filterMaster;
            log.info("Symbol breakdown:");

            for (String symbolName : filterMaster.keySet()) {
                long count = masterContractRepository.countByName(symbolName);
                if (count > 0) {
                    log.info("  {} → {} contracts", symbolName, count);
                }
            }
        } catch (Exception e) {
            log.warn("Could not generate symbol breakdown: {}", e.getMessage());
        }
    }

    /**
     * Parse single master contract from JSON
     * Using the exact field names from AngelOne API
     */
    private MasterContract parseMasterContract(JsonNode node) {
        MasterContract contract = new MasterContract();

        // Required fields - using actual API field names
        String token = getTextSafely(node, "token");
        String symbol = getTextSafely(node, "symbol");  // This is the trading symbol
        String name = getTextSafely(node, "name");      // This is the base symbol
        String instrumentType = getTextSafely(node, "instrumenttype");
        String exchange = getTextSafely(node, "exch_seg");

        // Skip if required fields are missing
        if (token == null || symbol == null || name == null ||
                instrumentType == null || exchange == null) {
            throw new IllegalArgumentException("Required field is missing");
        }

        contract.setToken(token);
        contract.setSymbol(symbol);          // Full trading symbol
        contract.setTradingSymbol(symbol);   // Same as symbol
        contract.setName(name);              // Base symbol (NIFTY, BANKNIFTY, etc.)
        contract.setInstrumentType(instrumentType);
        contract.setExchange(exchange);

        // Parse expiry - keep as String format "06NOV2024"
        String expiryStr = getTextSafely(node, "expiry");
        if (expiryStr != null && !expiryStr.isEmpty() && !expiryStr.equalsIgnoreCase("null")) {
            contract.setExpiry(expiryStr.toUpperCase());  // Store as "06NOV2024"
        }

        // Parse strike - format: "4600000.000000" (need to divide by 100)
        String strikeStr = getTextSafely(node, "strike");
        if (strikeStr != null && !strikeStr.isEmpty() && !strikeStr.equals("-1")) {
            try {
                // Convert "4600000.000000" to 46000.00
                contract.setStrike(new BigDecimal(strikeStr).divide(new BigDecimal("100")));
            } catch (Exception e) {
                log.debug("Invalid strike: {}", strikeStr);
            }
        }

        // Parse lot size
        String lotSizeStr = getTextSafely(node, "lotsize");
        if (lotSizeStr != null && !lotSizeStr.isEmpty()) {
            try {
                contract.setLotSize(new BigDecimal(lotSizeStr));
            } catch (Exception e) {
                contract.setLotSize(BigDecimal.ONE);
            }
        } else {
            contract.setLotSize(BigDecimal.ONE);
        }

        // Parse tick size - format: "5.000000" (need to divide by 100)
        String tickSizeStr = getTextSafely(node, "tick_size");
        if (tickSizeStr != null && !tickSizeStr.isEmpty()) {
            try {
                contract.setTickSize(new BigDecimal(tickSizeStr).divide(new BigDecimal("100")));
            } catch (Exception e) {
                contract.setTickSize(new BigDecimal("0.05"));
            }
        } else {
            contract.setTickSize(new BigDecimal("0.05"));
        }

        // Determine option type from symbol (CE, PE)
        // Example: BANKNIFTY25NOV2546000PE → PE
        String tradingSym = contract.getSymbol();
        if (tradingSym != null) {
            if (tradingSym.endsWith("CE")) {
                contract.setOptionType("CE");
            } else if (tradingSym.endsWith("PE")) {
                contract.setOptionType("PE");
            } else {
                contract.setOptionType("XX");
            }
        } else {
            contract.setOptionType("XX");
        }

        return contract;
    }

    /**
     * Safely get text value from JSON node
     */
    private String getTextSafely(JsonNode parent, String fieldName) {
        JsonNode field = parent.get(fieldName);
        if (field == null || field.isNull()) {
            return null;
        }
        return field.asText();
    }

    /**
     * Get contract by trading symbol
     */
    public MasterContract getContractByTradingSymbol(String tradingSymbol) {
        return masterContractRepository.findByTradingSymbol(tradingSymbol)
                .orElse(null);
    }

    /**
     * Get contract by token
     */
    public MasterContract getContractByToken(String token) {
        return masterContractRepository.findByToken(token)
                .orElse(null);
    }

    /**
     * Find option contract by strike and type
     */
    public MasterContract findNiftyOption(String name, Integer strike,
                                          String optionType, String expiry) {
        String cepe = optionType.equalsIgnoreCase("CALL") ? "CE" : "PE";
        return masterContractRepository.findNiftyOption(
                name,
                new BigDecimal(strike),
                cepe,
                expiry
        ).orElse(null);
    }

    /**
     * Get nearest expiry date for a symbol
     */
    public String getNearestExpiry(String name) {
        List<String> expiries = masterContractRepository.findUpcomingExpiries(name);
        return expiries.isEmpty() ? null : expiries.get(0);
    }
}
