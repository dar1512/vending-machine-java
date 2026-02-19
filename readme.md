# Vending Machine System

A console-based vending machine simulation developed using Java and Maven.  
The system models real-world vending machine behaviour using object-oriented programming principles.

---

## System Overview

The project is structured into logical layers:

- **Model Layer** – Represents domain entities such as `Item`, `Drink`, `Snack`, `Coin`, and `MachineState`.
- **Logic Layer** – The `VendingMachine` class contains the core business logic.
- **Interface Layer** – The `Main` class provides console interaction for users and admins.
- **Authentication Layer** – `Admin` and `AuthService` handle secure admin login.

User and admin behaviours are separated using interfaces (`UserActions` and `AdminActions`).

---

## Features

### User Operations
- Insert UK coins (1p, 5p, 10p, 20p, 50p, £1, £2)
- View available items with code, price, and stock
- Select item using 4-digit code
- Purchase item if sufficient balance is available
- Automatic change return
- Refund option
- Check current balance

### Admin Operations
- Secure login (username & password)
- Add new items (Drink or Snack)
- Increase stock of existing items
- Maximum stock limit per item (10 units)
- Deposit coins into machine
- Withdraw machine coins

---

## Object-Oriented Design

The system models vending machine behaviour using:

- **Abstraction** – `Item` is an abstract class.
- **Inheritance** – `Drink` and `Snack` extend `Item`.
- **Interfaces** – `VendingMachine` implements `UserActions` and `AdminActions`.
- **Encapsulation** – Fields are private and accessed through controlled methods.
- **Custom Exceptions** – Used to handle invalid operations.
- **Builder Pattern** – Used for flexible and safe item creation.
- **Enum State Management** – `MachineState` controls machine behaviour flow.

---

## Error Handling

The system uses custom exceptions to handle invalid operations:

- `InsufficientFundsException`
- `OutOfStockException`
- `ChangeNotAvailableException`

This ensures incorrect operations are handled safely without crashing the system.

---

## Technologies Used

- Java (JDK 25)
- Maven
- JUnit 5

---

## Project Structure

- src/main/java
  * auth
  * exceptions 
  * interfaces 
  * machine 
  * model 
  * Main.java
- src/main/test
  * java 
  * machine 
  * VendingMachineTest.java


---


The project follows standard Maven directory structure.

---

## Compilation

The project compiles successfully using Maven.  
All source files are placed under `src/main/java`, and test files are placed under `src/test/java`.

---

## How to Run

1. Open the project in IntelliJ IDEA.
2. Run `Main.java`.
3. Follow console instructions.
4. To login as Admin use below credentials
    - Username: "admin"
    - Password: 1234

---

## Running Tests

Run `VendingMachineTest`  
or  
Use Maven lifecycle → `test`



---

## Error Handling

The system uses custom exceptions to handle invalid operations:

- `InsufficientFundsException`
- `OutOfStockException`
- `ChangeNotAvailableException`

This ensures incorrect operations are handled safely without crashing the system.

---
