package foodies.domain.food

enum class Fodmap { OLIGOSACCHARIDES, FRUCTOSE, LACTOSE, POLYOLS }

typealias FodmapLimits = Map<Fodmap, Amount>
