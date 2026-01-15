# The Great Casino - Spring Boot Application

A casino application built with Spring Boot, demonstrating OOP principles and extensible game architecture.

## Features

- **Player Management**: Register, deposit, and withdraw funds
- **Multiple Game Types**: Blackjack, Slots, Roulette
- **Extensible Architecture**: Easy to add new game types without modifying existing code
- **OOP Principles**: Inheritance, abstraction, encapsulation, and reusability

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## How to Run

### Option 1: Run with Maven (Recommended)

```bash
mvn spring-boot:run
```

This will:
1. Start the Spring Boot application
2. Automatically run a demo with example actions
3. Display the output in the console

### Option 2: Run Tests

```bash
mvn test
```

This will run all unit tests including the examples from the assignment.

### Option 3: Build and Run JAR

```bash
# Build the application
mvn clean package

# Run the JAR file
java -jar target/the-great-casino-1.0.0.jar
```

## Demo Configuration

The application includes a demo that runs automatically on startup. The demo is configured in `CasinoApplication.java`.

### Current Demo Actions

The demo runs the following actions:
```java
"register,erezlevi,100"
"deposit,erezlevi,10"
"playSlots,erezlevi,5"
```

### How to Modify the Demo

To change the demo actions, edit the `demo` method in `CasinoApplication.java`:

1. Open `src/main/java/com/gth/casino/CasinoApplication.java`
2. Find the `demo` method (around line 25)
3. Modify the `actions` array:

```java
@Bean
public CommandLineRunner demo(TheGreatCasino theGreatCasino) {
    return args -> {
        System.out.println("\n=== Running Casino Demo ===");
        String[] actions = {
            "register,player1,200",      // Register new player with 200
            "deposit,player1,50",        // Deposit 50
            "playBlackjack,player1,30",  // Play Blackjack with bet 30
            "playRoulette,player1,20",  // Play Roulette with bet 20
            "withdraw,player1,100"       // Withdraw 100
        };
        theGreatCasino.runCasino(actions);
        System.out.println("=== Demo Completed ===\n");
    };
}
```

4. Save and restart the application

### Supported Commands

- `register,username,amount` - Register a new player with initial balance
- `deposit,username,amount` - Deposit money to player's account
- `withdraw,username,amount` - Withdraw money from player's account
- `playBlackjack,username,amount` - Play Blackjack game
- `playSlots,username,amount` - Play Slots game
- `playRoulette,username,amount` - Play Roulette game

### Commands and Games Configuration (YAML)

All commands and game types are configured in `src/main/resources/application.yml`. This makes the system flexible and easy to extend.

**Current Configuration:**
```yaml
casino:
  commands:
    register: "register"
    deposit: "deposit"
    withdraw: "withdraw"
    playBlackjack: "playblackjack"
    playSlots: "playslots"
    playRoulette: "playroulette"
  games:
    blackjack: "Blackjack"
    slots: "Slots"
    roulette: "Roulette"
```

**To modify command names or add new commands:**
1. Edit `src/main/resources/application.yml`
2. Modify the `commands` section with your desired command names
3. Restart the application

**To add a new game:**
1. Add the game command to `commands` section
2. Add the game name to `games` section
3. Create the game class (see "Adding New Games" section below)

### Example Actions

**Example 1:**
```java
String[] actions = {
    "register,erezlevi,100",
    "deposit,erezlevi,10",
    "playSlots,erezlevi,5"
};
```

**Example 2:**
```java
String[] actions = {
    "register,erezlevi,100",
    "playRoulette,erezlevi,5",
    "playSlots,erezlevi,10",
    "playSlots,erezlevi,5"
};
```

**Example 3:**
```java
String[] actions = {
    "register,erezlevi,100",
    "withdraw,erezlevi,80",
    "playBlackjack,erezlevi,90",
    "playBlackjack,erezlevi,20"
};
```

## Game Logic

- **Win/Loss**: If bet amount is even, player wins (balance = balance + bet). If odd, player loses (balance = balance - bet).
- **Validation**: Before playing, the system validates that the player has sufficient balance.
- **Output**: The system prints validation status, game actions, and final balance after each round.

## Database

The application uses H2 in-memory database. To access the H2 console:

1. Start the application
2. Open browser: `http://localhost:8080/h2-console`
3. JDBC URL: `jdbc:h2:mem:casinodb`
4. Username: `sa`
5. Password: (leave empty)

## Project Structure

```
src/main/java/com/gth/casino/
  - CasinoApplication.java
  - entity/ (Player, Game, Blackjack, Slots, Roulette)
  - repository/ (PlayerRepository)
  - service/ (CasinoService)
  - factory/ (GameFactory, GameRegistry)
  - config/ (CasinoConfig, GameConfiguration)

src/main/resources/
  - application.properties
  - application.yml

src/test/java/com/gth/casino/
  - TheGreatCasinoTest.java
```

## Adding New Games

To add a new game type:

1. Create a new class extending `Game`:
```java
@Component
public class Poker extends Game {
    public Poker() {
        super("Poker");
    }
    
    @Override
    protected void performGameAction(Player player, BigDecimal betAmount) {
        // Your game logic here
    }
}
```

2. Add the game to `application.yml`:
```yaml
casino:
  commands:
    playPoker: "playpoker"
  games:
    poker: "Poker"
```

3. The game will be automatically discovered and registered!

