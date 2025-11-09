package ie.tcd.scss.stockdashboard.service;

import net.jacobpeterson.alpaca.rest.marketdata.AlpacaMarketDataAPI;
// import net.jacobpeterson.alpaca.model.util.apitype.MarketDataWebsocketSourceType;
// import net.jacobpeterson.alpaca.model.util.apitype.TraderAPIEndpointType;
// import net.jacobpeterson.alpaca.openapi.marketdata.model.CryptoLoc;
// import net.jacobpeterson.alpaca.openapi.marketdata.model.CryptoOrderbook;
// import net.jacobpeterson.alpaca.openapi.marketdata.model.CryptoOrderbookEntry;
// import net.jacobpeterson.alpaca.openapi.marketdata.model.StockLatestBarsResp;
// import net.jacobpeterson.alpaca.openapi.marketdata.model.StockTrade;
// import net.jacobpeterson.alpaca.openapi.marketdata.api.StockApi;
import net.jacobpeterson.alpaca.openapi.marketdata.model.StockFeed;
import net.jacobpeterson.alpaca.openapi.marketdata.model.StockBarsRespSingle;
import net.jacobpeterson.alpaca.openapi.marketdata.model.StockBar;
import net.jacobpeterson.alpaca.openapi.marketdata.model.StockAdjustment;
import net.jacobpeterson.alpaca.openapi.marketdata.model.Sort;

import java.time.OffsetDateTime;
// import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AlpacaMarketService {

    private final AlpacaMarketDataAPI marketDataAPI;

    public AlpacaMarketService(AlpacaMarketDataAPI marketDataAPI) {
        this.marketDataAPI = marketDataAPI;
    }

    /**
     * Fetches *all* historical bars for a stock symbol, from a start date to end date.
     * Automatically handles pagination via page tokens.
     */
    public List<StockBar> getAllHistoricalBars(
            String symbol,
            String timeframe, // e.g., "1Day", "1Min"
            OffsetDateTime start,
            OffsetDateTime end,
            long limitPerPage // typically 1000
    ) throws Exception {

        var stockApi = marketDataAPI.stock();
        String pageToken = null;
        List<StockBar> allBars = new ArrayList<>();

        do {
            StockBarsRespSingle resp = stockApi.stockBarSingle(
                    symbol,
                    timeframe,
                    start,
                    end,
                    limitPerPage,
                    StockAdjustment.SPLIT,
                    null, // asof
                    StockFeed.IEX,
                    null, // currency
                    pageToken,
                    Sort.ASC
            );

            if (resp == null || resp.getBars() == null || resp.getBars().isEmpty()) {
                break;
            }

            allBars.addAll(resp.getBars());
            pageToken = resp.getNextPageToken();

            Thread.sleep(150); // respect rate limits

        } while (pageToken != null && !pageToken.isEmpty());

        return allBars;
    }

}