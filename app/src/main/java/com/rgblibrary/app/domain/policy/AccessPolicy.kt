package com.rgblibrary.app.domain.policy

import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.Entitlement
import com.rgblibrary.app.domain.model.EntitlementStatus

enum class AccessDenyReason {
    OK,
    REQUIRES_SUBSCRIPTION,
    SUBSCRIPTION_EXPIRED,
}

data class AccessDecision(
    val allowed: Boolean,
    val canDownload: Boolean,
    val reason: AccessDenyReason,
    val tier: AccessTier,
    val isPublicTier: Boolean,
)

object AccessPolicy {
    private val publicTiers = setOf(
        AccessTier.FREE_INTRO,
        AccessTier.SAMPLE,
        AccessTier.FREE_CHAPTER,
    )

    fun evaluate(tier: AccessTier, entitlement: Entitlement?): AccessDecision {
        val isPublic = tier in publicTiers
        if (isPublic) {
            return AccessDecision(
                allowed = true,
                canDownload = true,
                reason = AccessDenyReason.OK,
                tier = tier,
                isPublicTier = true,
            )
        }
        if (entitlement == null || entitlement.status == EntitlementStatus.NONE) {
            return AccessDecision(
                allowed = false,
                canDownload = false,
                reason = AccessDenyReason.REQUIRES_SUBSCRIPTION,
                tier = tier,
                isPublicTier = false,
            )
        }
        if (entitlement.status == EntitlementStatus.EXPIRED || entitlement.status == EntitlementStatus.CANCELLED) {
            return AccessDecision(
                allowed = false,
                canDownload = false,
                reason = AccessDenyReason.SUBSCRIPTION_EXPIRED,
                tier = tier,
                isPublicTier = false,
            )
        }
        return AccessDecision(
            allowed = true,
            canDownload = true,
            reason = AccessDenyReason.OK,
            tier = tier,
            isPublicTier = false,
        )
    }
}
