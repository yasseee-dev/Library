package net.yasseee.library.events.api

fun interface EventListener<in E: Event> {

    fun onEvent(event: E)

}