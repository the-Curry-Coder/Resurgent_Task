# Task 2 - ConcurrentModificationException

## Q1. Cause

It happens when you modify a collection while iterating over it (using the standard fail-fast iterators in `java.util`). `ArrayList` tracks a `modCount` field internally; the iterator snapshots it as `expectedModCount` when it's created, and on every `next()` call it checks that they still match. If the list was modified through anything other than the iterator's own `remove()`, `modCount` changes, the check fails, and you get CME.

The name is a bit misleading - this isn't really about threads. Plain single-threaded code that mutates a list inside a `for-each` loop hits this too, which is what's happening here (everything's on the same `http-nio` worker thread).

## Q2. The pattern at line 142

Stack trace points at `ArrayList$Itr.next()`, so almost certainly a `for-each` over a list that gets modified inside the loop body. Probably:

```java
for (Transaction t : transactions) {
    if (t.isInvalid()) {
        transactions.remove(t);   // mutates while iterating
    }
}
```

`for-each` is just sugar over `Iterator`, so calling `remove()` on the list directly (not on the iterator) bumps `modCount` and the next `next()` blows up.

Why intermittent under load - the bug only fires when the predicate actually matches. Under low traffic the data may never trigger the `remove()` branch.

## Q3. Minimal fix

```java
transactions.removeIf(t -> t.isInvalid());
```

If `removeIf` isn't preferred, use the iterator's own `remove()`:

```java
Iterator<Transaction> it = transactions.iterator();
while (it.hasNext()) {
    if (it.next().isInvalid()) it.remove();
}
```
