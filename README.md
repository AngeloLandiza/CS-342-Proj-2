# CS 342 Project 3: Networked Three Card Poker

## Build and run

Requires JDK 25 and Maven 3.9+.

Server:

mvn clean compile exec:java -Dexec.mainClass=edu.uic.cs342.server.ServerApp

Client (one terminal per player):

mvn compile exec:java -Dexec.mainClass=edu.uic.cs342.client.ClientApp

Tests:

mvn test

## Communication protocol

Text over TCP in UTF-8. One message per line. Fields are separated by `|`.

| Client message        | Meaning                                                                       |
| --------------------- | ----------------------------------------------------------------------------- |
| `JOIN\|name`         | Join with a player name. Must be the first message.                           |
| `BET\|ante\|pairPlus` | Place the Ante ($5 to $25) and Pair Plus ($5 to $25, or 0 for none) and deal. |
| `PLAY`              | Place the Play wager (equal to the Ante).                                     |
| `FOLD`              | Fold the hand.                                                                |
| `NEW_ROUND`         | Start another round.                                                          |
| `QUIT`              | Disconnect.                                                                   |

| Server message                                                                                                       | Meaning                                                                                                                |
| -------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------- |
| `WELCOME\|id`                                                                                                       | Assigned client identifier.                                                                                            |
| `CARDS\|c1 c2 c3`                                                                                                   | The player's three cards, for example `K♠ K♦ 4♣`.                                                                 |
| `STATE\|phase\|ante\|pairPlus\|play\|winnings\|message`                                                                  | Game state. `phase` is `BETTING`, `DECIDING` or `RESOLVED`. `winnings` is cumulative.                        |
| `RESULT\|dealerCards\|dealerHand\|dealerQualifies\|playerHand\|outcome\|anteResult\|playResult\|pairPlusResult\|roundTotal` | Round outcome. `outcome` is `WIN`, `LOSE`, `PUSH` or `FOLDED`. `dealerQualifies` is `true` or `false`. |
| `ERROR\|message`                                                                                                    | The request was malformed or not allowed. The game state does not change.                                              |
| `GOODBYE`                                                                                                          | Confirms `QUIT`. The server then closes the connection.                                                              |

The server replies to:

* `JOIN` with `WELCOME` and `STATE`
* `BET` with `CARDS` and `STATE`
* `PLAY` and `FOLD` with `RESULT` and `STATE`
* `NEW_ROUND` with `STATE`

## UML class diagrams

![Server UML class diagram](docs/uml-server.png)

![Client UML class diagram](docs/uml-client.png)

## Concurrency and synchronization design

**1. Why are worker threads necessary in both applications?**

Accepting, connecting, reading and writing on a socket can block. On the JavaFX Application Thread they would freeze the window, so both applications run them on worker threads (virtual threads).

**2. How does the client prevent networking operations from blocking JavaFX?**

Controllers only call `TcpClient.connect()` and `TcpClient.send()`. Each starts a virtual thread and returns at once. The connect thread opens the socket and stays in the read loop. Every line it reads goes to `MessageHandler`, which updates `ClientGameState` and the current controller inside `Platform.runLater()`.

**3. How does the server manage multiple simultaneous clients?**

`PokerServer` accepts connections on one virtual thread and starts a new virtual thread running a `ClientHandler` for each accepted socket. Each `ClientHandler` owns its own `GameSession` with its own dealer, deck and player, so one player's game cannot affect another's.

**4. Which server objects contain shared mutable state?**

- `ClientRegistry`: its map and next ID are used by every `ClientHandler` thread and by `PokerServer.stop()`.
- Each client's socket: read by its `ClientHandler` thread and closed by `PokerServer.stop()`.
- The JavaFX controls in `ServerController`: changed only inside `Platform.runLater()`.

A `GameSession` is not shared. Only its own `ClientHandler` thread uses it.

**5. What thread-safety strategy was used for the client registry?**

Every `ClientRegistry` method is `synchronized` and the `HashMap` is private. `add()` assigns the ID and inserts the client in one synchronized step. `getAll()` and `names()` return copies, so callers never iterate the live map. `ClientHandler.showClients()` holds the same lock while it reads the names and queues the interface update, so updates reach the interface in the order the registry changed.

**6. Why would an unprotected HashMap be unsafe?**

`HashMap` is not thread-safe. Two threads changing it at the same time can lose an entry or corrupt the table during a resize, and iterating while another thread changes it throws `ConcurrentModificationException`. Two threads could also read the same next ID and give two clients the same identifier.

**7. How are unexpected client disconnections handled?**

On the server, `readLine()` returns `null` or throws an `IOException`. The `ClientHandler` logs it, removes the client from the registry, updates the client list and ends. Other clients are not affected. On the client, the read loop ends and `MessageHandler.onDisconnected()` returns the player to the connection screen with "Connection lost.", where they can reconnect.

**8. How were the TestFX tests designed to avoid dependence on unpredictable network behavior?**

The tests give `ClientApp.open()` a `TcpClient` subclass whose `connect()` and `send()` only record the message, so no socket is opened. Server messages are passed straight to `MessageHandler.onMessage()`, and the tests wait for the JavaFX events to finish before checking the interface.
