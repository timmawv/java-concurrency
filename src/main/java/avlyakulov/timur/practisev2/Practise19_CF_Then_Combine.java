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
public class Practise19_CF_Then_Combine {

    //thenCombine()	Нужно объединить результаты двух независимых операций
    @SneakyThrows
    public static void main(String[] args) {
        CompletableFuture<Integer> priceFuture = CompletableFuture.supplyAsync(() -> getPrice());
        CompletableFuture<Integer> discountFuture = CompletableFuture.supplyAsync(() -> getDiscount());
        CompletableFuture<Integer> deliveryCostFuture = CompletableFuture.supplyAsync(() -> getDeliveryCost());

        CompletableFuture<Integer> priceWithDiscountFuture = priceFuture.thenCombine(
                discountFuture,
                (price, discount) -> price - discount);

        CompletableFuture<Integer> endPriceFuture = priceWithDiscountFuture.thenCombine(
                deliveryCostFuture,
                (priceWithDiscount, deliveryCost) -> priceWithDiscount + deliveryCost);

        CompletableFuture<Order> orderFuture = CompletableFuture.supplyAsync(() -> createOrder());

        CompletableFuture<Order> orderCreatedFuture = orderFuture
                .thenCombine(
                        endPriceFuture,
                        (order, endPrice) -> {
                            order.setPrice(endPrice);
                            order.setName(getOrderName());
                            externalStep();
                            return order;
                        })
                .exceptionally(ex -> {
                    log.error("It was error received - {}", ex.getMessage());
                    return new Order();
                });

        Order order = orderCreatedFuture.get();
        System.out.println(order);
    }

    private static Order createOrder() {
        return new Order();
    }

    @SneakyThrows
    private static String getOrderName() {
        TimeUnit.SECONDS.sleep(1);
        return "Iphone";
    }

    @SneakyThrows
    private static Integer getPrice() {
        TimeUnit.SECONDS.sleep(2);
        return 1000;
    }

    @SneakyThrows
    private static Integer getDiscount() {
        TimeUnit.SECONDS.sleep(2);
        return 100;
    }

    @SneakyThrows
    private static Integer getDeliveryCost() {
        TimeUnit.SECONDS.sleep(2);
        return 50;
    }

    private static void externalStep() {
        throw new RuntimeException("Unexpected Error");
    }

    @ToString
    @Getter
    @Setter
    private static class Order {

        private Integer price;
        private String name;
    }


    //It's just an example
    private static void exampleCompletable() {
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
