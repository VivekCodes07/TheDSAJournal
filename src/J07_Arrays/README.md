# 🧠 Java Arrays — Teaching Myself from the Memory POV

> **My goal:** I don't want to just know how to write arrays in Java.
> I want to understand what is actually happening when I create an array, access an element, copy an array, pass it to a method, and work with multidimensional arrays.
>
> If I understand the memory model, the syntax becomes easy.

---

# 01. First, Why Do I Even Need an Array?

Let me imagine I have the marks of 5 students.

Without an array, I could do this:

```java
int mark1 = 78;
int mark2 = 85;
int mark3 = 91;
int mark4 = 67;
int mark5 = 88;
```

This works.

But what if I have **10,000 students?**

Am I really going to create:

```text
mark1
mark2
mark3
...
mark10000
```

Obviously not.

So I need a way to say:

> "Java, give me one structure where I can store many values of the same type."

That's what an **array** gives me.

```java
int[] marks = {78, 85, 91, 67, 88};
```

Now I have one array instead of hundreds or thousands of separate variables.

---

# 02. My First Mental Picture of an Array

Whenever I hear **array**, I should imagine a row of boxes.

```text
          marks
            │
            ▼
      ┌────┬────┬────┬────┬────┐
      │ 78 │ 85 │ 91 │ 67 │ 88 │
      └────┴────┴────┴────┴────┘
        0    1    2    3    4
```

Each box contains one value.

Each box has an **index**.

So:

```java
marks[0]   → 78
marks[1]   → 85
marks[2]   → 91
```

The easiest way for me to remember this:

> **Index tells me which box I want.**

---

# 03. Why Does Java Start at 0?

This confused me when I first learned arrays.

Why not:

```text
1, 2, 3, 4, 5
```

Why:

```text
0, 1, 2, 3, 4
```

The memory-friendly way to think about it is:

> The first element is at an offset of **0** from the beginning of the array.

So:

```text
First element  → offset 0
Second element → offset 1
Third element  → offset 2
```

Therefore:

```text
index = position/offset from the beginning
```

I don't need to calculate actual memory addresses myself. The JVM handles that.

I just need to remember:

> **The first index is always 0.**

---

# 04. How Does Java Find an Element in Memory?

I know how to access an element:

```java
int[] numbers = {10, 20, 30, 40, 50};

System.out.println(numbers[3]); // 40
```

But here's a better question:

> How does Java find `numbers[3]` so quickly? Does it start at `10`, then move to `20`, then `30`, and finally reach `40`?

**No. Direct array access does not need to search through the earlier elements.** The key idea is that an array gives the JVM enough information to calculate the location of an element from its index.

## First, Imagine the Array as a Row of Equal-Sized Slots

For understanding indexed access, picture the array's element storage as consecutive slots:

```text
numbers
   │
   ▼
+------+------+------+------+------+
|  10  |  20  |  30  |  40  |  50  |
+------+------+------+------+------+
   0      1      2      3      4      <- indexes
```

Each slot is one position in the array. Because every element has the same declared type, the slots can be treated as equal-sized for this addressing model.

Think of a cinema row: if every seat is the same width, and I know where seat 1 begins, I can calculate where seat 5 is. I don't have to walk past seats 2, 3, and 4 to find it.

## Example 1: Finding `numbers[3]` in an `int[]`

Let's use imaginary addresses to understand the calculation. Suppose:

- The first element's storage begins at address `1000`.
- Each `int` element slot occupies `4 bytes` in this simplified example.

The rule is:

```text
Element Address = Base Address + (Index × Element Size)
```

Now let's calculate the location of index `3`:

```text
Base Address  = 1000
Index         = 3
Element Size  = 4 bytes

Element Address = 1000 + (3 × 4)
                = 1000 + 12
                = 1012
```

So index `3` is located 12 bytes after the start of the element storage.

```text
Imaginary address      Element      Index

1000                   [ 10 ]         0
1004                   [ 20 ]         1
1008                   [ 30 ]         2
1012                   [ 40 ]         3  ◄── numbers[3]
1016                   [ 50 ]         4
```

