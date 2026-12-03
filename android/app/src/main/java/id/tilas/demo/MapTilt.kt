package id.tilas.demo

/** Zoom drives the camera pitch, Pokémon GO style: far out reads as 2.5D (20°), close in as full 3D (60°). */
object MapTilt {
    const val MIN = 20.0
    const val MAX = 60.0
    /** 12 → 20°, 14 → 40°, ≥16 → 60°, linear in between. */
    fun forZoom(zoom: Double) = (MIN + (zoom - 12.0) * 10.0).coerceIn(MIN, MAX)
}
