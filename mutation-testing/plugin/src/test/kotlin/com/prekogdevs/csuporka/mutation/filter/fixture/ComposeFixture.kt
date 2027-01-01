package com.prekogdevs.csuporka.mutation.filter.fixture

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@JvmInline
value class Width(val value: Int)

@Composable
fun Greeting() {
    run("#composable")
    later { later { run("#lambda in composable") } }
    fun greet() {
        run("#local function in composable")
        later { run("#lambda in local function") }
    }
    greet()
    suspending { run("#suspend lambda in composable") }
    object : Runnable {
        override fun run() {
            run("#object in composable")
            suspending { run("#suspend lambda in object") }
        }
    }.run()
}

fun Greeting(name: String) = run("#overload of composable $name")

fun GreetingText() = later { run("#longer name") }

@Composable
fun Sized(width: Width) = later { run("#lambda with value class parameter ${width.value}") }

fun Modifier.padded(): Modifier {
    later { run("#lambda in modifier") }
    return this
}

fun measure(modifier: Modifier) = run("#takes a modifier $modifier")

class Plain {
    fun load() {
        suspending { run("#suspend lambda in plain function") }
        later { run("#lambda in plain function") }
    }
}
