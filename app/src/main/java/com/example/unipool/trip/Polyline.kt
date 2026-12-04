package com.example.unipool.trip

// Decodes Google's encoded polyline format into map points.
// https://developers.google.com/maps/documentation/utilities/polylinealgorithm
object Polyline {
    fun decode(encoded: String): List<GeoCoord> {
        val points = mutableListOf<GeoCoord>()
        var index = 0
        var lat = 0
        var lng = 0
        while (index < encoded.length) {
            var result = 0
            var shift = 0
            var b: Int
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20 && index < encoded.length)
            lat += if (result and 1 != 0) (result shr 1).inv() else result shr 1

            result = 0
            shift = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20 && index < encoded.length)
            lng += if (result and 1 != 0) (result shr 1).inv() else result shr 1

            points += GeoCoord(lat / 1e5, lng / 1e5)
        }
        return points
    }
}
