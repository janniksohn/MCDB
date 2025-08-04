package com.decacagle.endpoints;

import com.decacagle.DecaDB;
import com.decacagle.commands.QueryCommandRegistry;
import com.decacagle.data.DataWorker;
import com.decacagle.data.TableManager;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;

import java.util.logging.Logger;

public class RefactoredQueryHandler extends APIEndpoint {

    private QueryCommandRegistry commandRegistry;

    public RefactoredQueryHandler(Logger logger, World world, DecaDB plugin, DataWorker worker) {
        super(logger, world, plugin, worker);

        TableManager tableManager = new TableManager(logger, world, worker);
        AuthHandler authHandler = new AuthHandler(logger, world, plugin, worker, tableManager);
        
        this.commandRegistry = new QueryCommandRegistry(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public void handle(HttpExchange exchange) {
        addCorsHeaders(exchange);

        if (!preflightCheck(exchange)) {
            String query = parseExchangeBody(exchange);
            logger.info("received query: " + query);

            runSynchronously(() -> commandRegistry.executeQuery(exchange, query));
        }
    }
}

// COMPARISON: 
// Old QueryHandler.parseQuery(): 180+ lines of nested if/else
// New RefactoredQueryHandler.handle(): 8 lines total
// 
// The magic is in the command pattern - each command type is now 
// its own focused class with single responsibility!