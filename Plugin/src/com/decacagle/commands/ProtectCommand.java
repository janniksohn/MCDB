package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.MethodResponse;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class ProtectCommand extends QueryCommand {

    public ProtectCommand(Logger logger, World world, DataWorker worker, 
                         TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length == 3 && args[0].equalsIgnoreCase("protect");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        String tableTitle = args[1];
        String protectionFlags = args[2];

        if (protectionFlags.equalsIgnoreCase("remove")) {
            MethodResponse response = tableManager.removeProtections(tableTitle);
            respond(exchange, response.getStatusCode(), 
                   response.hasError() ? response.getStatusMessage() : response.getResponse());
        } else {
            MethodResponse response = tableManager.protectTable(tableTitle, protectionFlags);
            respond(exchange, response.getStatusCode(), 
                   response.hasError() ? response.getStatusMessage() : response.getResponse());
        }
    }
}