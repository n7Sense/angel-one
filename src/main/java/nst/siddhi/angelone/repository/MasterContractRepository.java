package nst.siddhi.angelone.repository;

import nst.siddhi.angelone.domain.sql.MasterContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Repository
public interface MasterContractRepository extends JpaRepository<MasterContract, Long> {

    Optional<MasterContract> findByToken(String token);

    Optional<MasterContract> findByTradingSymbol(String tradingSymbol);

    List<MasterContract> findBySymbolAndInstrumentType(String symbol, String instrumentType);

    long countByName(String name);

    @Modifying
    @Transactional
    @Query("DELETE FROM MasterContract m WHERE m.name = :name")
    long deleteByName(String name);

    @Query("SELECT DISTINCT m.name, m.expiry FROM MasterContract m WHERE m.expiry IS NOT NULL")
    List<Object[]> findDistinctNameExpiry();

    @Query("SELECT m FROM MasterContract m WHERE m.name = :name " +
            "AND m.strike = :strike AND m.optionType = :optionType " +
            "AND m.expiry = :expiry AND m.exchange = 'NFO'")
    Optional<MasterContract> findNiftyOption(String name, BigDecimal strike,
                                             String optionType, String expiry);

    @Query("SELECT DISTINCT m.expiry FROM MasterContract m " +
            "WHERE m.name = :name AND m.instrumentType = 'OPTIDX' " +
            "AND m.expiry IS NOT NULL " +
            "ORDER BY m.expiry ASC")
    List<String> findUpcomingExpiries(String name);
}
