# Student Records and Banking Assignment

Name:BRIAN NTHAVI  
Registration number:25311351002  

 Question 1: Synchronized bank account and applet

Introduction

A bank account shared by concurrent threads must protect its balance from
inconsistent updates. This solution models the account as a synchronized
object, uses a checked exception to reject withdrawals that exceed a fixed
limit, and coordinates temporary shortages with Java's wait-notify mechanism.
A depositor thread and a withdrawer thread then demonstrate concurrent
transactions. The applet portion reads account and bank names from HTML
parameters; it is included as a legacy Java 8 example because modern Java
runtimes no longer support applets.

Body

The `BankAccount` class should keep the balance private and modify it only
through synchronized methods. Synchronization makes each balance update
atomic with respect to other threads using the same account monitor. A
user-defined checked `InsufficientFundsException` reports a withdrawal that
exceeds the account's allowed per-transaction limit of MWK 500,000. A
temporary shortage is different: if a valid withdrawal is greater than the
current balance, the withdrawer waits for a deposit rather than treating the
request as permanently invalid.

```java
public synchronized void withdraw(double amount)
        throws InsufficientFundsException, InterruptedException {
    if (amount <= 0 || amount > 500_000) {
        throw new InsufficientFundsException("Withdrawal exceeds the allowed limit.");
    }
    while (balance < amount) {
        wait();
    }
    balance -= amount;
    System.out.println("Withdrew MWK " + amount + "; balance: MWK " + balance);
}
```

The `while` condition is important: after `wait()` returns, the account checks
the balance again before withdrawing. `wait()` releases the account monitor,
allowing the depositor to enter its synchronized `deposit` method. Once the
deposit has been added, `notifyAll()` wakes waiting withdrawers so they can
recheck the condition.

```java
public synchronized void deposit(double amount) {
    if (amount <= 0) {
        throw new IllegalArgumentException("Deposit must be positive.");
    }
    balance += amount;
    System.out.println("Deposited MWK " + amount + "; balance: MWK " + balance);
    notifyAll();
}
```

The checked exception is declared separately and extends `Exception`, which
requires callers to catch it or declare it:

```java
public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
```

The program reads the holder's name and opening balance from a `Scanner`.
Invalid numeric input is caught as an `InputMismatchException`; a `finally`
block displays a closing message and closes the scanner. The account is then
shared by two different thread types: a depositor extends `Thread`, while a
withdrawer implements `Runnable`. Each performs at least five transactions,
pauses briefly with `Thread.sleep()`, and handles interruption without
silently continuing. The main thread assigns different priorities and calls
`join()` on both workers before printing the final balance. Priorities are
scheduling hints, not a guarantee of which thread runs first.

```java
Scanner input = new Scanner(System.in);
try {
    String holder = input.nextLine();
    double openingBalance = input.nextDouble();
} catch (InputMismatchException exception) {
    System.out.println("Enter a valid opening balance.");
} finally {
    System.out.println("Bank session closed.");
    input.close();
}
```

The worker classes can be started and joined as follows; their `run()` methods
perform the required repeated transactions and short sleeps:

```java
Thread depositor = new Depositor(account);
Thread withdrawer = new Thread(new Withdrawer(account));
depositor.setPriority(Thread.MAX_PRIORITY);
withdrawer.setPriority(Thread.NORM_PRIORITY);
depositor.start();
withdrawer.start();
depositor.join();
withdrawer.join();
System.out.println("Final balance: MWK " + account.getBalance());
```

When a withdrawal must wait, the account's synchronized `wait()`/`notifyAll()`
methods provide coordination without busy-waiting. Transaction values should
be selected so that the depositor's finite set of deposits can eventually
cover the valid withdrawals; otherwise a waiting withdrawer could wait
indefinitely.

The `BankApplet` reads the supplied values using `getParameter()` in `init()`
and renders them in `paint()`. The remaining lifecycle methods can be
overridden to observe start, stop, and destruction:

