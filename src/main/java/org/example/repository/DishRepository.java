package org.example.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.example.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface DishRepository extends JpaRepository<Dish,Long> {
    /***
     * 防超賣第二層防線，資料庫層原子扣減。只有available_stock >= qty時才會成功(受影響列數=1)
     * 受影響列數為0代表庫存不足，服務層需退回Redis計數。
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Dish d SET d.availableStock = d.availableStock - :qty " +
            "WHERE d.id = :dishId AND d.availableStock >= :qty")
    int deductStock(@Param("dishId") Long dishId, @Param("qty") int qty);

    /***
     * 重設庫存(壓測前使用)
     */
    @Modifying
    @Query("UPDATE Dish d SET d.availableStock = :stock,d.totalStock= :stock " +
    "WHERE d.id = :dishId")
    int resetStock(@Param("dishId")Long dishId,@Param("stock")int stock);


}
