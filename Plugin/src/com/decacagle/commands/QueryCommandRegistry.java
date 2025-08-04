package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class QueryCommandRegistry {
    private final List<QueryCommand> commands = new ArrayList<>();
    private final Logger logger;

    public QueryCommandRegistry(Logger logger, World world, DataWorker worker, 
                               TableManager tableManager, AuthHandler authHandler) {
        this.logger = logger;
        
        // Register all command handlers
        commands.add(new SelectCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new InsertCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new UpdateCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new DeleteCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new CreateCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new RawCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new ProtectCommand(logger, world, worker, tableManager, authHandler));
        commands.add(new AuthCommand(logger, world, worker, tableManager, authHandler));
    }

    public void executeQuery(HttpExchange exchange, String query) {
        String[] args = query.split(" ");
        
        if (args.length == 0) {
            respondError(exchange, 400, "Bad Request: Empty query");
            return;
        }

        logger.info("Processing query: " + query);

        for (QueryCommand command : commands) {
            if (command.canHandle(args)) {
                command.execute(exchange, args, query);
                return;
            }
        }

        respondError(exchange, 400, 
            "Bad Request: Unknown command. Supported: SELECT, INSERT, CREATE, UPDATE, DELETE, PROTECT, AUTH, RAW");
    }

    private void respondError(HttpExchange exchange, int statusCode, String message) {
        // Implement common error response logic
        try {
            exchange.sendResponseHeaders(statusCode, message.length());
            exchange.getResponseBody().write(message.getBytes());
            exchange.getResponseBody().close();
        } catch (Exception e) {
            logger.severe("Failed to send error response: " + e.getMessage());
        }
    }
}