The addresses are only an illustration. I am learning the calculation, not trying to inspect real JVM addresses.

## Example 2: Why Does the First Index Start at Zero?

Use the same formula, but ask for index `0`:

```text
Element Address = Base Address + (Index × Element Size)
                = 1000 + (0 × 4)
                = 1000
```

There is no extra distance to travel. The first element is at the starting position.

For index `1`, Java's addressing model moves one slot forward. For index `2`, it moves two slots forward:

```text
Index 0 -> 1000 + (0 × 4) = 1000
Index 1 -> 1000 + (1 × 4) = 1004
Index 2 -> 1000 + (2 × 4) = 1008
Index 3 -> 1000 + (3 × 4) = 1012
Index 4 -> 1000 + (4 × 4) = 1016
```

That's the useful intuition behind zero-based indexing:

> **The index counts how many element slots away the requested element is from the first one.**

## Example 3: The Same Idea with a Different Element Size

Imagine a `double[]`. In a simplified example, suppose each element slot takes `8 bytes`:

```java
double[] prices = {19.99, 25.50, 12.75, 40.00};
```

If the first element begins at imaginary address `2000`, then index `2` would be calculated like this:

```text
Element Address = 2000 + (2 × 8)
                = 2016
```

The important part is not memorizing `4` or `8`. The important part is understanding that the index is multiplied by the size of one element slot to calculate the offset.

## Direct Access vs Searching — These Are Not the Same

Look at these two tasks:

**Task A: I already know the index.**

```java
int value = numbers[4];
```

The JVM can calculate the location for index `4` directly. It doesn't need to inspect indexes `0` through `3` first.

**Task B: I know the value, but not its index.**

```java
int target = 50;
int foundIndex = -1;

for (int i = 0; i < numbers.length; i++) {
    if (numbers[i] == target) {
        foundIndex = i;
        break;
    }
}
```

Here, my program checks elements one by one until it finds `50`. That is a search, and in the worst case it may inspect every element.

So remember the difference:

| Operation | What I know | What Java/program must do |
|---|---|---|
| `numbers[4]` | The index | Access that indexed position directly |
| Search for `50` | The value | Check elements until the value is found |

## Why Is Indexed Access O(1)?

The address calculation uses a fixed number of steps: use the starting location, use the index, and calculate the offset. The amount of work for that calculation does not grow with the array's length.

That's why accessing an element by a valid index is described as **O(1), or constant time**:

```java
int first = numbers[0];
int last = numbers[4];
```

Both are direct indexed accesses. The array having 5 elements or 5 million elements does not turn `numbers[4]` into a scan through all the earlier elements.

Java also checks that the index is valid. For example, an array of length `5` has indexes `0` through `4`; trying `numbers[5]` causes an `ArrayIndexOutOfBoundsException`.

### One Important Java Detail

This is a **conceptual model** for understanding array indexing, not a promise that Java exposes raw memory addresses. Java code cannot normally ask for an array's physical base address, and the Java language specification does not guarantee a particular physical memory layout for every JVM. Real array objects also have implementation details such as object headers and alignment.

For a reference-type array such as `String[]`, each array slot holds a **reference** to an object; the referenced `String` object itself is not stored inside that slot as a full object.

I don't need to calculate real addresses in Java. I only need to remember:

> **When I know the index, the JVM can locate that array position directly instead of searching from the beginning.**

### Quick Check — Test My Understanding

Consider:

```java
int[] scores = {65, 72, 88, 91, 79};
```

1. What is the index of `91`?
2. If the base address is `5000` and each element slot is `4 bytes`, what is the illustrative address for `scores[3]`?
3. Does `scores[3]` need to inspect `scores[0]`, `scores[1]`, and `scores[2]` first?
4. If I want to find the index of the value `91` but don't know its index, is that direct access or searching?

**Answers:** `3`; `5012`; no; searching.

If I can explain why those answers are correct, I understand the central idea behind array memory addressing.

# 05. The Most Important Array Rule

Suppose:

```java
int[] numbers = {10, 20, 30, 40, 50};
```

There are **5 elements**.

So:

```java
numbers.length
```

is:

```text
5
```

