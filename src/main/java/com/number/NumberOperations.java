
package com.number;

public class NumberOperations {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int findSquare(int number) {
        return number * number;
    }

    public static void main(String[] args) {

        NumberOperations operations =
            new NumberOperations();

        int a = 10;
        int b = 5;

        System.out.println("Number Operations Calculator");
        System.out.println("First Number: " + a);
        System.out.println("Second Number: " + b);

        System.out.println("Addition: " + operations.add(a, b));
        System.out.println("Subtraction: " + operations.subtract(a, b));
        System.out.println("Multiplication: " + operations.multiply(a, b));
        System.out.println("Square of First Number: " + operations.findSquare(a));
    }
}
