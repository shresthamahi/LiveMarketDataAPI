package com.riskshield.client;

import com.riskshield.client.FinnhubClient;
import com.riskshield.model.MarketQuote;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

@SpringBootTest //to load api key and base url
public class FinhubClientIntegrationTest {

    @Autowired
    private FinnhubClient finhubClients;

    @Test
    void fetchMarketData(){
        Optional<MarketQuote> quoteOptional=finhubClients.fetchQuote("AAPL");

        assertTrue(quoteOptional.isPresent(),"Expected Finhub to return valid parameter");

        MarketQuote quote=quoteOptional.get();
        assertEquals(quote.symbol(),"AAPL");
        assertTrue(quote.currentPrice()>0,"Current price should be greater than zero" );
        System.out.println("*******WE ARE RECEIVING LIVE MARKET QUOTE********");
    }

}