But the indexes are:

```text
0   1   2   3   4
```

Therefore:

```text
last index = length - 1
```

For this array:

```text
last index = 5 - 1
           = 4
```

So:

```java
numbers[4]
```

is valid.

But:

```java
numbers[5]
```

is invalid.

### I should permanently remember:

> **Size tells me HOW MANY elements exist.**
>
> **Index tells me WHICH element I want.**

---

# 06. `int[] arr` — What Does This Actually Mean?

This is where I need to stop thinking like a beginner.

If I write:

```java
int[] arr;
```

I should NOT think:

> "I created an array."

No.

I only created a **reference variable** capable of referring to an integer array.

At this moment, no array object has been created.

Conceptually:

```text
Stack

arr
 │
 ▼
null
```

So:

```java
int[] arr;
```

means:

> "I have a variable named `arr` that can refer to an `int` array."

---

# 07. Then What Does `new int[5]` Do?

Now I write:

```java
arr = new int[5];
```

Now Java actually creates an array object.

Conceptually:

```text
Stack                         Heap

arr ───────────────────────► [0][0][0][0][0]
```

So I can break:

```java
int[] arr = new int[5];
```

into:

```text
int[]    → what type of array can arr refer to?
arr      → name of my reference variable
new      → create a new object
int[5]   → array containing 5 integers
```

This distinction is VERY important.

---

# 08. The Memory Model I Need to Remember

For learning purposes, I should visualize Java like this:

```text
             JAVA MEMORY

        STACK                HEAP
          │                    │
          │                    │
       arr │─────────────────► │
          │                    ▼
          │              ┌───┬───┬───┬───┐
          │              │ 0 │ 0 │ 0 │ 0 │
          │              └───┴───┴───┴───┘
```

The important thing isn't memorizing every JVM implementation detail.

The important thing is:

> **The variable `arr` refers to an array object.**

So when I write:

```java
arr[2]
```

I'm basically saying:

> "Go to the array referred to by `arr` and give me the element at index 2."

---

# 09. Primitive Variable vs Array Variable

This is where the difference becomes clearer.

If I write:

```java
int age = 20;
```

I can mentally think:

```text
age → 20
```

But:

```java
int[] numbers = {10, 20, 30};
```

is more like:

```text
numbers ─────► [10][20][30]
```

So I need to remember:

> A normal primitive variable stores a primitive value.
>
> An array variable stores a **reference to an array object**.

This is why arrays behave differently from simple `int`, `double`, `char`, etc.

---

# 10. The Biggest "Aha!" Moment — Copying an Array

Suppose I write:

```java
int[] a = {10, 20, 30};

int[] b = a;
```

At first, I might think:

```text
a → [10][20][30]

b → [10][20][30]
```

That would mean two arrays.

But NO.

What actually happens is:

```text
a ─────────┐
           ▼
       [10][20][30]
           ▲
b ─────────┘
```

There is only **one array**.

I have simply made another reference point to the same array.

So I should remember:

> **`b = a` does NOT copy the array.**
>
> **It copies the reference.**

This is one of the most important things about arrays in Java.

---

# 11. Let Me Prove It to Myself

```java
int[] a = {10, 20, 30};

int[] b = a;

b[0] = 999;

System.out.println(a[0]);
```

What will I get?

```text
999
```

Why?

Because:

```text
a ─────────┐
           ▼
       [999][20][30]
           ▲
b ─────────┘
```

I changed the array through `b`.

But `a` is pointing to that **same array**.

Therefore:

```java
a[0]
```

also gives:

```text
999
```

---

# 12. So How Do I Actually Copy an Array?

If I want two separate arrays, I need to create another array object.

For example:

```java
int[] a = {10, 20, 30};

int[] b = new int[3];

for (int i = 0; i < a.length; i++) {
    b[i] = a[i];
}
```

Now:

```text
a ─────► [10][20][30]

b ─────► [10][20][30]
```

Looks the same.

But they're actually **two different objects**.

So:

```java
b[0] = 999;
```

gives:

```text
a ─────► [10][20][30]

b ─────► [999][20][30]
```

Now changing `b` doesn't affect `a`.

