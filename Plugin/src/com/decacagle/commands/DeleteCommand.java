package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.MethodResponse;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class DeleteCommand extends QueryCommand {

    public DeleteCommand(Logger logger, World world, DataWorker worker, 
                        TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length >= 3 && args[0].equalsIgnoreCase("delete");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        if (args[1].equalsIgnoreCase("*") && args[2].equalsIgnoreCase("from")) {
            // DELETE * FROM table
            String tableTitle = args[3];
            MethodResponse response = tableManager.deleteAllFromTable(tableTitle);
            respond(exchange, response.getStatusCode(), 
                   response.hasError() ? response.getStatusMessage() : response.getResponse());
                   
        } else if (isNumeric(args[1]) && args[2].equalsIgnoreCase("from")) {
            // DELETE id FROM table
            int rowId = Integer.parseInt(args[1]);
            String tableTitle = args[3];
            MethodResponse response = tableManager.deleteRow(tableTitle, rowId);
            respond(exchange, response.getStatusCode(), 
                   response.hasError() ? response.getStatusMessage() : response.getResponse());
                   
        } else if (args[1].equalsIgnoreCase("table")) {
            // DELETE TABLE table
            String tableTitle = args[2];
            MethodResponse response = tableManager.deleteTable(tableTitle);
            respond(exchange, response.getStatusCode(), 
                   response.hasError() ? response.getStatusMessage() : response.getResponse());
        } else {
            respond(exchange, 400, "Bad Request: Invalid DELETE syntax");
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