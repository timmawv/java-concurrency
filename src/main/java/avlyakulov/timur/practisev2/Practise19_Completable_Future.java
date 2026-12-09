package avlyakulov.timur.practisev2;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
public class Practise19_Completable_Future {

    public static void main(String[] args) {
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
                (price, tax) -> price + price * tax
        );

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
