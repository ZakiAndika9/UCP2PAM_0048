package com.example.ucp2pam.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Protocol values and JSON keys are API contracts, not UI resources. */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String?,
    val harga: Long,
    val status: String
)

class ApiException(val statusCode: Int) : Exception()

interface TernakRepository {
    suspend fun login(email: String, password: String)
    suspend fun register(username: String, email: String, password: String)
    suspend fun getHewan(): List<Hewan>
    suspend fun getHewan(id: Int): Hewan
    suspend fun saveHewan(hewan: Hewan, creating: Boolean)
    suspend fun deleteHewan(id: Int)
    fun logout()
}

class NetworkTernakRepository(private val baseUrl: String) : TernakRepository {
    @Volatile private var token: String? = null

    override suspend fun login(email: String, password: String) {
        val response = request("auth/login", JSONObject().apply {
            put("email", email)
            put("password", password)
        })
        token = response.getString("token").also { require(it.isNotBlank()) }
    }

    override suspend fun register(username: String, email: String, password: String) {
        request("auth/register", JSONObject().apply {
            put("username", username)
            put("email", email)
            put("password", password)
        })
    }

    override suspend fun getHewan(): List<Hewan> {
        val data = request("hewan/").getJSONArray("data")
        return List(data.length()) { index ->
            parseHewan(data.getJSONObject(index))
        }
    }

    override suspend fun getHewan(id: Int): Hewan =
        parseHewan(request("hewan/$id").getJSONObject("data"))

    override suspend fun saveHewan(hewan: Hewan, creating: Boolean) {
        val body = JSONObject().apply {
            put("nama", hewan.nama)
            put("jenis", hewan.jenis)
            put("tanggal_lahir", hewan.tanggalLahir ?: JSONObject.NULL)
            put("harga", hewan.harga)
            put("status", hewan.status)
        }
        request(if (creating) "hewan/" else "hewan/${hewan.id}", body,
            if (creating) "POST" else "PUT")
    }

    override suspend fun deleteHewan(id: Int) {
        request("hewan/$id", method = "DELETE")
    }

    private fun parseHewan(item: JSONObject) = Hewan(
        id = item.getInt("id"), nama = item.getString("nama"),
        jenis = item.getString("jenis"),
        tanggalLahir = if (item.isNull("tanggal_lahir")) null else item.getString("tanggal_lahir"),
        harga = item.getLong("harga"), status = item.getString("status")
    )

    override fun logout() { token = null }

    private suspend fun request(
        path: String, body: JSONObject? = null,
        method: String = if (body == null) "GET" else "POST"
    ): JSONObject =
        withContext(Dispatchers.IO) {
            val sessionToken = token
            if (path.startsWith("hewan/") && sessionToken == null) throw ApiException(401)
            val connection = URL(baseUrl.trimEnd('/') + "/" + path)
                .openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 15_000
                connection.readTimeout = 15_000
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("Accept", "application/json")
                connection.requestMethod = method
                if (path.startsWith("hewan/")) {
                    connection.setRequestProperty("Authorization", "Bearer $sessionToken")
                }
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
                val status = connection.responseCode
                if (status !in 200..299) throw ApiException(status)
                connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                    JSONObject(it.readText())
                }
            } finally {
                connection.disconnect()
            }
        }
}
