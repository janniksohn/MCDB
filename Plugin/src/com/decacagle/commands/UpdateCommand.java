package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.MethodResponse;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class UpdateCommand extends QueryCommand {

    public UpdateCommand(Logger logger, World world, DataWorker worker, 
                        TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length >= 6 && 
               args[0].equalsIgnoreCase("update") &&
               isNumeric(args[1]) &&
               args[2].equalsIgnoreCase("in") &&
               args[4].equalsIgnoreCase("set");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        int rowId = Integer.parseInt(args[1]);
        String tableTitle = args[3];
        String rowValue = fullQuery.substring(fullQuery.toLowerCase().indexOf("set") + 4);

        MethodResponse response = tableManager.updateRow(tableTitle, rowId, rowValue);

        if (response.hasError()) {
            respond(exchange, response.getStatusCode(), response.getStatusMessage());
        } else {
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