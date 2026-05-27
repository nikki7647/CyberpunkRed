package engine.handler

object HandlerRegistry {

    private val handlers = mutableListOf<InterruptionHandler>()

    /**
     * Initializes all managers and registers them. This solves the 'Lazy Singleton' problem by
     * explicitly touching each object.
     */
    fun init() {
        register(HousingBillingHandler)
        register(LifestyleBillingHandler)
        register(SkillChoiceHandler)
        register(NaturalHealingHandler)
        register(HpHandler)

        println("[System] Interactive handlers initialized and registered.")
    }

    private fun register(handler: InterruptionHandler) {
        handlers.add(handler)
    }

fun getHandlers(): List<InterruptionHandler> {
        return handlers
    }
}
