package com.example.unipool.trip

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLEncoder

object RouteService {
    private const val TAG = "RouteService"
    private const val USER_AGENT = "UnipoolStudentRides/1.0"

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
        if (trimmed.isEmpty()) return null
        return try {
            val encoded = URLEncoder.encode(trimmed, Charsets.UTF_8.name())
            val url =
                "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=1&countrycodes=ke"
            val body = client.get(url) {
                header("User-Agent", USER_AGENT)
            }.bodyAsText()
            val array = json.parseToJsonElement(body).jsonArray
            if (array.isEmpty()) return null
            val first = array.first().jsonObject
            GeoCoord(
                latitude = first["lat"]!!.jsonPrimitive.double,
                longitude = first["lon"]!!.jsonPrimitive.double
            )
        } catch (e: Exception) {
            Log.e(TAG, "geocode failed", e)
            null
        }
    }

    suspend fun route(waypoints: List<GeoCoord>): RouteEstimate? {
        if (waypoints.size < 2) return null
        val osrm = fetchOsrm(waypoints)
        if (osrm != null) return osrm
        return fallbackRoute(waypoints)
    }

    private suspend fun fetchOsrm(waypoints: List<GeoCoord>): RouteEstimate? {
        return try {
            val path = waypoints.joinToString(";") { "${it.longitude},${it.latitude}" }
            val url =
                "https://router.project-osrm.org/route/v1/driving/$path?overview=full&geometries=geojson"
            val body = client.get(url) {
                header("User-Agent", USER_AGENT)
            }.bodyAsText()
            val root = json.parseToJsonElement(body).jsonObject
            if (root["code"]?.jsonPrimitive?.content != "Ok") return null
            val route = root["routes"]!!.jsonArray.first().jsonObject
            val meters = route["distance"]!!.jsonPrimitive.double
            val seconds = route["duration"]!!.jsonPrimitive.double
            val coords = route["geometry"]!!.jsonObject["coordinates"]!!.jsonArray
            val points = coords.map { pair ->
                val lonLat = pair.jsonArray
                GeoCoord(
                    latitude = lonLat[1].jsonPrimitive.double,
                    longitude = lonLat[0].jsonPrimitive.double
                )
            }
            RouteEstimate(
                distanceKm = meters / 1000.0,
                durationMin = (seconds / 60.0).toInt().coerceAtLeast(1),
                points = points
            )
        } catch (e: Exception) {
            Log.e(TAG, "OSRM failed, using fallback", e)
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
