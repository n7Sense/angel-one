package nst.siddhi.angelone.repository;

import nst.siddhi.angelone.domain.sql.TradePosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TradePositionRepository extends JpaRepository<TradePosition, Long> {

    Optional<TradePosition> findByTradingSymbol(String tradingSymbol);

    List<TradePosition> findByStatus(String status);

    @Query("SELECT t FROM TradePosition t WHERE t.status = 'OPEN' " +
            "ORDER BY t.entryTime DESC")
    List<TradePosition> findOpenPositions();
}
