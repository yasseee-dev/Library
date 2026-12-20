import net.yasseee.library.core.Result
import net.yasseee.library.events.api.EventListener
import net.yasseee.library.events.api.EventManager
import net.yasseee.library.events.type.SampleEvent

fun main() {
    val listener = EventListener<SampleEvent> {
        event -> println("EVENT FIRED!!!")
    }
    EventManager.MANAGER.subscribe(SampleEvent::class, listener)
    EventManager.MANAGER.fire(SampleEvent(Result(Result.State.SUCCESS, "Sample Event Success")))
}