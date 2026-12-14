package al.expresso.core.model

enum class TransportType(val displayName: String, val baseFareLek: Int, val letter: Char) {
    BUS("Bus", 40, 'B'),
    METRO("Metro", 50, 'M'),
    TRAIN("Train", 150, 'T'),
}