Later, I can use:

```java
Arrays.copyOf()
```

or other techniques to make copying easier.

---

# 13. What Happens When I Pass an Array to a Method?

This is another place where the reference model saves me.

Suppose:

```java
static void change(int[] arr) {
    arr[0] = 999;
}
```

And:

```java
int[] numbers = {10, 20, 30};

change(numbers);
```

I should imagine:

```text
main()

numbers ─────────┐
                 ▼
             [10][20][30]
                 ▲
                 │
method()         │
arr ─────────────┘
```

The method gets a **copy of the reference**.

So both references point to the same array.

Therefore:

```java
arr[0] = 999;
```

changes the same array.

---

# 14. Java Is Pass-by-Value

This is important:

> **Java is ALWAYS pass-by-value.**

When I pass an array:

```java
change(numbers);
```

Java passes a **copy of the reference value**.

It does NOT pass the original `numbers` variable itself.

That's why this works:

```java
arr[0] = 999;
```

but this doesn't change what `numbers` refers to:

```java
arr = new int[]{7, 8, 9};
```

---

# 15. The Method Reassignment Trap

Consider:

```java
static void change(int[] arr) {

    arr[0] = 999;

    arr = new int[]{7, 8, 9};

    arr[0] = 1000;
}
```

Suppose:

```java
int[] numbers = {10, 20, 30};

change(numbers);
```

Initially:

```text
numbers ─────┐
             ▼
         [10][20][30]
             ▲
             │
arr ─────────┘
```

After:

```java
arr[0] = 999;
```

we have:

```text
numbers ─────┐
             ▼
         [999][20][30]
             ▲
             │
arr ─────────┘
```

Then:

```java
arr = new int[]{7, 8, 9};
```

Now the method's reference changes:

```text
numbers ─────► [999][20][30]


arr ─────────► [7][8][9]
```

So:

```java
arr[0] = 1000;
```

changes:

```text
[1000][8][9]
```

But `numbers` still points to:

```text
[999][20][30]
```

### My mental rule:

> **Changing the object through the reference affects the object.**
>
> **Changing the reference itself only changes that local reference.**

---

# 16. What If My Array Reference Is `null`?

```java
int[] numbers = null;
```

Now:

```text
numbers ───► null
```

There is no array object.

So this:

```java
numbers[0]
```

makes no sense.

Java throws:

```text
NullPointerException
```

because I'm trying to access something through a reference that points to nothing.

---

# 17. Why Is Array Access So Fast?

I have already seen how base-plus-offset addressing works in Section 04.

When I write:

```java
numbers[4]
```

Java can calculate the element's location using:

```text
Memory Address = Base Address + (Index × Element Size)
```

It doesn't need to search through the earlier elements. That is why accessing an array element by a valid index takes:

```text
O(1) — Constant Time
```

The number of elements in the array does not make this indexed lookup grow linearly. Java still performs an array-bounds check, but the access remains constant-time in the usual array model.

This is one of the reasons arrays are so important in DSA.

---

# 18. But Arrays Have a Weakness

Arrays are fixed-size.

If I create:

```java
int[] numbers = new int[5];
```

I get exactly 5 slots.

I cannot simply make that same array become:

```text
[10][20][30][40][50][60]
```

If I need a bigger array, I need a new array and then copy the data.

That's one reason Java provides structures such as:

```java
ArrayList
```

which can dynamically grow.

So my mental comparison is:

```text
Array
→ fixed size
→ very fast indexed access

ArrayList
→ dynamic size
→ built using array-based ideas internally
```

---

# 19. Now Let's Go One Level Deeper — 2D Arrays

Now that I understand references, multidimensional arrays become MUCH easier.

Suppose I write:

```java
int[][] matrix = {
    {10, 20, 30},
    {40, 50, 60},
    {70, 80, 90}
};
```

I might initially imagine one giant box:

```text
┌────┬────┬────┐
│ 10 │ 20 │ 30 │
├────┼────┼────┤
│ 40 │ 50 │ 60 │
├────┼────┼────┤
│ 70 │ 80 │ 90 │
└────┴────┴────┘
```

