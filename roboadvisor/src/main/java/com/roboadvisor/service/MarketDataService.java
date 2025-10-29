// service/MarketDataService.java
package com.roboadvisor.service;

import com.roboadvisor.entity.MarketData;
import com.roboadvisor.repository.MarketDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class MarketDataService {
    private final MarketDataRepository marketDataRepository;
    private final Random random = new Random();

    public Optional<MarketData> getMarketData(String symbol) {
        return marketDataRepository.findBySymbol(symbol);
    }

    public List<MarketData> getMarketData(List<String> symbols) {
        return marketDataRepository.findBySymbolIn(symbols);
    }

    public Optional<BigDecimal> getCurrentPrice(String symbol) {
        return marketDataRepository.findBySymbol(symbol)
                .map(MarketData::getCurrentPrice);
    }

    public String getAssetName(String symbol) {
        return marketDataRepository.findBySymbol(symbol)
                .map(MarketData::getName)
                .orElse(symbol);
    }

    @Scheduled(fixedRate = 30000) // Update every 30 seconds
    public void updateMarketData() {
        log.debug("Updating market data...");

        List<MarketData> allMarketData = marketDataRepository.findAll();

        for (MarketData data : allMarketData) {
            // Simulate price changes
            BigDecimal changePercent = BigDecimal.valueOf((random.nextDouble() - 0.5) * 2.0); // -1% to +1%
            BigDecimal change = data.getCurrentPrice().multiply(changePercent)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

            BigDecimal newPrice = data.getCurrentPrice().add(change);

            // Update market data
            data.setCurrentPrice(newPrice);
            data.setDailyChange(change);
            data.setDailyChangePercent(changePercent);
            data.setLastUpdated(LocalDateTime.now());

            // Update high/low if needed
            if (newPrice.compareTo(data.getHighPrice()) > 0) {
                data.setHighPrice(newPrice);
            }
            if (newPrice.compareTo(data.getLowPrice()) < 0) {
                data.setLowPrice(newPrice);
            }
        }

        marketDataRepository.saveAll(allMarketData);
        log.debug("Market data updated for {} symbols", allMarketData.size());
    }

    public void initializeSampleData() {
        if (marketDataRepository.count() == 0) {
            List<MarketData> sampleData = List.of(
                    createMarketData("AAPL", "Apple Inc.", "STOCK", "Technology", new BigDecimal("150.00")),
                    createMarketData("MSFT", "Microsoft Corporation", "STOCK", "Technology", new BigDecimal("330.00")),
                    createMarketData("GOOGL", "Alphabet Inc.", "STOCK", "Technology", new BigDecimal("135.00")),
                    createMarketData("AMZN", "Amazon.com Inc.", "STOCK", "Consumer Cyclical", new BigDecimal("145.00")),
                    createMarketData("TSLA", "Tesla Inc.", "STOCK", "Automotive", new BigDecimal("240.00")),
                    createMarketData("VOO", "Vanguard S&P 500 ETF", "ETF", "Index", new BigDecimal("385.00")),
                    createMarketData("BND", "Vanguard Total Bond Market ETF", "ETF", "Bond", new BigDecimal("72.00"))
            );

            marketDataRepository.saveAll(sampleData);
            log.info("Initialized sample market data");
        }
    }

    private MarketData createMarketData(String symbol, String name, String assetClass,
                                        String sector, BigDecimal price) {
        MarketData data = new MarketData();
        data.setSymbol(symbol);
        data.setName(name);
        data.setAssetClass(assetClass);
        data.setCurrentPrice(price);
        data.setOpenPrice(price);
        data.setHighPrice(price.multiply(new BigDecimal("1.02")));
        data.setLowPrice(price.multiply(new BigDecimal("0.98")));
        data.setDailyChange(BigDecimal.ZERO);
        data.setDailyChangePercent(BigDecimal.ZERO);
        data.setVolume(BigDecimal.valueOf(1000000));
        data.setFiftyTwoWeekHigh(price.multiply(new BigDecimal("1.15")));
        data.setFiftyTwoWeekLow(price.multiply(new BigDecimal("0.85")));
        data.setLastUpdated(LocalDateTime.now());
        data.setSentiment(MarketData.MarketSentiment.NEUTRAL);

        return data;
    }
}