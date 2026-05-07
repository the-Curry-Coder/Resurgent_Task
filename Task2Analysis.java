/*
 * Task 2 - ConcurrentModificationException analysis
 *
 * Q1. Cause?
 *
 * It happens when you modify a collection while iterating over it (using the
 * standard fail-fast iterators in java.util). ArrayList tracks a modCount
 * field internally, the iterator snapshots it as expectedModCount when it
 * starts, and on every next() call it checks that they still match. If the
 * list was modified through anything other than the iterator's own remove(),
 * modCount changes, the check fails, and you get CME.
 *
 * The name is misleading - this isn't really about threads. Plain
 * single-threaded code that mutates a list inside a for-each loop hits this
 * too, which is what's happening here (everything is on the same
 * http-nio worker thread).
 *
 *
 * Q2. What pattern at line 142 caused this?
 *
 * Stack trace points at ArrayList$Itr.next() so it's almost certainly a
 * for-each loop on a list that's getting modified inside the loop body.
 * Probably something like:
 *
 *     for (Transaction t : transactions) {
 *         if (t.isInvalid()) {
 *             transactions.remove(t);   // mutates while iterating
 *         }
 *     }
 *
 * The for-each is just sugar over Iterator, so calling remove() on the list
 * directly (not on the iterator) bumps modCount and the next next() throws.
 *
 * Why intermittent under load - the bug only fires when the predicate
 * actually matches at least one element. Under low traffic the data may
 * never trigger the remove() branch.
 *
 *
 * Q3. Minimal fix
 *
 * One-liner:
 *
 *     transactions.removeIf(t -> t.isInvalid());
 *
 * Or if removeIf isn't an option for some reason, use the iterator's own
 * remove():
 *
 *     Iterator<Transaction> it = transactions.iterator();
 *     while (it.hasNext()) {
 *         if (it.next().isInvalid()) it.remove();
 *     }
 */
public class Task2Analysis {
}
