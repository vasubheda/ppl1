/**
 * Entity is interface that lets us combine d with this (plus) or remove d from this (minus)
 *
 * @param <D> the type of element d
 * @param <E> the type of result and of this
 */

// Invariant/contract: plus and minus do not modify d or this, the result depends only on d and this
public interface Entity<D, E> {
    // Postcondition: returns an object in which d is combined with this, if d cant be combined then return this itself
    E plus(D d);

    // Postcondition: returns an object in which d is removed from this, if d cant be removed then return this itself
    E minus(D d);
}