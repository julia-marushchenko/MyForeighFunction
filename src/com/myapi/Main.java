/**
 *  Java program to use Java 21 Foreign Function.
 */

package com.myapi;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;

/**
 *  Main class.
 */
public class Main {

    // JVM entry point.
    public static void main(String[] args) throws Throwable {

        // Trying t create a region of memory.
        try (Arena arena = Arena.ofConfined()) {

            // Calling functions outside the JVM.
            final var linker = Linker.nativeLinker();

            // Getting the address of a symbol in a library.
            final var symbolLookup = linker.defaultLookup();

            // Creating memory segments.
            final var memorySegment = symbolLookup.find("strlen").orElseThrow();

            // Creating a function descriptor with return type long and address parameter.
            final var functionDescriptor =
                    FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS);

            // Method handle to call foreign method..
            final var methodHandle = linker.downcallHandle(memorySegment, functionDescriptor);

            // "Hello World" is allocated outside the HEAP memory.
            final var segmentAllocator = arena.allocateFrom("Hello World");

            // Result of calling foreign method.
            final var results = (long) methodHandle.invokeExact(segmentAllocator);

            // Printing the results.
            System.out.println(results);

        }
    }
}