package com.sosebel.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ApiResult(val ok: Boolean, val message: String, val json: JSONObject? = null)

class ApiClient(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sosebel_api", Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    var baseUrl: String
        get() = prefs.getString("base_url", "http://10.0.2.2:3000") ?: "http://10.0.2.2:3000"
        set(value) = prefs.edit().putString("base_url", value.trim().trimEnd('/')).apply()

    private var sessionCookie: String?
        get() = prefs.getString("session_cookie", null)
        set(value) {
            prefs.edit().putString("session_cookie", value).apply()
        }

    private var csrfToken: String?
        get() = prefs.getString("csrf_token", null)
        set(value) {
            prefs.edit().putString("csrf_token", value).apply()
        }

    suspend fun login(username: String, password: String): ApiResult =
        withContext(Dispatchers.IO) {
            val body = JSONObject()
                .put("username", username)
                .put("password", password)
            val response = request("/api/auth/login", "POST", body)
            if (response.ok && response.json != null) {
                csrfToken = response.json.optString("csrfToken").ifBlank { null }
            }
            response
        }

    suspend fun me(): ApiResult = get("/api/auth/me")

    suspend fun dashboard(): ApiResult = get("/api/dashboard")

    suspend fun teachers(): ApiResult = get("/api/teachers")

    suspend fun students(): ApiResult = get("/api/students")

    suspend fun finance(): ApiResult = get("/api/finance/records")

    suspend fun audit(): ApiResult = get("/api/audit-events")

    suspend fun employeeProfiles(): ApiResult = get("/api/employee-profiles")

    suspend fun studentProfiles(): ApiResult = get("/api/student-profiles")

    suspend fun inventory(): ApiResult = get("/api/inventory")

    suspend fun teachingJournals(): ApiResult = get("/api/teaching-journals")

    suspend fun announcements(): ApiResult = get("/api/announcements")

    suspend fun archives(): ApiResult = get("/api/archives")

    suspend fun settings(): ApiResult = get("/api/settings")

    suspend fun deletionRequests(): ApiResult = get("/api/deletion-requests")

    suspend fun admissions(): ApiResult = get("/api/admissions")

    suspend fun libraryBooks(): ApiResult = get("/api/library/books")

    suspend fun libraryMembers(): ApiResult = get("/api/library/members")

    suspend fun libraryLoans(): ApiResult = get("/api/library/loans")

    suspend fun healthRecords(): ApiResult = get("/api/health")

    suspend fun extracurricular(): ApiResult = get("/api/extracurricular")

    suspend fun calendar(): ApiResult = get("/api/calendar")

    suspend fun schoolReport(): ApiResult = get("/api/reports/school")

    suspend fun qualityPrograms(): ApiResult = get("/api/quality-programs")

    suspend fun educationAids(): ApiResult = get("/api/education-aids")

    suspend fun facilities(): ApiResult = get("/api/facilities")

    suspend fun reportCards(): ApiResult = get("/api/report-cards")

    suspend fun graduations(): ApiResult = get("/api/graduations")

    suspend fun parentInformations(): ApiResult = get("/api/parent-informations")

    suspend fun complaints(): ApiResult = get("/api/complaints")

    suspend fun schoolAttendance(): ApiResult = get("/api/school-attendance")

    suspend fun help(): ApiResult = get("/api/help")

    suspend fun legalities(): ApiResult = get("/api/legalities")

    suspend fun administrationBooks(): ApiResult = get("/api/administration-books")

    suspend fun officialLetters(): ApiResult = get("/api/official-letters")

    suspend fun curriculum(): ApiResult = get("/api/curriculum")

    suspend fun teacherCoaching(): ApiResult = get("/api/teacher-coaching")

    suspend fun studentDiscipline(): ApiResult = get("/api/student-discipline")

    suspend fun workPrograms(): ApiResult = get("/api/work-programs")

    suspend fun digitalCards(): ApiResult = get("/api/digital-cards")

    suspend fun certificates(): ApiResult = get("/api/certificates")

    suspend fun publicProfile(): ApiResult = get("/api/public-profile")

    suspend fun systemControl(): ApiResult = get("/api/control/system")

    suspend fun statistics(): ApiResult = get("/api/statistics")

    suspend fun annualArchives(): ApiResult = get("/api/annual-archives")

    suspend fun familyProfiles(): ApiResult = get("/api/family-profiles")

    suspend fun childProtection(): ApiResult = get("/api/child-protection")

    suspend fun schoolSafety(): ApiResult = get("/api/school-safety")

    suspend fun offlineSyncStatus(): ApiResult = get("/api/offline-sync/status")

    suspend fun schoolConstructions(): ApiResult = get("/api/school-constructions")

    suspend fun aidManagement(): ApiResult = get("/api/aid-management")

    suspend fun teacherTrainings(): ApiResult = get("/api/teacher-trainings")

    suspend fun learningCommunity(): ApiResult = get("/api/learning-community")

    suspend fun publicSchoolInformation(): ApiResult = get("/api/public-school-information")

    suspend fun onlineSubmissions(): ApiResult = get("/api/online-submissions")

    suspend fun serviceEvaluations(): ApiResult = get("/api/service-evaluations")

    suspend fun internalMessages(): ApiResult = get("/api/internal-messages")

    suspend fun meetings(): ApiResult = get("/api/meetings")

    suspend fun automaticReminders(): ApiResult = get("/api/automatic-reminders")

    suspend fun aiDrafts(): ApiResult = get("/api/ai/drafts")

    suspend fun aiAnalysis(): ApiResult = get("/api/ai/analysis")

    suspend fun performanceEvaluations(): ApiResult = get("/api/performance-evaluations")

    suspend fun attendanceMonitoring(): ApiResult = get("/api/attendance-monitoring")

    suspend fun learningEvaluations(): ApiResult = get("/api/learning-evaluations")

    suspend fun sendInternalMessage(title: String, recipientId: String?, message: String): ApiResult {
        val body = JSONObject()
            .put("title", title)
            .put("recipientId", recipientId)
            .put("conversationType", if (recipientId.isNullOrBlank()) "group" else "private")
            .put("message", message)
        return post("/api/internal-messages", body)
    }

    suspend fun createMeeting(title: String, startAt: String, meetingUrl: String, participants: List<String>, minutes: String, documentation: String): ApiResult {
        val body = JSONObject()
            .put("title", title)
            .put("meetingType", "online")
            .put("meetingUrl", meetingUrl)
            .put("startAt", startAt)
            .put("participants", org.json.JSONArray(participants))
            .put("invitations", participants.joinToString(", "))
            .put("minutes", minutes)
            .put("documentation", documentation)
        return post("/api/meetings", body)
    }

    suspend fun createAutomaticReminder(reminderType: String, title: String, reminderAt: String?, targetRole: String?, message: String): ApiResult {
        val body = JSONObject()
            .put("reminderType", reminderType)
            .put("title", title)
            .put("reminderAt", reminderAt)
            .put("targetRole", targetRole)
            .put("message", message)
            .put("recurring", "none")
            .put("status", "active")
        return post("/api/automatic-reminders", body)
    }

    suspend fun logout(): ApiResult {
        val result = post("/api/auth/logout", JSONObject())
        if (result.ok) {
            sessionCookie = null
            csrfToken = null
        }
        return result
    }

    suspend fun get(path: String): ApiResult = withContext(Dispatchers.IO) {
        request(path, "GET", null)
    }

    suspend fun post(path: String, body: JSONObject): ApiResult = withContext(Dispatchers.IO) {
        request(path, "POST", body)
    }

    private fun request(path: String, method: String, body: JSONObject?): ApiResult {
        val cacheKey = "cache_$method$path"
        val isReadOnly = method == "GET"
        val requestBuilder = Request.Builder()
            .url(baseUrl + path)
            .header("Accept", "application/json")
            .header("Origin", baseUrl)

        sessionCookie?.let { requestBuilder.header("Cookie", it) }
        csrfToken?.let { requestBuilder.header("X-CSRF-Token", it) }

        val requestBody = body?.toString()?.toRequestBody(jsonMediaType)
        requestBuilder.method(method, if (method == "GET") null else requestBody)

        return try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                val text = response.body?.string().orEmpty()
                val json = text.takeIf { it.isNotBlank() }?.let {
                    try {
                        JSONObject(it)
                    } catch (_: Exception) {
                        null
                    }
                }

                if (response.isSuccessful) {
                    val setCookie = response.header("Set-Cookie")
                    if (!setCookie.isNullOrBlank()) {
                        val agapa = setCookie.split(";")
                            .firstOrNull { it.trim().startsWith("agapa_session=") }
                            ?.trim()
                        if (agapa != null) sessionCookie = agapa
                    }
                    if (isReadOnly && text.isNotBlank()) {
                        prefs.edit().putString(cacheKey, text).apply()
                    }
                    ApiResult(true, json?.optString("message")?.ifBlank { "Berhasil" } ?: "Berhasil", json)
                } else {
                    ApiResult(false, json?.optString("error")?.ifBlank { "Permintaan gagal" }
                        ?: "Permintaan gagal (${response.code})", json)
                }
            }
        } catch (error: Exception) {
            if (isReadOnly) {
                prefs.getString(cacheKey, null)?.let { cached ->
                    try {
                        return ApiResult(true, "Data offline", JSONObject(cached))
                    } catch (_: Exception) {
                    }
                }
            } else if (body != null) {
                val queue = prefs.getString("offline_queue", "[]") ?: "[]"
                val items = try { JSONArray(queue) } catch (_: Exception) { JSONArray() }
                items.put(JSONObject().put("path", path).put("body", body).put("method", method))
                prefs.edit().putString("offline_queue", items.toString()).apply()
                return ApiResult(true, "Disimpan sementara dan dikirim saat jaringan tersedia.", null)
            }
            ApiResult(false, "Tidak dapat terhubung ke server: ${error.message}")
        }
    }
}
