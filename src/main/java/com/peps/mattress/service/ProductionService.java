package com.peps.mattress.service;

import com.peps.mattress.entity.Production;
import com.peps.mattress.entity.MattressType;
import com.peps.mattress.entity.MattressSize;
import com.peps.mattress.repository.ProductionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ProductionService {

    @Autowired
    private ProductionRepository productionRepository;

    // Simulate PLC data generation
    @Scheduled(fixedRate = 30000) // Generate data every 30 seconds
    public void simulatePLCData() {
        if (shouldProduce()) {
            MattressType type = randomType();
            MattressSize size = randomSize();
            Double efficiency = 85.0 + ThreadLocalRandom.current().nextDouble(10.0);

            Production production = new Production(type, size, efficiency);
            productionRepository.save(production);

            System.out.println("Simulated production: " + type + " " + size + " mattress");
        }else {
            System.out.println("No production - outside working hours or random chance");
        }
    }

    private boolean shouldProduce() {
        // 70% chance to produce something every 30 seconds during working hours
        //int hour = LocalDateTime.now().getHour();
        return true;
        //hour >= 9 && hour <= 20 && ThreadLocalRandom.current().nextDouble() < 0.7;
    }

    private MattressType randomType() {
        return ThreadLocalRandom.current().nextBoolean() ? MattressType.SPRING : MattressType.HYPNOS;
    }

    private MattressSize randomSize() {
        MattressSize[] sizes = MattressSize.values();
        return sizes[ThreadLocalRandom.current().nextInt(sizes.length)];
    }

    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();

        // Basic counts
        Long totalProduction = productionRepository.countTodayProductions();
        Long springCount = productionRepository.countByTypeToday(MattressType.SPRING);
        Long hypnosCount = productionRepository.countByTypeToday(MattressType.HYPNOS);
        Double efficiency = productionRepository.getAverageEfficiency();

        dashboard.put("totalProduction", totalProduction);
        dashboard.put("springCount", springCount);
        dashboard.put("hypnosCount", hypnosCount);
        dashboard.put("efficiency", efficiency != null ? Math.round(efficiency) : 90);

        // Size breakdown
        Map<String, Map<String, Integer>> sizeBreakdown = new HashMap<>();
        for (MattressSize size : MattressSize.values()) {
            sizeBreakdown.put(size.name().toLowerCase(), new HashMap<>());
        }

        List<Object[]> breakdownData = productionRepository.getSizeBreakdownToday();
        for (Object[] data : breakdownData) {
            MattressSize size = (MattressSize) data[0];
            MattressType type = (MattressType) data[1];
            Long count = (Long) data[2];

            sizeBreakdown.get(size.name().toLowerCase())
                    .put(type.name().toLowerCase(), count.intValue());
        }
        dashboard.put("sizeBreakdown", sizeBreakdown);

        // Recent items
        List<Map<String, Object>> recentItems = new ArrayList<>();
        productionRepository.findTop10ByOrderByProductionTimeDesc().forEach(production -> {
            Map<String, Object> item = new HashMap<>();
            item.put("type", production.getType().name());
            item.put("size", production.getSize().name());
            item.put("time", production.getProductionTime());
            recentItems.add(item);
        });
        dashboard.put("recentItems", recentItems);

        // Hourly data
        Map<String, List<Integer>> hourlyData = new HashMap<>();
        List<Integer> springHourly = new ArrayList<>(Collections.nCopies(12, 0));
        List<Integer> hypnosHourly = new ArrayList<>(Collections.nCopies(12, 0));

        List<Object[]> hourlyProduction = productionRepository.getHourlyProduction();
        for (Object[] data : hourlyProduction) {
            Integer hour = (Integer) data[0];
            MattressType type = (MattressType) data[1];
            Long count = (Long) data[2];

            int index = hour - 9;
            if (index >= 0 && index < 12) {
                if (type == MattressType.SPRING) {
                    springHourly.set(index, count.intValue());
                } else {
                    hypnosHourly.set(index, count.intValue());
                }
            }
        }

        hourlyData.put("spring", springHourly);
        hourlyData.put("hypnos", hypnosHourly);
        dashboard.put("hourlyData", hourlyData);

        return dashboard;
    }
}