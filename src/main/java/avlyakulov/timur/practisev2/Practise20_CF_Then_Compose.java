package avlyakulov.timur.practisev2;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Practise20_CF_Then_Compose {

    //thenCompose()	Следующая асинхронная операция зависит от результата предыдущей
    @SneakyThrows
    public static void main(String[] args) {

        CompletableFuture<Client> createClientFuture = CompletableFuture.supplyAsync(() -> createClient());

        CompletableFuture<Client> clientOrder = createClientFuture
                .thenCompose(client -> getOrdersClient(client))
                .thenApply(client -> {
                    client.setAmount(getTotalAmount());
                    return client;
                });
        Client client = clientOrder.get();
        log.info("Info about client {}", client);
    }

    @SneakyThrows
    public static Client createClient() {
        TimeUnit.SECONDS.sleep(2);
        log.info("Client was created");
        return new Client(1L, null, null);
    }

    @SneakyThrows
    public static CompletableFuture<Client> getOrdersClient(Client client) {
        TimeUnit.SECONDS.sleep(3);
        client.setOrder("Order 112");
        log.info("Order was gotten");
        return CompletableFuture.supplyAsync(() -> client);
    }

    public static Long getTotalAmount() {
        return 120L;
    }

    @ToString
    @Getter
    @Setter
    @AllArgsConstructor
    static class Client {

        private Long id;
        private String order;
        private Long amount;
    }
}
