package id.tilas.demo

/**
 * The pixel motif behind a kecamatan's Album card: seven families by the area's character (FigCraft
 * "06 Motif Album"). [tile] is one repeat ('#' ink, 'o' half ink, '.' empty); [accent] tints it.
 * No places of worship or figures, per the cultural guardrails.
 */
enum class RegionMotif(val accent: Long, val kecamatan: Set<String>, val tile: List<String>) {
    PELABUHAN(0xFF3E6A8A, setOf("pabean-cantian", "krembangan", "semampir"), listOf(
        ".....##.....",
        "....#..#....",
        ".....##.....",
        "...######...",
        ".....##.....",
        ".....##.....",
        ".....##.....",
        ".#...##...#.",
        ".##..##..##.",
        "..##.##.##..",
        "...######...",
        "....####....")),
    KOTA_LAMA(0xFFA23A35, setOf("genteng", "bubutan", "tegalsari", "simokerto", "sawahan"), listOf(
        "#....##....#",
        ".#..#..#..#.",
        "..##....##..",
        "..#..##..#..",
        ".#..#..#..#.",
        "#..#.##.#..#",
        "#..#.##.#..#",
        ".#..#..#..#.",
        "..#..##..#..",
        "..##....##..",
        ".#..#..#..#.",
        "#....##....#")),
    PESISIR(0xFF2F7F86, setOf("kenjeran", "bulak", "gunung-anyar", "rungkut", "asemrowo"), listOf(
        ".....#......",
        ".....##.....",
        ".....###....",
        ".....####...",
        ".....#####..",
        "..#########.",
        "...#######..",
        "............",
        ".##...##...#",
        "#..#.#..#.#.",
        "....#....#..",
        "............")),
    KAMPUS(0xFF41538A, setOf("sukolilo", "mulyorejo", "gubeng"), listOf(
        ".......#.......",
        ".....#####.....",
        "...#########...",
        ".#############.",
        "...#########.#.",
        ".....#####...#.",
        "....#.....#..#.",
        "....#######.###",
        "....#######.###",
        "...............")),
    BARAT(0xFF8A6A3E, setOf("benowo", "pakal", "tandes", "sukomanunggal"), listOf(
        "..##..o.....",
        "..##.o.o....",
        "..##........",
        ".####.......",
        ".####.......",
        "############",
        "#..#..#..#..",
        "############",
        "............",
        "#.#.#.#.#.#.",
        "############",
        "#.#.#.#.#.#.")),
    HIJAU(0xFF416A5E, setOf("lakarsantri", "sambikerep", "wiyung", "karang-pilang", "dukuh-pakis", "gayungan"), listOf(
        "....##......",
        "...####.....",
        "..######....",
        "..##.###....",
        "...#.##.....",
        "....#.......",
        "....#...##..",
        "...#...####.",
        "..#...######",
        ".......##.##",
        "........#...",
        ".......#....")),
    SUNGAI(0xFF3F7A6A, setOf("wonokromo", "jambangan", "wonocolo", "tenggilis-mejoyo", "tambaksari"), listOf(
        ".....##.....",
        "....####....",
        "...######...",
        "..########..",
        "...#....#...",
        "...#.##.#...",
        "...#.##.#...",
        "............",
        ".##..##..##.",
        "#..##..##..#",
        "............",
        "............"));

    companion object {
        private val byKecamatan = entries.flatMap { m -> m.kecamatan.map { it to m } }.toMap()
        /** A kecamatan outside the table (a future catalog) gets the city-centre tiles rather than a crash. */
        fun of(kecamatanId: String) = byKecamatan[kecamatanId] ?: KOTA_LAMA
    }
}
