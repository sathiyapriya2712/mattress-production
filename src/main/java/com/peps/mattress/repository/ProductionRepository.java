package com.peps.mattress.repository;

import com.peps.mattress.entity.Production;
import com.peps.mattress.entity.MattressType;
import com.peps.mattress.entity.MattressSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionRepository extends JpaRepository<Production, Long> {

    // Count productions for today
    @Query("SELECT COUNT(p) FROM Production p WHERE DATE(p.productionTime) = CURRENT_DATE")
    Long countTodayProductions();

    // Count by type for today
    @Query("SELECT COUNT(p) FROM Production p WHERE p.type = :type AND DATE(p.productionTime) = CURRENT_DATE")
    Long countByTypeToday(@Param("type") MattressType type);

    // Get recent productions
    List<Production> findTop10ByOrderByProductionTimeDesc();

    // Get size breakdown for today
    @Query("SELECT p.size, p.type, COUNT(p) FROM Production p WHERE DATE(p.productionTime) = CURRENT_DATE GROUP BY p.size, p.type")
    List<Object[]> getSizeBreakdownToday();

    // Get hourly production data
    @Query("SELECT FUNCTION('HOUR', p.productionTime), p.type, COUNT(p) " +
            "FROM Production p WHERE DATE(p.productionTime) = CURRENT_DATE " +
            "AND FUNCTION('HOUR', p.productionTime) BETWEEN 9 AND 20 " +
            "GROUP BY FUNCTION('HOUR', p.productionTime), p.type " +
            "ORDER BY FUNCTION('HOUR', p.productionTime)")
    List<Object[]> getHourlyProduction();

    // Calculate average efficiency
    @Query("SELECT COALESCE(AVG(p.efficiency), 90.0) FROM Production p WHERE DATE(p.productionTime) = CURRENT_DATE")
    Double getAverageEfficiency();
}