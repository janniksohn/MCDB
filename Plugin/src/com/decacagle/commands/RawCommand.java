package com.decacagle.commands;

import com.decacagle.data.DataWorker;
import com.decacagle.data.TableManager;
import com.decacagle.endpoints.AuthHandler;
import com.sun.net.httpserver.HttpExchange;
import org.bukkit.World;
import java.util.logging.Logger;

public class RawCommand extends QueryCommand {

    public RawCommand(Logger logger, World world, DataWorker worker, 
                     TableManager tableManager, AuthHandler authHandler) {
        super(logger, world, worker, tableManager, authHandler);
    }

    @Override
    public boolean canHandle(String[] args) {
        return args.length >= 4 && 
               args[0].equalsIgnoreCase("raw") &&
               isNumeric(args[2]) && 
               isNumeric(args[3]);
    }

    @Override
    public void execute(HttpExchange exchange, String[] args, String fullQuery) {
        // TODO: Add admin key check here
        
        int x = Integer.parseInt(args[2]);
        int z = Integer.parseInt(args[3]);
        
        String operation = args[1].toLowerCase();
        
        switch (operation) {
            case "read" -> handleRawRead(exchange, x, z);
            case "delete" -> handleRawDelete(exchange, x, z);
            case "write" -> {
                if (args.length >= 5) {
                    String body = fullQuery.substring(fullQuery.indexOf(args[3]) + args[3].length() + 1);
                    handleRawWrite(exchange, x, z, body);
                } else {
                    respond(exchange, 400, "Bad request: RAW WRITE requires content");
                }
            }
            default -> respond(exchange, 400, "Bad request: RAW operation must be READ, delete, or write");
        }
    }

    private void handleRawRead(HttpExchange exchange, int x, int z) {
        String rawRead = worker.readChunk(x, z, false, 1);
        respond(exchange, 200, "Result: " + rawRead);
    }

    private void handleRawDelete(HttpExchange exchange, int x, int z) {
        worker.deleteChunk(x, z, false, 1);
        respond(exchange, 200, "Success!");
    }

    private void handleRawWrite(HttpExchange exchange, int x, int z, String body) {
        worker.deleteChunk(x, z, false, 1);
        worker.writeToChunk(body, x, z, false, 1);
        respond(exchange, 200, "Success!");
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