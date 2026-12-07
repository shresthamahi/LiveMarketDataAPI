package com.riskshield.scheduler;


import com.riskshield.client.FinnhubClient;
import com.riskshield.engine.RiskEvaluationEngine;
import com.riskshield.producer.RiskEventProducer;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;

import java.util.List;

@Component
public class MarketMonitoringJob {

    private static final Logger logger= LoggerFactory.getLogger(MarketMonitoringJob.class);

    private static final List<String> Watchlist= List.of("AAPL","MSFT","NVDA");

    private final FinnhubClient finnhubClient;
    private final RiskEvaluationEngine riskEvaluationEngine;
    private final RiskEventProducer riskEventProducer;
    public MarketMonitoringJob(FinnhubClient finnhubClient, RiskEvaluationEngine riskEvaluationEngine, RiskEventProducer riskEventProducer) {
        this.finnhubClient = finnhubClient;
        this.riskEvaluationEngine = riskEvaluationEngine;
        this.riskEventProducer = riskEventProducer;
    }

    @Scheduled(fixedRate = 15000)
    public void MonitorMarketRisk()
    {
        logger.info("***Monitoring Market Data for {}***",Watchlist);

        for(String symbol:Watchlist)
        {
            finnhubClient.fetchQuote(symbol).ifPresentOrElse(
                    quote -> riskEvaluationEngine.evaluate(quote).ifPresentOrElse(
                            riskEventProducer::publish,
                            () ->logger.debug("{} within normal risk limits: (Price:${})",symbol,quote.currentPrice())
                    ),
                    () -> logger.warn("Could not retrieve market data for {}",symbol)
            );

        }
    }

}
