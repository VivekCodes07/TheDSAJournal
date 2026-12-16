# Lesson 12: Nested Classes in Java

## What Am I Going to Study?

By the end of this lesson, I should understand how Java allows one class to be declared inside another class, why this feature exists, and how to use it correctly.

### Part 1 — Understanding Nested Classes
1. What is a nested class?
2. Why do we need nested classes?
3. Nested class vs top-level class.
4. The four types of nested classes.

### Part 2 — Understanding Each Type
5. Static Nested Class
6. Member Inner Class
7. Local Inner Class
8. Anonymous Inner Class

### Part 3 — Accessing Members
9. Accessing outer class fields and methods.
10. Accessing private members.
11. Static vs non-static member access.
12. Accessing local variables.
13. Using `OuterClass.this`.
14. Understanding object creation and references.

### Part 4 — Important Java Concepts
15. Access modifiers in nested classes.
16. Constructors and nested classes.
17. Static members inside inner classes.
18. Nested classes and encapsulation.
19. Common mistakes and best practices.

---

# 1. What Is a Nested Class?

A **nested class** is a class declared inside another class or interface.

The class containing the nested class is called the **Outer Class**, and the class declared inside it is called the **Nested Class**.

```java
class Outer {

    class Inner {
        // Nested class
    }
}
```

Here:
- `Outer` is the outer class.
- `Inner` is the nested class.

A nested class is useful when one class is closely related to another and does not need to exist independently.

## Why Do We Need Nested Classes?

Imagine creating a `Student` class.

A student has personal information and an address. The address is closely related to the student, so we can place the `Address` class inside `Student`.

```java
class Student {

    private String name;

    class Address {
        private String city;
    }
}
```

This keeps related classes together and makes the relationship clear.

**Important:** A nested class is still a separate class. It does not mean that its objects automatically become part of the outer object's memory.

---

# 2. Types of Nested Classes

Java provides four commonly studied types of nested classes.

| Type | Declared inside | Requires outer object to create? |
|---|---|---|
| Static Nested Class | Class | No |
| Member Inner Class | Class | Yes |
| Local Inner Class | Method/block | No separate outer-object syntax |
| Anonymous Inner Class | Expression/block | Depends on enclosing context |

The most important distinction is whether the nested class is `static` or non-static.

- A **static nested class** belongs to the outer class itself.
- A **non-static inner class** is associated with an instance of the outer class.

---

# 3. Static Nested Class

A static nested class is a class declared inside another class using the `static` keyword.

```java
class BankAccount {

    private static String bankName = "State Bank";

    private double balance = 5000;

    static class AccountRules {

        void displayRules() {
            System.out.println(bankName);
        }
    }
}
```

### What Is Happening?

1. `AccountRules` is declared using `static`.
2. It can directly access the outer class's static members.
3. It cannot directly access the outer class's non-static members because those members belong to an object.
4. It does not require a `BankAccount` object to be created.

### Creating Its Object

```java
BankAccount.AccountRules rules =
        new BankAccount.AccountRules();

rules.displayRules();
```

Notice that we use the outer class name, not an outer object.

### Can a Static Nested Class Access Non-Static Members?

Not directly.

```java
class BankAccount {

    private double balance = 5000;

    static class AccountRules {

        void displayBalance() {
            // System.out.println(balance); // Error
        }
    }
}
```

**Why?**

`balance` belongs to a particular `BankAccount` object. But a static nested class can exist without any `BankAccount` object.

However, it can access non-static members through an explicitly provided object:

```java
class BankAccount {

    private double balance = 5000;

    static class AccountRules {

        void displayBalance(BankAccount account) {
            System.out.println(account.balance);
        }
    }
}
```

Here, `account.balance` works because we have provided the required outer object.

**Remember:** Static nested classes can access all static members directly, but non-static members require an object reference.

---

# 4. Member Inner Class

A member inner class is a non-static class declared directly inside another class.

```java
class Student {

    private String name = "Rahul";
    private int rollNumber = 101;

    class Address {

        private String city;
        private String state;

        Address(String city, String state) {
            this.city = city;
            this.state = state;
        }

        void displayAddress() {
            System.out.println(name);
            System.out.println(rollNumber);
            System.out.println(city);
            System.out.println(state);
        }
    }
}
```

### What Is Happening?

