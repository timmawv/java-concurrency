package avlyakulov.timur.practisev2;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.concurrent.CompletableFuture;

public class Practise20_CF_Then_Compose {

    public static void main(String[] args) {
        CompletableFuture<Client> createClientFuture = CompletableFuture.supplyAsync(() -> createClient());
        CompletableFuture<String> clientsOrderFuture = CompletableFuture.supplyAsync(() -> getOrdersClient());
    }

    public static Client createClient() {
        return new Client(1L, null, null);
    }

    public static String getOrdersClient() {
        return "Order 112";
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
