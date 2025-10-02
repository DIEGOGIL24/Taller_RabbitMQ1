package co.edu.uptc;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

public class Producer {
    private static final String QUEUE_NAME = "tareas_distribuidas";

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost"); // RabbitMQ en Docker expone 5672
        try (Connection conn = factory.newConnection();
             Channel ch = conn.createChannel()) {

            ch.queueDeclare(QUEUE_NAME, true, false, false, null);

            for (int i = 1; i <= 10; i++) {
                int complexity = 1 + (int)(Math.random() * 5);
                String body = String.format("{\"id\":%d,\"complexity\":%d}", i, complexity);
                ch.basicPublish("", QUEUE_NAME,
                        MessageProperties.PERSISTENT_TEXT_PLAIN,
                        body.getBytes("UTF-8"));
                System.out.printf(" [x] Enviado tarea %d (complejidad=%d)%n", i, complexity);
            }
        }
    }
}