1. `Address` is declared inside `Student`.
2. `Address` is non-static.
3. It has access to the outer object's instance members.
4. It can directly access even the outer class's private fields and methods.
5. It is associated with a particular `Student` object.

### Creating Its Object

```java
Student student = new Student();

Student.Address address =
        student.new Address("Koderma", "Jharkhand");

address.displayAddress();
```

Understand this syntax carefully:

`student.new Address(...)`

We first need a `Student` object because every `Address` inner object is associated with an enclosing `Student` object.

### Accessing Outer Class Members

A member inner class can access:

- Outer class instance variables.
- Outer class instance methods.
- Outer class static variables.
- Outer class static methods.
- Outer class private members.

Example:

```java
class Student {

    private String name = "Rahul";

    private void study() {
        System.out.println("Student is studying");
    }

    class Address {

        void display() {
            System.out.println(name);
            study();
        }
    }
}
```

Both `name` and `study()` are private, but the inner class can access them.

### What If Both Classes Have Members With the Same Name?

Use `OuterClass.this` to refer to the enclosing outer object.

```java
class Student {

    private String name = "Rahul";

    class Address {

        private String name = "Punjab";

        void display() {
            System.out.println(name);
            System.out.println(Student.this.name);
        }
    }
}
```

Output:

```text
Punjab
Rahul
```

- `name` refers to the inner class's field.
- `Student.this.name` refers to the outer object's field.

**Remember:** `OuterClass.this` gives you the current enclosing outer object.

---

# 5. Local Inner Class

A local inner class is a class declared inside a method, constructor, or block.

It is accessible only within the block in which it is declared.

```java
class Payment {

    void processPayment() {

        String transactionId = "TXN101";

        class PaymentReceipt {

            void printReceipt() {
                System.out.println("Payment successful");
                System.out.println(transactionId);
            }
        }

        PaymentReceipt receipt = new PaymentReceipt();
        receipt.printReceipt();
    }
}
```

### What Is Happening?

1. `PaymentReceipt` is declared inside `processPayment()`.
2. It can be used only inside `processPayment()`.
3. It can access the local variable `transactionId`.
4. It can also access accessible members of the enclosing `Payment` object.
5. Its object must be created within the method or block where it is declared.

### Important Rule: Local Variables Must Be Final or Effectively Final

A local inner class can access a local variable only when that variable is `final` or effectively final.

**Effectively final** means the variable is not declared `final`, but its value is never changed after initialization.

Valid:

```java
void processPayment() {

    int amount = 500;

    class Receipt {
        void display() {
            System.out.println(amount);
        }
    }
}
```

Invalid:

```java
void processPayment() {

    int amount = 500;
    amount = 1000;

    class Receipt {
        void display() {
            // System.out.println(amount); // Error
        }
    }
}
```

Why?

Java requires captured local variables to remain unchanged, so the local class cannot observe unexpected changes to them.

**Remember:** Local inner classes have limited scope and can access final or effectively final local variables.

---

# 6. Anonymous Inner Class

An anonymous inner class is a class without a name.

It is declared and instantiated in a single expression, usually when we need a one-time implementation of an interface or an extension of a class.

### Example: Notification

```java
interface Notification {

    void send();
}
```

```java
class Main {

    public static void main(String[] args) {

        Notification notification = new Notification() {

            @Override
            public void send() {
                System.out.println("Sending email notification");
            }
        };

        notification.send();
    }
}
```

### What Is Happening?

1. `Notification` is an interface.
2. We create an implementation without writing a separate named class.
3. The anonymous class provides the implementation of `send()`.
4. Java creates an object of that anonymous class immediately.
5. We store the object in a `Notification` reference.

### Important Points

- An anonymous class has no class name.
- It is declared and instantiated together.
- It can implement one interface or extend one class.
- It must implement the required abstract methods.
- It cannot declare an explicit constructor because it has no name.
- It can access accessible members of its enclosing class.
- It can access final or effectively final local variables.

**Remember:** Use an anonymous class when you need a small, one-time implementation.

---

# 7. Member Access Rules — The Most Important Section

Understanding which members can be accessed is essential for working confidently with nested classes.

First, remember the two categories of members:

| Member | Belongs to |
|---|---|
| Static variable/method | Class |
| Instance variable/method | Object |

Now understand how each nested class accesses them.

## 7.1 Accessing Outer Class Members

