package com.example.unipool.trip

import android.util.Log
import com.example.unipool.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URLEncoder

// Address search and driving routes from Google Maps Platform.
// Needs the Geocoding API and Routes API enabled for MAPS_API_KEY.
object RouteService {
    private const val TAG = "RouteService"
    private val apiKey get() = BuildConfig.MAPS_API_KEY

    private val json = Json { ignoreUnknownKeys = true }

    private val client = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 12_000
            connectTimeoutMillis = 8_000
            socketTimeoutMillis = 12_000
        }
    }

    suspend fun geocode(query: String): GeoCoord? {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || apiKey.isBlank()) return null
        return try {
            val encoded = URLEncoder.encode(trimmed, Charsets.UTF_8.name())
            val url = "https://maps.googleapis.com/maps/api/geocode/json" +
                    "?address=$encoded&components=country:KE&key=$apiKey"
            val root = json.parseToJsonElement(client.get(url).bodyAsText()).jsonObject
            val status = root["status"]?.jsonPrimitive?.content
            if (status != "OK") {
                Log.e(TAG, "geocode status $status: ${root["error_message"]}")
                return null
            }
            val location = root["results"]!!.jsonArray.first().jsonObject["geometry"]!!
                .jsonObject["location"]!!.jsonObject
            GeoCoord(
                latitude = location["lat"]!!.jsonPrimitive.double,
                longitude = location["lng"]!!.jsonPrimitive.double
            )
        } catch (e: Exception) {
            Log.e(TAG, "geocode failed", e)
            null
        }
    }

    suspend fun route(waypoints: List<GeoCoord>): RouteEstimate? {
        if (waypoints.size < 2) return null
        return fetchGoogleRoute(waypoints) ?: fallbackRoute(waypoints)
    }

    private fun waypoint(point: GeoCoord): JsonObject = buildJsonObject {
        put("location", buildJsonObject {
            put("latLng", buildJsonObject {
                put("latitude", point.latitude)
                put("longitude", point.longitude)
            })
        })
    }

    private suspend fun fetchGoogleRoute(waypoints: List<GeoCoord>): RouteEstimate? {
        if (apiKey.isBlank()) return null
        return try {
            val body = buildJsonObject {
                put("origin", waypoint(waypoints.first()))
                put("destination", waypoint(waypoints.last()))
                if (waypoints.size > 2) {
                    put("intermediates", buildJsonArray {
                        waypoints.subList(1, waypoints.lastIndex).forEach { add(waypoint(it)) }
                    })
                }
                put("travelMode", "DRIVE")
                put("routingPreference", "TRAFFIC_AWARE")
            }
            val response = client.post("https://routes.googleapis.com/directions/v2:computeRoutes") {
                header("X-Goog-Api-Key", apiKey)
                header(
                    "X-Goog-FieldMask",
                    "routes.distanceMeters,routes.duration,routes.polyline.encodedPolyline"
                )
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }.bodyAsText()
            val root = json.parseToJsonElement(response).jsonObject
            val routes = root["routes"]?.jsonArray
            if (routes.isNullOrEmpty()) {
                Log.e(TAG, "Routes API returned no route: $response")
                return null
            }
            val route = routes.first().jsonObject
            val meters = route["distanceMeters"]?.jsonPrimitive?.int ?: 0
            // Duration comes back like "754s"
            val seconds = route["duration"]?.jsonPrimitive?.content
                ?.removeSuffix("s")?.toDoubleOrNull() ?: 0.0
            val encoded = route["polyline"]?.jsonObject?.get("encodedPolyline")
                ?.jsonPrimitive?.content.orEmpty()
            RouteEstimate(
                distanceKm = meters / 1000.0,
                durationMin = (seconds / 60.0).toInt().coerceAtLeast(1),
                points = Polyline.decode(encoded).ifEmpty { waypoints }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Routes API failed, using straight-line estimate", e)
            null
        }
    }

    private fun fallbackRoute(waypoints: List<GeoCoord>): RouteEstimate {
        var km = 0.0
        for (i in 0 until waypoints.lastIndex) {
            km += GeoMath.haversineKm(
                waypoints[i].latitude,
                waypoints[i].longitude,
                waypoints[i + 1].latitude,
                waypoints[i + 1].longitude
            )
        }
        return RouteEstimate(
            distanceKm = km,
            durationMin = GeoMath.etaMinutes(km),
            points = waypoints
        )
    }
}