That's useful for visualizing the data.

But the **Java memory model** is more interesting.

---

# 20. A 2D Array Is Basically an Array of Arrays

Think:

```text
matrix
   │
   ▼
┌────────┬────────┬────────┐
│ row 0  │ row 1  │ row 2  │
│ ref    │ ref    │ ref    │
└───┬────┴───┬────┴───┬────┘
    │        │        │
    ▼        ▼        ▼
 [10][20][30]
 [40][50][60]
 [70][80][90]
```

So I should think:

> **A 2D array is an array whose elements are references to other arrays.**

This explains a LOT.

---

# 21. Why Do I Use Two Indexes?

Because:

```java
matrix
```

points to an array of rows.

Then each row points to another array.

So:

```java
matrix[i][j]
```

means:

> First go to row `i`, then go to index `j` inside that row.

Example:

```java
matrix[1][2]
```

First:

```text
row 1
```

Then:

```text
index 2
```

So:

```text
        0    1    2
     ┌────┬────┬────┐
  0  │ 10 │ 20 │ 30 │
     ├────┼────┼────┤
  1  │ 40 │ 50 │ 60 │
     ├────┼────┼────┤
  2  │ 70 │ 80 │ 90 │
     └────┴────┴────┘

matrix[1][2] → 60
```

---

# 22. Creating a 2D Array

```java
int[][] matrix = new int[3][4];
```

I should read this as:

> "Create an array containing 3 rows, and each row contains 4 integers."

Conceptually:

```text
matrix
   │
   ▼
 row references

┌──────────┐
│ row 0 ───┼──► [0][0][0][0]
├──────────┤
│ row 1 ───┼──► [0][0][0][0]
├──────────┤
│ row 2 ───┼──► [0][0][0][0]
└──────────┘
```

Therefore:

```java
matrix.length
```

means:

> How many rows do I have?

Answer:

```text
3
```

And:

```java
matrix[0].length
```

means:

> How many elements are in row 0?

Answer:

```text
4
```

---

# 23. The Cool Part — Jagged Arrays

Because each row is actually its own array, the rows don't have to be the same size.

For example:

```java
int[][] numbers = {
    {10, 20},
    {30, 40, 50},
    {60}
};
```

This is completely valid.

Memory mental model:

```text
numbers
   │
   ├────► [10][20]
   │
   ├────► [30][40][50]
   │
   └────► [60]
```

So:

```java
numbers[0].length → 2
numbers[1].length → 3
numbers[2].length → 1
```

This is called a **jagged array**.

---

# 24. Traversing a 2D Array

This is the standard pattern:

```java
for (int i = 0; i < matrix.length; i++) {

    for (int j = 0; j < matrix[i].length; j++) {

        System.out.println(matrix[i][j]);

    }
}
```

I should think:

```text
i → which row?
j → which element inside that row?
```

So:

```java
matrix[i][j]
```

means:

> Go to row `i`, then go to position `j` inside that row.

---

# 25. Why `matrix[i].length`?

Suppose:

```java
int[][] matrix = {
    {10, 20},
    {30, 40, 50},
    {60}
};
```

If I use:

```java
matrix[0].length
```

everywhere, I am assuming every row has the same length.

But that's not guaranteed.

Instead:

```java
matrix[i].length
```

asks:

> "How long is THIS particular row?"

So this is the safer traversal:

```java
for (int i = 0; i < matrix.length; i++) {

    for (int j = 0; j < matrix[i].length; j++) {

        System.out.print(matrix[i][j] + " ");

    }

    System.out.println();
}
```

---

# 26. 3D Arrays — Don't Let the Syntax Scare Me

I can keep extending the same idea.

```java
int[][][] data;
```

I don't need to memorize some complicated definition.

I just think:

```text
Array
  ↓
arrays
  ↓
arrays
  ↓
values
```

And:

```java
data[x][y][z]
```

means:

> Go through three levels of arrays until I reach the actual value.

The same reference concept is still underneath everything.

---

# 27. The Big Connection

Now I can see something important.

A normal array:

```java
int[] arr
```

means:

```text
reference → array of ints
```

A 2D array:

