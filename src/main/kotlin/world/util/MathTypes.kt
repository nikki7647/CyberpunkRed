package world.util

/**
 * A wrapper for an Integer that is guaranteed to be >= 0.
 * Zero-overhead at runtime (JvmInline).
 */
@JvmInline
value class NaturalInt(val value: Int) : Comparable<NaturalInt> {
    init {
        require(value >= 0) { "Value must be at least 0." }
    }

    // Comparable support
    override fun compareTo(other: NaturalInt): Int = value.compareTo(other.value)
    operator fun compareTo(other: Int): Int = value.compareTo(other)

    // Arithmetic operators
    operator fun plus(other: NaturalInt) = NaturalInt(this.value + other.value)
    operator fun plus(other: Int) = NaturalInt(this.value + other)
    
    operator fun minus(other: NaturalInt) = NaturalInt(this.value - other.value)
    operator fun minus(other: Int) = NaturalInt(this.value - other)
    
    operator fun times(other: NaturalInt) = NaturalInt(this.value * other.value)
    operator fun times(other: Int) = NaturalInt(this.value * other)
    
    operator fun div(other: NaturalInt) = NaturalInt(this.value / other.value)
    operator fun div(other: Int) = NaturalInt(this.value / other)

    // Unary operators
    operator fun inc() = NaturalInt(this.value + 1)
    operator fun dec() = NaturalInt(this.value - 1)

    override fun toString(): String = value.toString()
}

/**
 * A wrapper for an Integer that is guaranteed to be > 0.
 * Zero-overhead at runtime (JvmInline).
 */
@JvmInline
value class PositiveInt(val value: Int) : Comparable<PositiveInt> {
    init {
        require(value > 0) { "Value must be greater than 0." }
    }

    // Comparable support
    override fun compareTo(other: PositiveInt): Int = value.compareTo(other.value)
    operator fun compareTo(other: Int): Int = value.compareTo(other)

    // Arithmetic operators
    operator fun plus(other: PositiveInt) = PositiveInt(this.value + other.value)
    operator fun plus(other: Int) = PositiveInt(this.value + other)
    
    operator fun minus(other: PositiveInt) = PositiveInt(this.value - other.value)
    operator fun minus(other: Int) = PositiveInt(this.value - other)
    
    operator fun times(other: PositiveInt) = PositiveInt(this.value * other.value)
    operator fun times(other: Int) = PositiveInt(this.value * other)
    
    operator fun div(other: PositiveInt) = PositiveInt(this.value / other.value)
    operator fun div(other: Int) = PositiveInt(this.value / other)

    // Unary operators
    operator fun inc() = PositiveInt(this.value + 1)
    operator fun dec() = PositiveInt(this.value - 1)

    override fun toString(): String = value.toString()
}
