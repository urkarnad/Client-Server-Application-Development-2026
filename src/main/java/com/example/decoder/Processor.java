package com.example.decoder;

import java.util.concurrent.BlockingQueue;


public class Processor implements Runnable {
    private final BlockingQueue<Packet> inputQueue;
    private final BlockingQueue<Packet> outputQueue;

    public static final int CREATE = 1;
    public static final int READ = 2;
    public static final int UPDATE = 3;
    public static final int DELETE = 4;
    public static final int SEARCH = 5;

    private final ProductService service;

    public Processor(BlockingQueue<Packet> inputQueue, BlockingQueue<Packet> outputQueue) {
        this.inputQueue = inputQueue;
        this.outputQueue = outputQueue;
        ProductDB db = new SQLiteProductDb("jdbc:sqlite:sklad.db");
        this.service = new ProductService(db);
    }

    public Processor(BlockingQueue<Packet> inputQueue, BlockingQueue<Packet> outputQueue, ProductService service) {
        this.inputQueue = inputQueue;
        this.outputQueue = outputQueue;
        this.service = service;
    }

    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()) {
            try {
                Packet packet = inputQueue.take();
                process(packet);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public Packet process(Packet packet) {
        String response;

        switch (packet.bMsg.cType) {
            case CREATE -> {
                Product product = Json.parseProduct(packet.bMsg.message);
                Product created = service.create(product);
                response = Json.toJson(created);
            }
            case READ -> {
                int id = Json.parseInt(packet.bMsg.message, "id");
                response = service.read(id).map(Json::toJson).orElse("{\"error\":\"not found\"}");
            }
            case UPDATE -> {
                Product product = Json.parseProduct(packet.bMsg.message);
                service.update(product);
                response = Json.toJson(product);
            }
            case DELETE -> {
                int id = Json.parseInt(packet.bMsg.message, "id");
                service.delete(id);
                response = "{\"status\":\"deleted\"}";
            }
            case SEARCH -> {
                ProductFilter filter = Json.parseFilter(packet.bMsg.message);
                response = Json.toJsonList(service.search(filter));
            }
            default -> response = "OK";
        }

        try {
            Message responseMsg = new Message(packet.bMsg.cType, packet.bMsg.bUserId, response);
            Packet responsePacket = new Packet((byte) 0, packet.bPktId, responseMsg);
            outputQueue.put(responsePacket);
            return responsePacket;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
