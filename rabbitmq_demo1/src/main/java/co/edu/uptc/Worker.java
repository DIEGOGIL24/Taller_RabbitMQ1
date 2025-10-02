package co.edu.uptc;

import com.rabbitmq.client.*;

public class Worker {
    private static final String QUEUE_NAME = "tareas_distribuidas";

    public static void main(String[] argv) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost"); // RabbitMQ en Docker
        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        channel.queueDeclare(QUEUE_NAME, true, false, false, null);
        channel.basicQos(1);

        System.out.println(" [*] Esperando tareas...");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String body = new String(delivery.getBody(), "UTF-8");
            System.out.printf(" [>] Recibido %s%n", body);

            int complexity = parseComplexity(body);
            try {
                Thread.sleep(complexity * 1000L);
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } finally {
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                System.out.println("     Hecho y ACK enviado.");
            }
        };

        channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {});
    }

    private static int parseComplexity(String body) {
        try {
            int idx = body.indexOf("\"complexity\":");
            String sub = body.substring(idx + 13).replaceAll("[^0-9].*$", "");
            return Integer.parseInt(sub);
        } catch (Exception e) {
            return 1;
        }
    }
}
