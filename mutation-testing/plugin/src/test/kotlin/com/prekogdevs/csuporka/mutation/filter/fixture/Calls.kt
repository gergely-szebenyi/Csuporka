package com.prekogdevs.csuporka.mutation.filter.fixture

/** Marks a piece of code with a text the tests look for in the bytecode. */
fun run(mark: String) = check(mark.isNotEmpty())

fun later(block: () -> Unit) = block()

fun suspending(block: suspend () -> Unit) = check(block.toString().isNotEmpty())
