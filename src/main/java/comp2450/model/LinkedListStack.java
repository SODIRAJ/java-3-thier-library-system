package comp2450.model;

import ca.umanitoba.cs.comp2450.stack.Stack;
import com.google.common.base.Preconditions;

/**
 * A generic stack implementation using a singly linked list.
 * Supports push, pop, peek, size, and empty checks.
 *
 * @param <T> the type of elements stored in the stack
 */
public class LinkedListStack<T> implements Stack<T> {

    /** The top node of the stack (most recently added element). */
    private Node<T> top;

    /** The number of elements currently in the stack. */
    private int size;

    /**
     * Constructs an empty stack.
     */
    public LinkedListStack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * Pushes an item onto the top of the stack.
     *
     * @param item the item to be added
     */
    @Override
    public void push(T item) {
        top = new Node<>(top, item);
        size++;
        validateStackInvariant();
    }

    /**
     * Removes and returns the item at the top of the stack.
     *
     * @return the item removed from the top
     * @throws EmptyStackException if the stack is empty
     */
    @Override
    public T pop() throws EmptyStackException {
        if (isEmpty()) {
            throw new EmptyStackException("The stack is currently empty");
        }
        T data = top.data;
        top = top.next;
        size--;
        validateStackInvariant();
        return data;
    }

    /**
     * Returns the number of elements in the stack.
     *
     * @return the stack size
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Checks whether the stack is empty.
     *
     * @return true if the stack is empty, false otherwise
     */
    @Override
    public boolean isEmpty() {
        return top == null;
    }

    /**
     * Returns the item at the top of the stack without removing it.
     *
     * @return the item at the top
     * @throws EmptyStackException if the stack is empty
     */
    @Override
    public T peek() throws EmptyStackException {
        if (isEmpty()) {
            throw new EmptyStackException("The stack is currently empty");
        }
        validateStackInvariant();
        return top.data;
    }

    /**
     * Internal node class representing each element in the stack.
     *
     * @param <T> the type of data stored in the node
     */
    private static class Node<T> {
        /** Reference to the next node in the stack. */
        private final Node<T> next;

        /** The data stored in this node. */
        private final T data;

        /**
         * Constructs a node with the given next reference and data.
         *
         * @param node the next node
         * @param data the data to store
         */
        public Node(Node<T> node, T data) {
            this.next = node;
            this.data = data;
        }
    }

    /**
     * Validates the internal consistency of the stack.
     * Ensures that the top and size fields match the actual structure.
     *
     * @throws IllegalStateException if the stack structure is invalid
     */
    private void validateStackInvariant() {
        if (size == 0) {
            Preconditions.checkState(top == null, "Stack size is 0 but top is not null.");
        } else {
            Preconditions.checkState(top != null, "Stack size is positive but top is null.");
        }

        int count = 0;
        Node<T> current = top;
        while (current != null) {
            Preconditions.checkNotNull(current.data, "The data can't be null.");
            count++;
            current = current.next;
        }

        Preconditions.checkState(count == size, "Stack size mismatch: expected " + size + ", found " + count);
    }
}