| Outer class member | Static nested class | Member inner class |
|---|---|---|
| Static variable | Directly | Directly |
| Static method | Directly | Directly |
| Instance variable | Through outer object | Directly |
| Instance method | Through outer object | Directly |
| Private static member | Directly | Directly |
| Private instance member | Through outer object | Directly |

The same access principle applies to private members: `private` does not prevent a nested class from accessing members of its enclosing class.

### Example

```java
class Outer {

    private static int staticValue = 10;
    private int instanceValue = 20;

    static class Nested {

        void display(Outer object) {

            System.out.println(staticValue);
            System.out.println(object.instanceValue);
        }
    }

    class Inner {

        void display() {

            System.out.println(staticValue);
            System.out.println(instanceValue);
        }
    }
}
```

Why does this work?

- `staticValue` belongs to the class, so both nested classes can access it directly.
- `instanceValue` belongs to an object.
- `Inner` already has an enclosing `Outer` object.
- `Nested` does not have an enclosing `Outer` object, so we pass one explicitly.

## 7.2 Can the Outer Class Access Private Members of a Nested Class?

Yes.

Java allows the enclosing class and its nested classes to access each other's private members.

```java
class Outer {

    class Inner {

        private int value = 100;
    }

    void display() {

        Inner inner = new Inner();

        System.out.println(inner.value);
    }
}
```

The outer class can access `inner.value`, even though it is private.

**Important:** This special access relationship is between the enclosing class and its nested classes. It does not mean every unrelated class can access their private members.

---

# 8. Local and Anonymous Class Access Rules

Local and anonymous classes follow additional rules because they are declared inside methods or blocks.

They can access:

1. Their own members.
2. Accessible members of the enclosing class.
3. Local variables that are final or effectively final.
4. Method parameters that are final or effectively final.

Example:

```java
class Demo {

    private String message = "Hello";

    void display() {

        int number = 10;

        class Local {

            void print() {
                System.out.println(message);
                System.out.println(number);
            }
        }

        new Local().print();
    }
}
```

Both `message` and `number` are accessible.

- `message` is an instance field of the enclosing object.
- `number` is a local variable that is effectively final.

---

# 9. Constructors in Nested Classes

Nested classes can have constructors just like normal classes, except anonymous classes.

### Static Nested Class

```java
class Outer {

    static class Nested {

        Nested() {
            System.out.println("Nested constructor");
        }
    }
}
```

Creation:

```java
Outer.Nested object = new Outer.Nested();
```

### Member Inner Class

```java
class Outer {

    class Inner {

        Inner() {
            System.out.println("Inner constructor");
        }
    }
}
```

Creation:

```java
Outer outer = new Outer();
Outer.Inner inner = outer.new Inner();
```

### Local Inner Class

A local inner class can also have a constructor.

```java
void display() {

    class Local {

        Local() {
            System.out.println("Local constructor");
        }
    }

    Local object = new Local();
}
```

### Anonymous Inner Class

An anonymous class cannot declare an explicit constructor because it has no class name.

However, the constructor of its superclass is invoked, or an appropriate interface implementation object is created.

---

# 10. Can Inner Classes Have Static Members?

A common misconception is that inner classes cannot contain static members.

Modern Java allows static members in inner classes. This restriction was relaxed in Java 16.

For example:

```java
class Outer {

    class Inner {

        static int count = 10;

        static void display() {
            System.out.println(count);
        }
    }
}
```

This is valid in Java 16 and later.

**For practical learning:** Remember that a member inner class is non-static, but modern Java does allow it to declare static members.

---

# 11. Access Modifiers in Nested Classes

Nested classes can use access modifiers.

| Modifier | Meaning |
|---|---|
| `public` | Accessible wherever the containing class is accessible |
| `protected` | Accessible within the package and through subclass access rules |
| `default` | Accessible within the same package |
| `private` | Accessible only within the enclosing top-level class and its nested classes |

Example:

```java
class Outer {

    private class PrivateInner {
    }

    public static class PublicNested {
    }
}
```

Important distinction:

- A member nested class can have access modifiers.
- A local class cannot be declared `public`, `private`, or `protected`.
- A top-level class also cannot be declared `private` or `protected`.

---

# 12. Nested Classes and Encapsulation

Nested classes can help organize code and protect implementation details.

For example, Java commonly uses a private static nested class when an implementation detail should remain hidden from other classes.

