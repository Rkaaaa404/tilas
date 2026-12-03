package id.tilas.demo

/**
 * How a kecamatan reads on the map. Fogged areas are a clear grey veil with a solid ink border; unlocked areas get a
 * light green wash and a thick green border with a paper halo, so the player can tell at a glance what is open.
 */
data class RegionLook(val fill: String, val fillOpacity: Float, val line: String, val lineWidth: Float, val dashed: Boolean) {
    companion object {
        val FOGGED = RegionLook(fill = "#5E6E78", fillOpacity = .42f, line = "#20333D", lineWidth = 1.6f, dashed = true)
        val UNLOCKED = RegionLook(fill = "#49766B", fillOpacity = .12f, line = "#2F6B5C", lineWidth = 3.5f, dashed = false)
        const val HALO_WIDTH = 7f
    }
}
