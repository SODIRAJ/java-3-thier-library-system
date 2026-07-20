package comp2450.model;

import ca.umanitoba.cs.comp2450.stack.Stack;
import comp2450.UI.OutputTools;
import comp2450.logic.TestResults;


public class StackTest {
    // Global counters to track total test results
    private static int successes = 0;
    private static int failures = 0;

    /**
     * Entry point to run all stack tests.
     * Creates a new LinkedListStack and executes test suite.
     *
     * @return TestResults object containing number of successes and failures
     */
    public static TestResults runTest() {
        runAllTests(new LinkedListStack<>());

        return new TestResults(successes, failures);
    }

    /**
     * Runs all defined test cases on the provided stack.
     *
     * @param s the stack instance to test
     */
    private static void runAllTests(Stack<Integer> s) {
        System.out.println("\n=== Testing " + "MyStack" + " ===");

        testPopEmpty(s);
        testPeekEmpty(s);
        testPushPopOrder(s);
        testPeekStable(s);
        testSize(s);
        testIsEmpty(s);
    }

    /**
     * Test that pop() on an empty stack throws EmptyStackException.
     */
    private static void testPopEmpty(Stack<Integer> s) {
        try {
            s.pop();
            fail("Pop on empty stack did not throw EmptyStackException.");
        } catch (Stack.EmptyStackException e) {
            pass("Pop on empty stack correctly threw EmptyStackException.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            fail("Unexpected exception type thrown on empty pop.");
        }
    }

    /**
     * Test that peek() on an empty stack throws EmptyStackException.
     */
    private static void testPeekEmpty(Stack<Integer> s) {
        try {
            s.peek();
            fail("Peek on empty stack did not throw EmptyStackException.");
        } catch (Stack.EmptyStackException e) {
            pass("Peek on empty stack correctly threw EmptyStackException.");
        } catch (Exception e) {
            fail("Unexpected exception type thrown on empty peek.");
        }
    }

    /**
     * Test that push() and pop() preserve LIFO order.
     */
    private static void testPushPopOrder(Stack<Integer> s) {
        try {
            s.push(1);
            s.push(2);
            int pop1 = s.pop();
            int pop2 = s.pop();
            if (pop1 == 2 && pop2 == 1) {
                pass("LIFO order correct.");
            } else {
                fail("LIFO order violated. Got " + pop1 + ", " + pop2);
            }
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * Test that peek() is stable (does not remove elements).
     */
    private static void testPeekStable(Stack<Integer> s) {
        try {
            s = resetStack();
            s.push(42);
            int peek1 = s.peek();
            int peek2 = s.peek();
            if (peek1 == 42 && peek2 == 42) {
                pass("Peek is stable and did not remove element.");
            } else {
                fail("Peek did not behave correctly. Got " + peek1 + " and " + peek2);
            }
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * Test that size() reflects pushes and pops correctly.
     */
    private static void testSize(Stack<Integer> s) {
        try {
            s = resetStack();
            s.push(10);
            s.push(20);
            if (s.size() != 2) {
                fail("Size incorrect after adding 2 data. Got " + s.size());
            }
            if (s.size() == 2) {
                pass("Size correct after push.");
            }
            s.pop();
            if (s.size() != 1) {
                fail("Size incorrect after removing one data. Got " + s.size());
            }
            if (s.size() == 1) {
                pass("Size correct after pop.");
            }
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * Test that isEmpty() works correctly on new, after push, and after pop.
     */
    private static void testIsEmpty(Stack<Integer> s) {
        try {
            s = resetStack();
            if (!s.isEmpty()) {
                fail("New stack should be empty.");
            }
            s.push(99);
            if (s.isEmpty()) {
                fail("Stack should not be empty after push.");
            }
            s.pop();
            if (!s.isEmpty()) {
                fail("Stack should be empty again after popping all elements.");
            }
            pass("isEmpty() correct.");
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * Utility method to reset stack to a new LinkedListStack.
     *
     * @return a new empty LinkedListStack
     */
    private static Stack<Integer> resetStack() {
        try {
            return new LinkedListStack<>();
        } catch (Exception e) {
            throw new RuntimeException("Could not reset stack", e);
        }
    }

    /**
     * Marks a test as passed and increments success counter.
     *
     * @param msg message describing the test result
     */
    private static void pass(String msg) {
        successes++;
        OutputTools.green("PASS [" + "MyStack" + "]: " + msg);
    }

    /**
     * Marks a test as failed and increments failure counter.
     *
     * @param msg message describing the test result
     */
    private static void fail(String msg) {
        failures++;
        OutputTools.red("FAIL [" + "MyStack" + "]: " + msg);
    }
}
