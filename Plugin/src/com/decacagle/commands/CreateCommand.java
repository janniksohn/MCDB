package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.MethodResponse;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class CreateCommand extends QueryCommand {

    public CreateCommand(Logger logger, World world, DataWorker worker, 
                        TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length == 3 && 
               args[0].equalsIgnoreCase("create") && 
               args[1].equalsIgnoreCase("table");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        String tableTitle = args[2];
        MethodResponse response = tableManager.createTable(tableTitle);

        if (response.hasError()) {
            respond(exchange, response.getStatusCode(), response.getStatusMessage());
        } else {
            respond(exchange, response.getStatusCode(), response.getResponse());
        }
    }
}