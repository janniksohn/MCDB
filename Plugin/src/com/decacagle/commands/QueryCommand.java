package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public abstract class QueryCommand {
    protected Logger logger;
    protected World world;
    protected DataWorker worker;
    protected TableManager tableManager;
    protected AuthHandler authHandler;

    public QueryCommand(Logger logger, World world, DataWorker worker, 
                       TableManager tableManager, AuthHandler authHandler) {
        this.logger = logger;
        this.world = world;
        this.worker = worker;
        this.tableManager = tableManager;
        this.authHandler = authHandler;
    }

    public abstract boolean canHandle(String[] args);
    public abstract void execute(HttpExchange exchange, String[] args, String fullQuery);
    
    protected void respond(HttpExchange exchange, int statusCode, String response) {
        // Move common response logic here from APIEndpoint
    }
}