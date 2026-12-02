package avlyakulov.timur.practisev2;

import avlyakulov.timur.utils.LoggerColor;
import lombok.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class PractiseFinalTask {

    //Задача 29. Игровой сервер
    //Логика: Всего 6 игроков. Им сначало надо подключиться на сервер, для этого использовать CountDownLatch
    //После того как они подключились, им нужно распределиться по командам, на 3 команды. Команда 2 человека, играют 1 на 1 в гонку.
    //Активных матчей может быть только 2, то есть 2 матча идут, 1 ждет. Тут использовать Semaphore.
    //Идет подготовка к матчу, тут использовать CyclicBarrier ждем, пока все игроки загрузяться на карту и только потом она стартует.
    @SneakyThrows
    public static void main(String[] args) {
        int numberPlayers = 6;
        int playersInTeam = 2;
        CyclicBarrier cyclicBarrier = new CyclicBarrier(numberPlayers + 1, () -> LoggerColor.printMessageWithColor("All players are connected", LoggerColor.Color.GREEN));
        GameServer gameServer = new GameServer(cyclicBarrier, numberPlayers, playersInTeam);
        try (ExecutorService executorService = Executors.newSingleThreadExecutor()) {
            executorService.execute(gameServer);
        }
    }

    @Getter
    static class GameServer implements Runnable {

        private CyclicBarrier cyclicBarrier;
        private Lock lock;
        private int numberPlayers;
        private int playersInTeam;
        private List<Player> players;

        public GameServer(CyclicBarrier cyclicBarrier, int numberPlayers, int playersInTeam) {
            this.cyclicBarrier = cyclicBarrier;
            this.lock = new ReentrantLock();
            this.numberPlayers = numberPlayers;
            this.playersInTeam = playersInTeam;
            this.players = createPlayers();
        }

        @Override
        public void run() {
            waitAllPlayers();
            //todo make 3 teams, I need to divide all players
            List<Team> teams = dividePlayersToTeams();
            //todo Use here semaphore not for Each
            startGame(teams);
        }

        private List<Player> createPlayers() {
            return IntStream.rangeClosed(1, numberPlayers)
                    .mapToObj(i -> new Player(i, this))
                    .toList();
        }

        @SneakyThrows
        private void waitAllPlayers() {
            players.forEach(player -> new Thread(player::connectToServer).start());
            cyclicBarrier.await();
        }

        private void startGame(List<Team> teams) {
            teams.forEach(this::playGame);
        }

        private void playGame(Team team) {
            Player firstPlayer = team.getFirstPlayer();
            Player secondPlayer = team.getSecondPlayer();
            System.out.println("Game with id %d has started!".formatted(team.getIdTeam()));
            int winner = PractiseFinalTask.getRandomNumber(1, 2);
            if (winner == 1) {
                LoggerColor.printMessageWithColor("Winner first player with id - %d Congratulations".formatted(firstPlayer.getId()), LoggerColor.Color.GREEN);
                LoggerColor.printMessageWithColor("Second player with id - %d lost".formatted(secondPlayer.getId()), LoggerColor.Color.RED);
            } else {
                LoggerColor.printMessageWithColor("Winner second player with id - %d Congratulations".formatted(secondPlayer.getId()), LoggerColor.Color.GREEN);
                LoggerColor.printMessageWithColor("First player with id - %d lost".formatted(firstPlayer.getId()), LoggerColor.Color.RED);
            }
        }


        private List<Team> dividePlayersToTeams() {
            int playersPlaying = numberPlayers - playersInTeam;
            int[] tempArr = new int[playersPlaying];
            List<Integer> playersId = IntStream.rangeClosed(1, playersPlaying)
                    .mapToObj(i -> getNotRepeatableNumber(i, tempArr))
                    .toList();
            LoggerColor.printMessageWithColor("Players that are playing %s".formatted(playersId), LoggerColor.Color.GREEN);
            List<Team> teams = splitPlayersToTeam(playersId, players);
            LoggerColor.printMessageWithColor("Players are divided in team %s".formatted(teams), LoggerColor.Color.GREEN);
            return teams;
        }

        private List<Team> splitPlayersToTeam(List<Integer> playersId, List<Player> players) {
            List<Team> team = new ArrayList<>();
            for (int i = 0; i < 4; i += 2) {
                Player firstPlayer = players.get(playersId.get(i) - 1);
                Player secondPlayer = players.get(playersId.get(i + 1) - 1);
                team.add(new Team(i, firstPlayer, secondPlayer));
            }
            return team;
        }

        private int getNotRepeatableNumber(int currentIndex, int[] tempArr) {
            if (currentIndex == 1) {
                int randomNumber = getRandomNumber();
                tempArr[currentIndex - 1] = randomNumber;
                return randomNumber;
            }
            Set<Integer> numbers = createSet(tempArr);
            int randomNumber = getRandomNumber();
            return numbers.contains(randomNumber) ? getNotRepeatableNumber(currentIndex, tempArr) : getNumber(currentIndex, tempArr, randomNumber);
        }

        private int getNumber(int currentIndex, int[] tempArr, int randomNumber) {
            tempArr[currentIndex - 1] = randomNumber;
            return randomNumber;
        }

        private Set<Integer> createSet(int[] arr) {
            return Arrays.stream(arr)
                    .boxed()
                    .collect(Collectors.toSet());
        }

        private int getRandomNumber() {
            return ThreadLocalRandom.current().nextInt(1, numberPlayers + 1); // [1, 6]
        }
    }

    @Getter
    @Setter
    static class Team {

        private int idTeam;
        private Player firstPlayer;
        private Player secondPlayer;

        public Team(int idTeam, Player firstPlayer, Player secondPlayer) {
            this.idTeam = idTeam;
            this.firstPlayer = firstPlayer;
            this.secondPlayer = secondPlayer;
        }

        @Override
        public String toString() {
            return "Team{" +
                    "idTeam=" + idTeam +
                    ", firstPlayerId=" + firstPlayer.getId() +
                    ", secondPlayerId=" + secondPlayer.getId() +
                    '}';
        }
    }

    @Getter
    @AllArgsConstructor
    static class Player {

        private int id;
        private GameServer gameServer;

        @SneakyThrows
        private void connectToServer() {
            try {
                int timeToSleep = getRandomNumber();
                TimeUnit.SECONDS.sleep(timeToSleep);
                LoggerColor.printMessageWithColor(getName() + " was connected", LoggerColor.Color.GREEN);
                CyclicBarrier cyclicBarrier = gameServer.getCyclicBarrier();
                cyclicBarrier.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        public String getName() {
            return "Player " + id;
        }
    }

    private static int getRandomNumber() {
        return ThreadLocalRandom.current().nextInt(1, 5);
    }

    private static int getRandomNumber(int origin, int bound) {
        return ThreadLocalRandom.current().nextInt(origin, bound + 1);
    }
}
