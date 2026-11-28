package com.example.data.repository

import com.example.data.local.ReportRunDao
import com.example.data.local.ReportRunEntity
import com.example.data.local.SessionDao
import com.example.data.local.SessionEntity
import com.example.data.model.ReportReason
import com.example.data.model.TargetInfo
import com.example.data.remote.ReportDispatchResult
import com.example.data.remote.SendCodeResult
import com.example.data.remote.SignInResult
import com.example.data.remote.TelegramGateway
import kotlinx.coroutines.flow.Flow

class BcfRepository(
    private val sessionDao: SessionDao,
    private val reportRunDao: ReportRunDao,
    private val gateway: TelegramGateway
) {
    val sessions: Flow<List<SessionEntity>> = sessionDao.observeAll()
    val recentRuns: Flow<List<ReportRunEntity>> = reportRunDao.observeRecent()

    suspend fun sessionExists(name: String): Boolean {
        return sessionDao.findByName(name.trim()) != null
    }

    suspend fun requestLoginCode(apiId: Int, apiHash: String, phone: String): SendCodeResult {
        return gateway.sendCodeRequest(apiId, apiHash, phone)
    }

    suspend fun completeOtpLogin(
        sessionName: String,
        apiId: Int,
        apiHash: String,
        phone: String,
        phoneCodeHash: String,
        otpCode: String,
        requires2Fa: Boolean
    ): SignInResult {
        val result = gateway.verifyOtp(apiId, apiHash, phone, phoneCodeHash, otpCode, requires2Fa)
        if (result is SignInResult.Authorized) {
            saveAuthorizedSession(sessionName, apiId, apiHash, phone, result, hasTwoFactor = false)
        }
        return result
    }

    suspend fun completeTwoFactorLogin(
        sessionName: String,
        apiId: Int,
        apiHash: String,
        phone: String,
        password: String
    ): SignInResult {
        val result = gateway.verifyTwoFactorPassword(apiId, apiHash, phone, password)
        if (result is SignInResult.Authorized) {
            saveAuthorizedSession(sessionName, apiId, apiHash, phone, result, hasTwoFactor = true)
        }
        return result
    }

    private suspend fun saveAuthorizedSession(
        sessionName: String,
        apiId: Int,
        apiHash: String,
        phone: String,
        authorized: SignInResult.Authorized,
        hasTwoFactor: Boolean
    ) {
        sessionDao.upsert(
            SessionEntity(
                name = sessionName.trim(),
                apiId = apiId,
                apiHash = apiHash.trim(),
                phone = phone.trim(),
                username = authorized.username,
                telegramUserId = authorized.userId,
                isAuthorized = true,
                hasTwoFactor = hasTwoFactor
            )
        )
    }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteById(id)
    }

    suspend fun resolveTarget(target: String, postId: Int?): Result<TargetInfo> {
        return gateway.resolveTargetInfo(target, postId)
    }

    fun buildOfflineTargetPreview(target: String, postId: Int?): TargetInfo {
        return gateway.buildOfflineTargetPreview(target, postId)
    }

    suspend fun dispatchSingleReport(
        session: SessionEntity,
        targetInfo: TargetInfo,
        reason: ReportReason,
        comment: String,
        postId: Int?,
        iterationIndex: Int
    ): ReportDispatchResult {
        return gateway.dispatchReport(session, targetInfo, reason, comment, postId, iterationIndex)
    }

    suspend fun recordReportRun(run: ReportRunEntity) {
        reportRunDao.insert(run)
    }

    suspend fun clearRunHistory() {
        reportRunDao.clearAll()
    }
}
