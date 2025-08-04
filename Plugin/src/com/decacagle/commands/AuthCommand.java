package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class AuthCommand extends QueryCommand {

    public AuthCommand(Logger logger, World world, DataWorker worker, 
                      TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length > 0 && args[0].equalsIgnoreCase("auth");
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        // Delegate to the existing AuthHandler
        authHandler.parseAuthQuery(exchange, fullQuery);
    }
}