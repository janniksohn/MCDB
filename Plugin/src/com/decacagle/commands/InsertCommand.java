package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.MethodResponse;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class InsertCommand extends QueryCommand {

    public InsertCommand(Logger logger, World world, DataWorker worker, 
                        TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length >= 5 && 
               args[0].equalsIgnoreCase("insert") && 
               args[1].equalsIgnoreCase("into") && 
               args[3].equalsIgnoreCase("value");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        String tableTitle = args[2];
        String value = fullQuery.substring(fullQuery.toLowerCase().indexOf("value") + 6);

        MethodResponse response = tableManager.insertRow(tableTitle, value);

        if (response.hasError()) {
            respond(exchange, response.getStatusCode(), response.getStatusMessage());
        } else {
            respond(exchange, response.getStatusCode(), response.getResponse());
        }
    }
}