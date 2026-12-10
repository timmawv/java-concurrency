package avlyakulov.timur.practisev2;

import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Practise19_Completable_Future {

    @SneakyThrows
    public static void main(String[] args) {
        CompletableFuture<Order> orderAsync = CompletableFuture
                .supplyAsync(() -> createOrder());

        Order order = orderAsync.get();
        System.out.println(order);
    }

    private static Order createOrder() {
        return new Order();
    }

    @SneakyThrows
    private static void setOrderName(Order order) {
        TimeUnit.SECONDS.sleep(1);
        order.setName("Iphone");
    }

    @SneakyThrows
    private static void countPrice(Order order) {
        TimeUnit.SECONDS.sleep(2);
        order.setPrice(1000);
    }

    @SneakyThrows
    private static void setDiscount(Order order) {
        TimeUnit.SECONDS.sleep(2);
        order.setDiscount(100);
    }

    @SneakyThrows
    private static void setDeliveryCost(Order order) {
        TimeUnit.SECONDS.sleep(2);
        order.setDeliverCost(50);
    }

    @ToString
    @Getter
    @Setter
    private static class Order {

        private Integer price;
        private String name;
        private Integer discount;
        private Integer deliverCost;
    }


    private void exampleCompletable() {
        CompletableFuture<Void> pipeline = CompletableFuture
                .supplyAsync(() -> "  hello world  ")
                .thenApply(String::trim)                  // "hello world"
                .thenApply(String::toUpperCase)           // "HELLO WORLD"
                .thenAccept(res -> log.info("Результат: {}", res))
                .thenRun(() -> log.info("Цепочка завершена"));

        // Две задачи параллельно -> объединяем результаты
        CompletableFuture<Integer> priceFuture = CompletableFuture.supplyAsync(() -> 1000);
        CompletableFuture<Double> taxFuture = CompletableFuture.supplyAsync(() -> 0.2);

        CompletableFuture<Double> totalFuture = priceFuture.thenCombine(
                taxFuture,
                (price, tax) -> price + price * tax);

        try {
            Double price = totalFuture.get();
            log.info("Price {}", price);
        } catch (InterruptedException | ExecutionException e) {
            log.error(e.getMessage());
        }
        // Последовательная зависимость: сначала ID пользователя, затем его профиль
//        CompletableFuture<String> profileFuture = getUserIdAsync()
//                .thenCompose(id -> getProfileByIdAsync(id));
    }
}
