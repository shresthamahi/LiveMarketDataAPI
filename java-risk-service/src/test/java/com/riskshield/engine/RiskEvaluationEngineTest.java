package com.riskshield.engine;

import com.riskshield.event.RiskBreachEvent;
import com.riskshield.model.MarketQuote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RiskEvaluationEngineTest {

    private RiskEvaluationEngine riskEvaluationEngine;


    @BeforeEach
    void setUp()
    {
        riskEvaluationEngine=new RiskEvaluationEngine();
    }

    @Test
    void shouldTriggerVarBreach_droplimitexceed(){
        MarketQuote quote=new MarketQuote("AAPL", 97.00, 100.00,100.50, 96.80 );

        Optional<RiskBreachEvent> result = riskEvaluationEngine.evaluate(quote);

        assertTrue(result.isPresent(),"Expected Var Breach Event to be created!");
        RiskBreachEvent event = result.get();
        assertEquals("AAPL", event.symbol());
        assertEquals(-3.00, event.percentChange(),0.01);
        assertEquals(3000.00, event.estimateVarImpact(),0.01);
        assertTrue(event.breachReason().contains("Var Limit Breached"));

        System.out.println(" Unit Test Output event"+ event);

    }

    @Test
    void shouldReturnEmpty_noFluctionsMarket()
    {
        MarketQuote normalquote=new MarketQuote("AAPL", 100.01, 100.00,100.20, 99.10 );
        Optional<RiskBreachEvent> result = riskEvaluationEngine.evaluate(normalquote);
        result.ifPresent(System.out::println);
        assertTrue(result.isEmpty(),"No breach expected for 0.5 percent change");
    }
}
