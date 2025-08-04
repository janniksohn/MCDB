package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.MethodResponse;
import com.decacagle.data.ProtectionCheckResponse;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class SelectCommand extends QueryCommand {

    public SelectCommand(Logger logger, World world, DataWorker worker, 
                        TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length > 0 && args[0].equalsIgnoreCase("select");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        if (args.length < 4) {
            respond(exchange, 400, "Bad Request: SELECT requires at least 4 arguments");
            return;
        }

        if (!args[2].equalsIgnoreCase("from")) {
            respond(exchange, 400, "Bad Request: Expected FROM after SELECT target");
            return;
        }

        String tableTitle = args[3];

        if (args[1].equalsIgnoreCase("*")) {
            handleSelectAll(exchange, args, tableTitle);
        } else if (isNumeric(args[1])) {
            handleSelectById(exchange, args, tableTitle);
        } else {
            respond(exchange, 400, "Bad Request: SELECT target must be * or numeric ID");
        }
    }

    private void handleSelectAll(HttpExchange exchange, String[] args, String tableTitle) {
        if (args.length >= 6 && args[4].equalsIgnoreCase("where")) {
            handleSelectAllWhere(exchange, args, tableTitle);
        } else {
            // Simple SELECT * FROM table
            MethodResponse response = tableManager.readTable(tableTitle);
            if (response.hasError()) {
                respond(exchange, response.getStatusCode(), response.getStatusMessage());
            } else {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                respond(exchange, response.getStatusCode(), response.getResponse());
            }
        }
    }

    private void handleSelectAllWhere(HttpExchange exchange, String[] args, String tableTitle) {
        String[] condition = args[5].split("=");
        if (condition.length != 2) {
            respond(exchange, 400, "Bad Request: WHERE condition must be key=value");
            return;
        }

        String key = condition[0];
        String target = condition[1];
        MethodResponse response = tableManager.readTableWithCondition(tableTitle, key, target);

        if (response.hasError()) {
            respond(exchange, response.getStatusCode(), response.getStatusMessage());
        } else {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            respond(exchange, response.getStatusCode(), response.getResponse());
        }
    }

    private void handleSelectById(HttpExchange exchange, String[] args, String tableTitle) {
        if (args.length != 4) {
            respond(exchange, 400, "Bad Request: SELECT by ID requires exactly 4 arguments");
            return;
        }

        int rowId = Integer.parseInt(args[1]);
        MethodResponse response = tableManager.readRow(tableTitle, rowId);

        if (response.hasError()) {
            respond(exchange, response.getStatusCode(), response.getStatusMessage());
        } else {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            respond(exchange, response.getStatusCode(), response.getResponse());
        }
    }

    private boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}