```java
class Computer {

    private static class Processor {

        void start() {
            System.out.println("Processor started");
        }
    }

    void startComputer() {

        Processor processor = new Processor();
        processor.start();
    }
}
```

Here:

- `Processor` is hidden from unrelated classes.
- `Computer` controls how it is used.
- The implementation stays close to the class that owns it.

This is one practical reason to use private nested classes.

---

# 13. Nested Class vs Inner Class

These terms are related but not identical.

**Nested Class:** Any class declared inside another class.

**Inner Class:** A non-static nested class.

Therefore:

- Static nested class is not an inner class.
- Member inner class is an inner class.
- Local inner class is an inner class.
- Anonymous inner class is commonly used as a syllabus term for anonymous classes declared in an enclosing context.

---

# 14. Object Creation Syntax — Quick Revision

| Type | Object creation |
|---|---|
| Static Nested Class | `Outer.Nested obj = new Outer.Nested();` |
| Member Inner Class | `Outer.Inner obj = outer.new Inner();` |
| Local Inner Class | `Local obj = new Local();` inside its declaring scope |
| Anonymous Inner Class | `Interface obj = new Interface() { ... };` |

Understand the difference:

- `new Outer.Nested()` does not require an outer object.
- `outer.new Inner()` requires an existing outer object.
- Local classes are created only inside their declared scope.
- Anonymous classes are instantiated at the point where they are declared.

---

# 15. When Should I Use Each Type?

| Type | Use when |
|---|---|
| Static Nested Class | The helper class belongs logically to the outer class but does not need its object state. |
| Member Inner Class | The nested class needs access to a particular outer object's data. |
| Local Inner Class | A helper class is needed only inside one method or block. |
| Anonymous Inner Class | A one-time implementation or customization is required. |

Do not use nested classes just to reduce the number of Java files. Use them when the relationship between the classes makes the code easier to understand and maintain.

---

# 16. Common Mistakes

1. **Creating a member inner class without an outer object**

   Incorrect:
   ```java
   Outer.Inner obj = new Outer.Inner();
   ```

   Correct:
   ```java
   Outer outer = new Outer();
   Outer.Inner obj = outer.new Inner();
   ```

2. **Accessing an outer instance variable directly from a static nested class**

   A static nested class needs an explicit outer object to access instance members.

3. **Assuming private members cannot be accessed by nested classes**

   Nested classes and their enclosing class can access each other's private members.

4. **Modifying a local variable captured by a local or anonymous class**

   Captured local variables must be final or effectively final.

5. **Confusing static nested classes with inner classes**

   A static nested class does not require an enclosing object.

6. **Trying to declare a constructor in an anonymous class**

   Anonymous classes have no name, so they cannot declare an explicit constructor.

---

# 17. Self-Check Questions

Before completing this lesson, I should be able to answer these without looking at the README.

1. What is a nested class?
2. What are the four types of nested classes?
3. What is the difference between a static nested class and a member inner class?
4. Why does a member inner class require an outer object?
5. Can an inner class access private members of its outer class?
6. Can an outer class access private members of its nested class?
7. Can a static nested class directly access an outer instance variable?
8. What is the purpose of `OuterClass.this`?
9. What is an effectively final variable?
10. Why can a local class access only final or effectively final local variables?
11. Can a local inner class have a constructor?
12. Can an anonymous class have an explicit constructor?
13. Can inner classes contain static members in modern Java?
14. What is the difference between a nested class and an inner class?
15. When should I use each type?

---

# 18. Lesson File Structure

```text
L12_NestedClasses/
│
├── README.md
│
├── C01_StaticNestedClass.java
│
├── C02_InnerClass.java
│
├── C03_LocalInnerClass.java
│
└── C04_AnonymousInnerClass.java
```

Each file should demonstrate one type of nested class with a simple, practical example.

---

# Final Mental Model

Remember these four ideas:

- **Static Nested Class:** Belongs to the outer class; no outer object is required.
- **Member Inner Class:** Belongs to an outer object; can directly access its instance members.
- **Local Inner Class:** Exists only within its declaring method or block.
- **Anonymous Inner Class:** An unnamed class declared and instantiated in one expression.

The most important concept is understanding the relationship between a nested class and its enclosing class, especially how that relationship affects object creation and member access.

If I understand these rules, I can confidently read, write, and maintain Java code that uses nested classes.