```java
int[][] arr
```

means:

```text
reference
    ↓
array of references
    ↓
arrays of ints
```

A 3D array:

```java
int[][][] arr
```

means:

```text
reference
    ↓
array of references
    ↓
arrays of references
    ↓
arrays of ints
```

So multidimensional arrays aren't some completely different feature.

They're just **arrays built using the same reference concept again and again.**

---

# 28. My Final Mental Model

If I see:

```java
int[] arr = new int[5];
```

I should immediately think:

```text
Reference
    │
    ▼
Array Object
[0][0][0][0][0]
```

If I see:

```java
int[] b = arr;
```

I should think:

```text
arr ──────┐
          ▼
        ARRAY
          ▲
b ────────┘
```

If I see:

```java
arr[index]
```

I should think:

> "Access one element."

If I see:

```java
int[][] matrix
```

I should think:

```text
matrix
   │
   ▼
array of row references
   │
   ├──► row array
   ├──► row array
   └──► row array
```

If I see:

```java
matrix[i][j]
```

I should think:

> "First choose the row, then choose an element inside that row."

---

# 🔥 What I Actually Need to Remember

I don't need to memorize 50 definitions.

These are the important ideas:

### 1.

> **An array is an object.**

### 2.

> **The array variable is a reference to that object.**

### 3.

> **Array indexes start at 0.**

### 4.

> **Last index = `length - 1`.**

### 5.

> **Array size is fixed after creation.**

### 6.

> **`arr[index]` gives me direct indexed access.**

### 7.

> **`int[] b = a` copies the reference, not the array.**

### 8.

> **Java passes the reference value by value when an array is passed to a method.**

### 9.

> **A 2D array is essentially an array of references to other arrays.**

### 10.

> **Jagged arrays are possible because each row is a separate array.**

---

# 🧠 The One Picture I Want to Remember

```text
                    JAVA ARRAYS
                         │
                         ▼
                ┌────────────────┐
                │ Reference      │
                │ Variable       │
                └───────┬────────┘
                        │
                        ▼
                  Array Object
                ┌───┬───┬───┬───┐
                │10 │20 │30 │40 │
                └───┴───┴───┴───┘
                  0   1   2   3
                        │
                        │
               ┌────────┴────────┐
               │                 │
             arr[2]          arr.length
               │                 │
               ▼                 ▼
              30                 4
```

And for multidimensional arrays:

```text
                    matrix
                       │
                       ▼
              Array of References
                       │
          ┌────────────┼────────────┐
          ▼            ▼            ▼
       Row 0         Row 1        Row 2
          │            │            │
          ▼            ▼            ▼
      [10][20]     [30][40][50]   [60]
```

---

# 🚀 Final Self-Test

Before I move on to DSA, I should be able to answer these **without running code**:

### Q1

What is the difference between:

```java
int[] arr;
```

and:

```java
int[] arr = new int[5];
```

---

### Q2

If:

```java
int[] a = {10, 20, 30};
int[] b = a;
```

how many array objects exist?

---

### Q3

What happens here?

```java
b[0] = 999;
```

What will `a[0]` contain?

---

### Q4

Why doesn't this create a copy?

```java
int[] b = a;
```

---

### Q5

What does this mean?

```java
arr = new int[]{7, 8, 9};
```

Does it change the caller's reference when done inside a method?

---

### Q6

Why does:

```java
matrix[i][j]
```

need two indexes?

---

### Q7

Why is this valid?

```java
int[][] arr = {
    {1, 2},
    {3, 4, 5},
    {6}
};
```

---

### Q8

What's the difference between:

```java
matrix.length
```

and:

```java
matrix[i].length
```

---

# 🏁 My Final Takeaway

> **I don't want to think of an array as just a bunch of values.**
>
> I want to think:
>
> **"I have a reference variable pointing to an array object. That object contains indexed elements. If I copy the reference, I get another way to reach the same object. A multidimensional array simply takes this reference idea one level further by storing references to other arrays."**
>
> Once I understand this, arrays stop being a syntax topic and become a **memory + reference topic**.
>
> And THAT is the understanding I want to carry into DSA.
