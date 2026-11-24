// SPDX-FileCopyrightText: 2026 Mikhail Lopatkin
// SPDX-License-Identifier: 0BSD

package com.example;

import org.checkerframework.checker.nullness.qual.EnsuresNonNull;
import org.checkerframework.checker.nullness.qual.RequiresNonNull;
import org.jspecify.annotations.Nullable;

public class Holder {
    private @Nullable String foo;

    @EnsuresNonNull("foo")
    private void init() {
        foo = "foo";
    }

    @RequiresNonNull("foo")
    private int useFoo() {
        // NullAway: OK, the precondition guarantees `foo` is non-null here.
        // IDEA: "Method invocation 'length' may produce 'NullPointerException'".
        return foo.length();
    }

    public int run() {
        init();
        // NullAway: OK, `init()` ensures `foo` is non-null, so the precondition of `useFoo()` holds.
        return useFoo();
    }

    // Negative controls: uncomment to see that NullAway actually checks the code.

    // public int runWithoutInit() {
    //     // NullAway: error: [NullAway] Expected field foo to be non-null at call site due to @RequiresNonNull annotation on invoked method
    //     return useFoo();
    // }

    // public int useFooWithoutPrecondition() {
    //     // NullAway: error: [NullAway] dereferenced expression 'foo' is @Nullable
    //     return foo.length();
    // }

    static void main() {
        System.out.println("run = " + new Holder().run());
    }
}
