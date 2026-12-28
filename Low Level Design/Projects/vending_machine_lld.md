# 🥤 Low-Level Design (LLD): Vending Machine

A comprehensive Low-Level Design (LLD) guide for an automated **Vending Machine**, tailored for Object-Oriented Design (OOD) and Machine Coding interviews.

---

## 📌 Table of Contents
1. [Requirement Gathering](#-1-requirement-gathering)
2. [Core Entities & Objects](#-2-core-entities--objects)
3. [Design Patterns Used](#-3-design-patterns-used)
4. [UML Diagrams (State, Class, Sequence)](#-4-uml-diagrams)
5. [Detailed Class Design & Pseudocode](#-5-detailed-class-design--pseudocode)
6. [Change Calculation Algorithm](#-6-change-calculation-algorithm)
7. [Exception Handling & Edge Cases](#-7-exception-handling--edge-cases)
8. [Concurrency & Thread Safety](#-8-concurrency--thread-safety)
9. [Top Interview Questions & Answers](#-9-top-interview-questions--answers)

---

## 📋 1. Requirement Gathering

In an interview, always clarify the scope before jumping into classes.

### Functional Requirements (FR)
1. **Inventory Management:** The machine holds various items located in slots identified by a unique code (e.g., `A1`, `B2`).
2. **Product Selection:** A user can select an item by entering its slot code.
3. **Payment Processing:** The machine accepts cash in multiple denominations (Coins and Notes). *(Extensible to Card/UPI)*.
4. **Dispensing:** Once full payment is confirmed, the machine dispenses the selected item.
5. **Change Calculation:** If the user inserts more money than the item price, the machine calculates and returns the exact change.
6. **Cancellation & Refund:** The user can cancel the transaction at any point before dispensing to receive a full refund.
7. **Admin Operations:** An admin can restock items, collect cash, and refill change denominations.

### Non-Functional Requirements (NFR)
1. **State Consistency:** The machine must reject invalid actions based on its current state (e.g., cannot dispense without payment, cannot select an item while another is dispensing).
2. **Atomicity:** If the machine cannot provide exact change, it must abort the transaction and refund the user's inserted money without deducting inventory.
3. **Extensibility:** Easy to add new payment methods (Credit Card, NFC/UPI) or new product types.
4. **Thread Safety:** Handle concurrent API calls in software simulations.

---

## 🧱 2. Core Entities & Objects

| Entity / Class | Type | Responsibility |
| :--- | :--- | :--- |
| `VendingMachine` | Class (Singleton) | Central controller maintaining current state, inventory, cash register, and active transaction data. |
| `VendingMachineState` | Interface | Defines actions (`insertCash`, `selectProduct`, `dispense`, `cancel`) across machine states. |
| `Item` | Class | Represents a product (`name`, `price`, `ItemType`). |
| `ItemShelf` / `Slot` | Class | Represents a physical slot inside the machine (`code`, `Item`, `quantity`). |
| `Inventory` | Class | Manages the collection of `ItemShelf` objects. |
| `Denomination` | Enum | Represents supported currency values (`PENNY(1)`, `NICKEL(5)`, `DIME(10)`, `QUARTER(25)`, `DOLLAR(100)`). |
| `CashInventory` | Class | Tracks available coins/notes inside the machine for change calculation. |

---

## 🎨 3. Design Patterns Used

### 1. State Design Pattern (Core Pattern)
* **Why:** A Vending Machine's behavior directly depends on its internal state. Instead of writing massive `if-else` or `switch` statements inside every method of `VendingMachine`, we delegate the behavior to dedicated State classes.
* **States:**
  1. `IdleState`: Waiting for user interaction. Allows pressing "Insert Money" or selecting an item.
  2. `HasMoneyState`: User is inserting cash and selecting a product.
  3. `DispensingState`: System is validating change, updating inventory, and physically dropping the item.
  4. `OutOfOrderState`: Machine is disabled for maintenance or completely empty.

### 2. Singleton Pattern
* **Why:** Ensures a single controller instance (`VendingMachine`) coordinates hardware peripherals, inventory, and cash registers.

### 3. Strategy Pattern (Optional / Extension)
* **Why:** Can be applied to `PaymentStrategy` (`CashPayment`, `CardPayment`, `UPIPayment`) or `ChangeCalculationStrategy` (`GreedyChangeStrategy`, `DynamicProgrammingChangeStrategy`).

---

## 📊 4. UML Diagrams

### 4.1 State Transition Diagram
```mermaid
stateDiagram-v2
    [*] --> IdleState

    IdleState --> HasMoneyState : insertCash()
    IdleState --> OutOfOrderState : setOutOfOrder()

    HasMoneyState --> HasMoneyState : insertCash() (Add more money)
    HasMoneyState --> IdleState : cancelTransaction() / Refund
    HasMoneyState --> DispensingState : selectProduct() [Sufficient Funds & Change]
    HasMoneyState --> HasMoneyState : selectProduct() [Insufficient Funds / Out of Stock]

    DispensingState --> IdleState : dispenseProduct() [Success]

    OutOfOrderState --> IdleState : resetMachine() (Admin)
```

### 4.2 Class Diagram
```mermaid
classDiagram
    class VendingMachine {
        -VendingMachine instance$
        -VendingMachineState currentState
        -Inventory itemInventory
        -CashInventory cashInventory
        -int currentBalance
        -String selectedSlotCode
        +getInstance()$ VendingMachine
        +insertCash(Denomination)
        +selectProduct(String slotCode)
        +dispenseProduct()
        +cancelTransaction()
        +setState(VendingMachineState)
    }

    class VendingMachineState {
        <<interface>>
        +insertCash(VendingMachine, Denomination)
        +selectProduct(VendingMachine, String slotCode)
        +dispenseProduct(VendingMachine)
        +cancelTransaction(VendingMachine)
    }

    class IdleState {
        +insertCash(VendingMachine, Denomination)
        +selectProduct(VendingMachine, String slotCode)
        +dispenseProduct(VendingMachine)
        +cancelTransaction(VendingMachine)
    }

    class HasMoneyState {
        +insertCash(VendingMachine, Denomination)
        +selectProduct(VendingMachine, String slotCode)
        +dispenseProduct(VendingMachine)
        +cancelTransaction(VendingMachine)
    }

    class DispensingState {
        +insertCash(VendingMachine, Denomination)
        +selectProduct(VendingMachine, String slotCode)
        +dispenseProduct(VendingMachine)
        +cancelTransaction(VendingMachine)
    }

    class Inventory {
        -Map~String, ItemShelf~ slots
        +addItem(String code, Item item, int qty)
        +getItem(String code) Item
        +deductItem(String code)
        +isAvailable(String code) boolean
    }

    class ItemShelf {
        -String slotCode
        -Item item
        -int quantity
        +isAvailable() boolean
        +decrementQuantity()
    }

    class Item {
        -String name
        -int price
        -ItemType type
    }

    class CashInventory {
        -Map~Denomination, Integer~ cashMap
        +addCash(Denomination, int count)
        +hasSufficientChange(int amount) boolean
        +getChange(int amount) List~Denomination~
    }

    class Denomination {
        <<enumeration>>
        ONE(1)
        FIVE(5)
        TEN(10)
        TWENTY_FIVE(25)
        HUNDRED(100)
    }

    VendingMachine *-- Inventory
    VendingMachine *-- CashInventory
    VendingMachine o-- VendingMachineState
    VendingMachineState <|.. IdleState
    VendingMachineState <|.. HasMoneyState
    VendingMachineState <|.. DispensingState
    Inventory *-- ItemShelf
    ItemShelf o-- Item
    CashInventory ..> Denomination
```

### 4.3 Sequence Diagram (Happy Path)
```mermaid
sequenceDiagram
    actor User
    participant VM as VendingMachine
    participant State as CurrentState
    participant Inv as Inventory
    participant Cash as CashInventory

    User->>VM: insertCash(TWENTY_FIVE)
    VM->>State: insertCash(VM, TWENTY_FIVE)
    Note over State: Transitions from IdleState to HasMoneyState
    State->>VM: addBalance(25)
    State->>VM: setState(HasMoneyState)

    User->>VM: selectProduct("A1")
    VM->>State: selectProduct(VM, "A1")
    State->>Inv: isAvailable("A1")
    Inv-->>State: true (Price: 20)
    State->>Cash: hasSufficientChange(5)
    Cash-->>State: true
    State->>VM: setState(DispensingState)
    State->>VM: dispenseProduct()

    VM->>State: dispenseProduct(VM)
    State->>Inv: deductItem("A1")
    State->>Cash: getChange(5)
    Cash-->>User: Dispense Change (5)
    State-->>User: Dispense Item ("A1")
    State->>VM: resetBalance()
    State->>VM: setState(IdleState)
```

---

## 💻 5. Detailed Class Design & Pseudocode

Below is language-agnostic, clean Object-Oriented pseudocode (Java/C# style) that you can easily write during an interview.

### 5.1 Enums & Models
```java
public enum ItemType {
    SODA, CHIPS, CHOCOLATE, WATER
}

public enum Denomination {
    ONE(1), FIVE(5), TEN(10), TWENTY_FIVE(25), FIFTY(50), HUNDRED(100);

    public final int value;
    Denomination(int value) { this.value = value; }
}

public class Item {
    private String name;
    private int price;
    private ItemType type;

    public Item(String name, int price, ItemType type) {
        this.name = name;
        this.price = price;
        this.type = type;
    }

    public int getPrice() { return price; }
    public String getName() { return name; }
}

public class ItemShelf {
    private String slotCode;
    private Item item;
    private int quantity;

    public ItemShelf(String slotCode, Item item, int quantity) {
        this.slotCode = slotCode;
        this.item = item;
        this.quantity = quantity;
    }

    public boolean isAvailable() { return quantity > 0 && item != null; }
    
    public void decrementQuantity() {
        if (quantity <= 0) throw new IllegalStateException("Item out of stock!");
        quantity--;
    }

    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }
}
```

### 5.2 Inventory & Cash Management
```java
public class Inventory {
    private Map<String, ItemShelf> shelves = new HashMap<>();

    public void addShelf(String slotCode, Item item, int quantity) {
        shelves.put(slotCode, new ItemShelf(slotCode, item, quantity));
    }

    public Item getItem(String slotCode) {
        ItemShelf shelf = shelves.get(slotCode);
        if (shelf == null) throw new IllegalArgumentException("Invalid Slot Code: " + slotCode);
        if (!shelf.isAvailable()) throw new IllegalStateException("Item is Sold Out!");
        return shelf.getItem();
    }

    public void deductItem(String slotCode) {
        shelves.get(slotCode).decrementQuantity();
    }
}

public class CashInventory {
    // TreeMap sorted in descending order for Greedy Change Calculation
    private Map<Denomination, Integer> cashRegister = new TreeMap<>(Collections.reverseOrder());

    public CashInventory() {
        for (Denomination d : Denomination.values()) {
            cashRegister.put(d, 0);
        }
    }

    public void addCash(Denomination d, int count) {
        cashRegister.put(d, cashRegister.getOrDefault(d, 0) + count);
    }

    public List<Denomination> getChange(int amountNeeded) {
        List<Denomination> change = new ArrayList<>();
        Map<Denomination, Integer> tempRegister = new TreeMap<>(cashRegister);

        int remaining = amountNeeded;
        for (Map.Entry<Denomination, Integer> entry : tempRegister.entrySet()) {
            Denomination d = entry.getKey();
            int availableCount = entry.getValue();

            while (remaining >= d.value && availableCount > 0) {
                remaining -= d.value;
                availableCount--;
                change.add(d);
            }
        }

        if (remaining > 0) {
            throw new IllegalStateException("Insufficient change in the machine!");
        }

        // Commit deductions to actual cash register
        for (Denomination d : change) {
            cashRegister.put(d, cashRegister.get(d) - 1);
        }

        return change;
    }
}
```

### 5.3 State Interface & Implementations
```java
public interface VendingMachineState {
    void insertCash(VendingMachine machine, Denomination denomination);
    void selectProduct(VendingMachine machine, String slotCode);
    void dispenseProduct(VendingMachine machine);
    List<Denomination> cancelTransaction(VendingMachine machine);
}

// 1. IDLE STATE
public class IdleState implements VendingMachineState {
    @Override
    public void insertCash(VendingMachine machine, Denomination denomination) {
        System.out.println("Cash inserted: " + denomination.value);
        machine.addBalance(denomination);
        machine.setState(new HasMoneyState());
    }

    @Override
    public void selectProduct(VendingMachine machine, String slotCode) {
        throw new IllegalStateException("Please insert cash first!");
    }

    @Override
    public void dispenseProduct(VendingMachine machine) {
        throw new IllegalStateException("Cannot dispense in Idle state.");
    }

    @Override
    public List<Denomination> cancelTransaction(VendingMachine machine) {
        throw new IllegalStateException("No active transaction to cancel.");
    }
}

// 2. HAS MONEY STATE
public class HasMoneyState implements VendingMachineState {
    @Override
    public void insertCash(VendingMachine machine, Denomination denomination) {
        System.out.println("Additional cash inserted: " + denomination.value);
        machine.addBalance(denomination);
    }

    @Override
    public void selectProduct(VendingMachine machine, String slotCode) {
        Item item = machine.getInventory().getItem(slotCode);

        if (machine.getCurrentBalance() < item.getPrice()) {
            throw new IllegalStateException("Insufficient funds! Item price: " 
                + item.getPrice() + ", Balance: " + machine.getCurrentBalance());
        }

        machine.setSelectedSlot(slotCode);
        machine.setState(new DispensingState());
        machine.dispenseProduct(); // Automatically trigger dispense
    }

    @Override
    public void dispenseProduct(VendingMachine machine) {
        throw new IllegalStateException("Please select a product first.");
    }

    @Override
    public List<Denomination> cancelTransaction(VendingMachine machine) {
        System.out.println("Transaction cancelled. Refunding: " + machine.getCurrentBalance());
        List<Denomination> refund = machine.getCashInventory().getChange(machine.getCurrentBalance());
        machine.resetTransaction();
        machine.setState(new IdleState());
        return refund;
    }
}

// 3. DISPENSING STATE
public class DispensingState implements VendingMachineState {
    @Override
    public void insertCash(VendingMachine machine, Denomination denomination) {
        throw new IllegalStateException("Wait! Currently dispensing product.");
    }

    @Override
    public void selectProduct(VendingMachine machine, String slotCode) {
        throw new IllegalStateException("Product already selected and dispensing.");
    }

    @Override
    public void dispenseProduct(VendingMachine machine) {
        String slotCode = machine.getSelectedSlot();
        Item item = machine.getInventory().getItem(slotCode);
        int changeRequired = machine.getCurrentBalance() - item.getPrice();

        try {
            // 1. Validate & Fetch Change First (Atomicity Check)
            List<Denomination> change = new ArrayList<>();
            if (changeRequired > 0) {
                change = machine.getCashInventory().getChange(changeRequired);
            }

            // 2. Deduct Item from Inventory
            machine.getInventory().deductItem(slotCode);

            // 3. Hardware Output Simulation
            System.out.println("Dispensing Item: " + item.getName());
            if (!change.isEmpty()) {
                System.out.println("Dispensing Change: " + change);
            }

        } catch (IllegalStateException e) {
            // Rollback if change isn't available
            System.out.println("Error: " + e.getMessage() + ". Refunding full balance.");
            machine.getCashInventory().getChange(machine.getCurrentBalance());
        } finally {
            machine.resetTransaction();
            machine.setState(new IdleState());
        }
    }

    @Override
    public List<Denomination> cancelTransaction(VendingMachine machine) {
        throw new IllegalStateException("Cannot cancel while dispensing is in progress!");
    }
}
```

### 5.4 Main Context Class (`VendingMachine`)
```java
public class VendingMachine {
    private static volatile VendingMachine instance;

    private VendingMachineState currentState;
    private Inventory inventory;
    private CashInventory cashInventory;
    private int currentBalance;
    private String selectedSlot;

    private VendingMachine() {
        this.currentState = new IdleState();
        this.inventory = new Inventory();
        this.cashInventory = new CashInventory();
        this.currentBalance = 0;
    }

    public static VendingMachine getInstance() {
        if (instance == null) {
            synchronized (VendingMachine.class) {
                if (instance == null) {
                    instance = new VendingMachine();
                }
            }
        }
        return instance;
    }

    // Delegated State Actions
    public synchronized void insertCash(Denomination denomination) {
        currentState.insertCash(this, denomination);
    }

    public synchronized void selectProduct(String slotCode) {
        currentState.selectProduct(this, slotCode);
    }

    public synchronized void dispenseProduct() {
        currentState.dispenseProduct(this);
    }

    public synchronized List<Denomination> cancelTransaction() {
        return currentState.cancelTransaction(this);
    }

    // Helper State Mutators
    public void addBalance(Denomination d) {
        this.currentBalance += d.value;
        this.cashInventory.addCash(d, 1);
    }

    public void resetTransaction() {
        this.currentBalance = 0;
        this.selectedSlot = null;
    }

    // Getters and Setters
    public void setState(VendingMachineState state) { this.currentState = state; }
    public Inventory getInventory() { return inventory; }
    public CashInventory getCashInventory() { return cashInventory; }
    public int getCurrentBalance() { return currentBalance; }
    public String getSelectedSlot() { return selectedSlot; }
    public void setSelectedSlot(String slot) { this.selectedSlot = slot; }
}
```

---

## 🧮 6. Change Calculation Algorithm

In interviews, interviewers often probe how `getChange(int amount)` works under the hood.

### Approach 1: Greedy Algorithm (Standard Currency)
* **How it works:** Pick the largest available denomination that is $\le$ remaining amount, subtract it, and repeat.
* **Time Complexity:** $O(N)$ where $N$ is the number of coins dispensed.
* **Caveat:** Works for canonical coin systems (like US Dollars or Indian Rupees: $1, 5, 10, 25$), but fails if arbitrary denominations exist or when specific coins run out (e.g., needing $30$ when you have one $20$ and three $10$s, where picking $20$ leaves $10$ with no $10$s left if $20$ was chosen instead of three $10$s).

### Approach 2: Backtracking / Dynamic Programming (Bounded Coin Change)
* **How it works:** Treats the cash register as a **Bounded Knapsack / Coin Change problem** where each coin $c_i$ has a maximum count $k_i$.
* **Formula:** Find minimum coins to form target sum $S$:
  $$dp[s] = \min(dp[s], dp[s - c_i] + 1)$$
* **Why mention it:** Mentioning the edge case where Greedy fails due to depleted denominations earns strong bonus points in senior LLD interviews.

---

## ⚠️ 7. Exception Handling & Edge Cases

Always list custom exceptions during an interview to demonstrate production readiness:

1. `SoldOutException`: User selects a slot where `quantity == 0`.
2. `InsufficientFundsException`: `currentBalance < item.getPrice()`.
3. `NotSufficientChangeException`: Machine has the item, user paid enough, but the cash register lacks exact coins to return change.
4. `InvalidSlotException`: User enters `Z9`, which doesn't exist.
5. `HardwareFailureException`: Item gets stuck in the coil (detected via drop sensor). Must trigger an automatic refund and mark the slot/machine unavailable.

---

## 🔒 8. Concurrency & Thread Safety

Even though a physical vending machine has one keypad, software simulations and cloud-connected vending machines (e.g., reserving an item via mobile app while someone stands at the kiosk) face race conditions:

1. **Method Synchronization:** Add `synchronized` or `ReentrantLock` on state-mutating methods in `VendingMachine` (`insertCash`, `selectProduct`, `cancelTransaction`).
2. **Atomic Inventory Updates:** Ensure checking stock and decrementing stock happen inside a critical section so two requests cannot buy the last item simultaneously.
3. **Thread-Safe Singleton:** Use Double-Checked Locking (`volatile` instance) for `VendingMachine.getInstance()`.

---

## 🎯 9. Top Interview Questions & Answers

### Q1: Why use the State Design Pattern instead of simple `if-else` checks?
**Answer:**
1. **Open/Closed Principle (OCP):** Adding a new state (e.g., `MaintenanceState` or `CardVerificationState`) only requires creating a new class implementing `VendingMachineState`, without modifying existing tested states.
2. **Single Responsibility Principle (SRP):** Each state class encapsulates its own transition rules and error messages, preventing `VendingMachine` from becoming a bloated 1,000-line God class.

### Q2: Should `selectProduct` come before `insertCash`, or `insertCash` before `selectProduct`?
**Answer:**
In modern machines, users can either check the price first or insert money first. In our design:
* Each slot displays its price physically/digitally.
* The user inserts cash (`IdleState` $\rightarrow$ `HasMoneyState`), and once ready, selects the product (`HasMoneyState` $\rightarrow$ `DispensingState`).
* *Alternative:* If the interviewer prefers selecting the product *first*, you can transition `IdleState` $\rightarrow$ `ProductSelectedState` $\rightarrow$ `PaymentState` $\rightarrow$ `DispensingState`. Both are valid as long as you clarify requirements upfront!

### Q3: How would you extend this design to support Credit Cards and UPI / QR Codes?
**Answer:**
Introduce the **Strategy Pattern** via a `PaymentStrategy` interface:
* Instead of `insertCash(Denomination)` directly mutating `CashInventory`, create a `PaymentProcessor` interface.
* For **Cash**, it tracks physical coins and uses `CashInventory` for change.
* For **Card / UPI**, `selectProduct()` generates a payment request for the exact `item.getPrice()`. Since digital payments charge the exact amount, `changeRequired` is always $0$, bypassing `CashInventory` completely.

### Q4: How do you handle a scenario where the item gets physically stuck while dispensing?
**Answer:**
In `DispensingState`, the hardware controller uses an infrared drop-sensor in the delivery chute.
1. `hardware.triggerCoil(slotCode)` runs.
2. Wait for `sensor.detectDrop(timeout = 5 seconds)`.
3. If `false`, mark that `ItemShelf` as defective/blocked, do **not** deduct inventory, and trigger `cancelTransaction()` to refund the user's balance.

### Q5: Can State objects be Singletons / Flyweights?
**Answer:**
Yes! Because our `IdleState`, `HasMoneyState`, and `DispensingState` classes do not store any instance variables (all context is stored in `VendingMachine` and passed via method arguments), we can instantiate them once as static constants and reuse them across transitions to prevent unnecessary garbage collection.