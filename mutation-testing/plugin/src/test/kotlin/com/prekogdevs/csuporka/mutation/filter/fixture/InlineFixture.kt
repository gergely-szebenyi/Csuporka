@file:Suppress("NOTHING_TO_INLINE", "UnusedReceiverParameter")

package com.prekogdevs.csuporka.mutation.filter.fixture

inline fun repeated(block: () -> Unit) {
    run("#inline")
    block()
}

fun repeated(times: Int) = run("#overload of inline $times")

inline fun <reified T> named() = run("#reified ${T::class}")

suspend inline fun waiting(crossinline block: () -> Unit) {
    run("#suspend inline")
    suspending {
        run("#suspend lambda in inline")
        block()
    }
}

object Tools {
    inline fun String.shouted() = run("#inline member")

    fun quiet() = later { run("#plain member") }
}
