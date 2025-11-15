package nst.siddhi.angelone.repository;


import nst.siddhi.angelone.domain.sql.TradeOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long> {

    Optional<TradeOrder> findByOrderId(String orderId);

    List<TradeOrder> findByStatusOrderByOrderTimeDesc(String status);

    List<TradeOrder> findByStatus(String status);

    List<TradeOrder> findAllByOrderByOrderTimeDesc();

    @Query("SELECT t FROM TradeOrder t WHERE DATE(t.orderTime) = CURRENT_DATE " +
            "ORDER BY t.orderTime DESC")
    List<TradeOrder> findTodayOrders();
}