```java
public void init() {
    holder = getParameter("holder");
    bank = getParameter("bank");
}

public void start() { }
public void stop() { }
public void destroy() { }

public void paint(Graphics g) {
    super.paint(g);
    g.drawString("Account holder: " + holder, 20, 40);
    g.drawString("Bank: " + bank, 20, 65);
}
```

The HTML `<applet>` element supplies matching `<param name="holder">` and
`<param name="bank">` values. Applets are obsolete and unsupported by current
Java releases and browsers; this demonstration must be compiled and run with
JDK 8 and `appletviewer`, as specified in the assignment.

Conclusion

The bank example demonstrates safe access to shared state, checked exception
handling, thread creation, delay and interruption handling, and monitor-based
coordination. Calling `join()` ensures that the displayed final balance
reflects both workers' completed transactions. The applet illustrates HTML
parameter passing and the applet lifecycle, but remains a JDK 8-only legacy
feature rather than a modern deployment option.

Question 2: Student records manager

 Introduction

The Student Records Manager is a Java Swing application for entering and
maintaining a student's name, course, and mark. It generates an ID and
records the date and time when each student is added. The program combines
event-driven user interaction with in-memory collections and text-file
persistence, while reporting invalid marks and file errors to the user.

 Body

The main window provides text fields for the student's name, course, and
mark, alongside Add, Save, Load, Display, and Undo buttons. Each button has
an `ActionListener`; closing the window is handled by a `WindowAdapter`, which
offers to save unsaved changes. Marks must parse as numbers in the range
0–100. A non-numeric or out-of-range value is reported rather than stored.

Records are held in an `ArrayList<Student>`. Each new record receives a
random ID that is checked against existing IDs, and its timestamp is obtained
from a `GregorianCalendar`:

```java
GregorianCalendar calendar = new GregorianCalendar();
Date addedAt = calendar.getTime();
String id = idGenerator.generateUniqueId(students);
Student student = new Student(id, name, course, mark, addedAt);
students.add(student);
additions.push(student);
```

The `Stack<Student>` records the order of new additions. Undo checks
`empty()`, examines the newest entry with `peek()`, and removes it with
`pop()`. Consequently, it removes the most recently added record first.
Loaded records are not pushed onto this stack, so Undo cannot accidentally
remove a record that was merely loaded from disk.

Display traverses the in-memory list with an `Enumeration` created by
`Collections.enumeration`:

```java
Enumeration<Student> records = Collections.enumeration(students);
while (records.hasMoreElements()) {
    Student student = records.nextElement();
    // Display the ID, name, course, mark, and added date.
}
```

Save writes one comma-separated record per line to `data/students.txt` using
a character stream (`FileWriter`). Before replacing an existing records
file, the program copies its bytes to `data/students.bak` using
`FileInputStream` and `FileOutputStream`. Load reads the text using
`FileReader` and `BufferedReader`, then uses `StringTokenizer` to split each
line and reconstruct the list. The saved fields are ID, name, course,
mark, and the timestamp in milliseconds. Names and courses cannot contain
commas or line breaks because commas delimit the fields.

```java
StringTokenizer fields = new StringTokenizer(line, ",");
String id = fields.nextToken();
String name = fields.nextToken();
String course = fields.nextToken();
double mark = Double.parseDouble(fields.nextToken());
long addedAt = Long.parseLong(fields.nextToken());
```

Malformed records and file operations that fail are reported as
`IOExceptions` with the affected file and line context. The separate console
option, launched with `java -cp out Main --search`, reads a name using
`Scanner`, searches the loaded records, and prints matching details.

Conclusion

The application combines Swing event handling, random unique IDs, timestamps,
`ArrayList` and `Enumeration`, stack-based Undo, and character-stream persistence with a
byte-stream backup. Explicit validation and error messages make invalid
marks and file problems visible. The console search provides an additional
way to find a student's saved record.
