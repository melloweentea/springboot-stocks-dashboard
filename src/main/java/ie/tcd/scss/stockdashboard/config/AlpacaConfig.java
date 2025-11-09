package ie.tcd.scss.stockdashboard.config;

import okhttp3.OkHttpClient;

import net.jacobpeterson.alpaca.AlpacaAPI;
import net.jacobpeterson.alpaca.model.util.apitype.MarketDataWebsocketSourceType;
import net.jacobpeterson.alpaca.model.util.apitype.TraderAPIEndpointType;
import net.jacobpeterson.alpaca.rest.marketdata.AlpacaMarketDataAPI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlpacaConfig {

    @Value("${alpaca.key-id}")
    private String keyId;

    @Value("${alpaca.secret-key}")
    private String secretKey;

    @Value("${alpaca.mode:paper}")
    private String mode;

    @Bean
    public AlpacaAPI alpacaAPI() {
        TraderAPIEndpointType endpoint = 
            "live".equalsIgnoreCase(mode)
                ? TraderAPIEndpointType.LIVE
                : TraderAPIEndpointType.PAPER;

        return new AlpacaAPI(
                keyId,
                secretKey,
                endpoint,
                MarketDataWebsocketSourceType.IEX 
        );
    }

    @Bean
    public AlpacaMarketDataAPI alpacaMarketDataAPI() {
        // Broker keys not used for now, passing null
        return new AlpacaMarketDataAPI(keyId, secretKey, null, null, new OkHttpClient());
    }
}
