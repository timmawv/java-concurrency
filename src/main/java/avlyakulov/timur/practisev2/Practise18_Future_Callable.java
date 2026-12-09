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

        //todo расписать лучше документацию посмотреть также что такое FutureTask
        public void createOrder(ExecutorService executorService) {
            System.out.println("Creating order for client");
            //здесь просто создается задача, мы описываем, что должно быть.
            Callable<Integer> orderCostCallable = calculateOrderCost();
            Callable<Integer> orderDiscountCallable = calculateOrderDiscount();
            Callable<Integer> orderDeliveryCallable = calculateOrderDelivery();

            //это уже непосредственно запуск самой задачи, Future как бы ручка, которую можно дернуть и посмотреть, выполнилась ли задача.
            Future<Integer> orderCostFuture = executorService.submit(orderCostCallable);
            Future<Integer> orderDiscountFuture = executorService.submit(orderDiscountCallable);
            Future<Integer> orderDeliveryFuture = executorService.submit(orderDeliveryCallable);

            try {
                orderCostFuture.cancel(true);
                //Тут мы уже проверяем готово ли решение, если да то берем его, если стоит таймаут, то будет исключение
                Integer cost = orderCostFuture.get(1000, TimeUnit.MILLISECONDS);
                Integer discount = orderDiscountFuture.get(100, TimeUnit.MILLISECONDS);
                Integer delivery = orderDeliveryFuture.get();

                System.out.println("Cost: %d".formatted(cost));
                System.out.println("Discount: %d".formatted(discount));
                System.out.println("Delivery: %d".formatted(delivery));
                System.out.println("Final price: %d".formatted(cost - discount + delivery));
                //если не отлавливать CancellationException то мы зависнем.
                //TimeoutException не отменяет задачу!
                //Она продолжает выполняться в ExecutorService. get(timeout) ограничивает только время ожидания результата текущим потоком.
            } catch (TimeoutException | CancellationException | InterruptedException | ExecutionException ex) {
                LoggerColor.printMessageWithColor("Error %s".formatted(ex), LoggerColor.Color.RED);
                //если не вызвать cancel() то поток будет дальше ждать выполнения его.
                orderCostFuture.cancel(true);
                orderDiscountFuture.cancel(true);
                orderDeliveryFuture.cancel(true);
            }
        }

        public static Callable<Integer> calculateOrderCost() {
            Callable<Integer> taskOrderCost = () -> {
                TimeUnit.SECONDS.sleep(5);
                return 250;
            };
            return taskOrderCost;
        }

        public static Callable<Integer> calculateOrderDiscount() {
            Callable<Integer> taskOrderDiscount = () -> {
                TimeUnit.SECONDS.sleep(2);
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
