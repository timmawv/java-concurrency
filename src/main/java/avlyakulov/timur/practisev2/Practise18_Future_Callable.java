package avlyakulov.timur.practisev2;

import avlyakulov.timur.utils.LoggerColor;

import java.util.concurrent.*;

public class Practise18_Future_Callable {

    //Задача 30. Параллельный расчет заказов
    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(3);
        Order order = new Order();
        order.createOrder(executorService);
        executorService.shutdown();
    }

    static class Order {


        public void createOrder(ExecutorService executorService) {
            System.out.println("Creating order for client");
            Callable<Integer> orderCostCallable = calculateOrderCost();
            Callable<Integer> orderDiscountCallable = calculateOrderDiscount();
            Callable<Integer> orderDeliveryCallable = calculateOrderDelivery();
            Future<Integer> orderCostFuture = executorService.submit(orderCostCallable);
            Future<Integer> orderDiscountFuture = executorService.submit(orderDiscountCallable);
            Future<Integer> orderDeliveryFuture = executorService.submit(orderDeliveryCallable);
            try {
                Integer cost = orderCostFuture.get();
                Integer discount = orderDiscountFuture.get();
                Integer delivery = orderDeliveryFuture.get();
                System.out.println("Cost: %d".formatted(cost));
                System.out.println("Discount: %d".formatted(discount));
                System.out.println("Delivery: %d".formatted(delivery));
                System.out.println("Final price: %d".formatted(cost - discount + delivery));
            } catch (ExecutionException | InterruptedException ex) {
                LoggerColor.printMessageWithColor("Error %s".formatted(ex.getMessage()), LoggerColor.Color.RED);
            }
        }

        public static Callable<Integer> calculateOrderCost() {
            Callable<Integer> taskOrderCost = () -> {
                TimeUnit.SECONDS.sleep(2);
                return 250;
            };
            return taskOrderCost;
        }

        public static Callable<Integer> calculateOrderDiscount() {
            Callable<Integer> taskOrderDiscount = () -> {
                TimeUnit.SECONDS.sleep(1);
                return 20;
            };
            return taskOrderDiscount;
        }

        public static Callable<Integer> calculateOrderDelivery() {
            Callable<Integer> taskOrderDelivery = () -> {
                TimeUnit.SECONDS.sleep(3);
                return 30;
            };
            return taskOrderDelivery;
        }
    }
}
