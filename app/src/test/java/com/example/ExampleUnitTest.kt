package com.example

import com.example.data.model.AccountStatus
import com.example.data.model.NotificationType
import com.example.data.model.TournamentCategory
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionType
import com.example.util.AuthValidation
import com.example.util.PointsCalculator
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class ExampleUnitTest {

    @Test
    fun calculateMatchPoints_followsPlacementAndKillFormula() {
        assertEquals(49L, PointsCalculator.calculateMatchPoints(placement = 1, kills = 6))
        assertEquals(30L, PointsCalculator.calculateMatchPoints(placement = 2, kills = 3))
        assertEquals(6L, PointsCalculator.calculateMatchPoints(placement = 8, kills = 0))
        assertEquals(2L, PointsCalculator.calculateMatchPoints(placement = 15, kills = -2))
    }

    @Test
    fun calculateRecommendedCoins_staysWithinNonMonetaryBounds() {
        val topCoins = PointsCalculator.calculateRecommendedCoins(placement = 1, kills = 5, baseRewardCoins = 200L)
        assertEquals(100L, topCoins)
        val minCoins = PointsCalculator.calculateRecommendedCoins(placement = 20, kills = 0, baseRewardCoins = 0L)
        assertEquals(10L, minCoins)
    }

    @Test
    fun dailyCooldown_respects20HourServerRule() {
        val now = 1_700_000_000_000L
        assertTrue(PointsCalculator.isDailyClaimAvailable(null, now))

        val nineteenHoursAgo = Timestamp(Date(now - 19L * 3600L * 1000L))
        assertFalse(PointsCalculator.isDailyClaimAvailable(nineteenHoursAgo, now))

        val twentyOneHoursAgo = Timestamp(Date(now - 21L * 3600L * 1000L))
        assertTrue(PointsCalculator.isDailyClaimAvailable(twentyOneHoursAgo, now))
    }

    @Test
    fun freeFireUidValidation_acceptsDigitsOnlyBetween5And16() {
        assertTrue(PointsCalculator.isValidFreeFireUid("1827364590"))
        assertTrue(PointsCalculator.isValidFreeFireUid(" 12345 "))
        assertFalse(PointsCalculator.isValidFreeFireUid("1234"))
        assertFalse(PointsCalculator.isValidFreeFireUid("1827ABC90"))
        assertFalse(PointsCalculator.isValidFreeFireUid(""))
    }

    @Test
    fun referralCodeGeneration_formatsValidLengthAndPrefix() {
        val code = PointsCalculator.generateReferralCode("uid_alpha_9821", "Shadow Wolf")
        assertTrue(code.startsWith("AXSHAD"))
        assertTrue(code.length in 6..12)
    }

    @Test
    fun enums_handleUnknownValuesGracefully() {
        assertEquals(TournamentCategory.FULL_MAP_SOLO, TournamentCategory.fromRaw("UNKNOWN_CAT"))
        assertEquals(TournamentStatus.UPCOMING, TournamentStatus.fromRaw("UNKNOWN_STATUS"))
        assertEquals(AccountStatus.ACTIVE, AccountStatus.fromRaw("UNKNOWN"))
        assertEquals(TransactionType.ACHIEVEMENT, TransactionType.fromRaw(null))
        assertEquals(NotificationType.ANNOUNCEMENT, NotificationType.fromRaw("BAD"))
    }

    @Test
    fun emailLoginValidation_checksEmailAndPasswordLength() {
        assertNull(AuthValidation.validateEmailLogin("striker@arenax24.app", "secret123"))
        assertNotNull(AuthValidation.validateEmailLogin("", "secret123"))
        assertNotNull(AuthValidation.validateEmailLogin("not-an-email", "secret123"))
        assertNotNull(AuthValidation.validateEmailLogin("striker@arenax24.app", ""))
        assertNotNull(AuthValidation.validateEmailLogin("striker@arenax24.app", "12345"))
    }

    @Test
    fun emailRegistrationValidation_enforcesConfirmPasswordAndName() {
        assertNull(
            AuthValidation.validateEmailRegistration(
                fullName = "Nova Striker",
                email = "nova@arenax24.app",
                password = "password123",
                confirmPassword = "password123"
            )
        )
        assertNotNull(
            AuthValidation.validateEmailRegistration(
                fullName = "A",
                email = "nova@arenax24.app",
                password = "password123",
                confirmPassword = "password123"
            )
        )
        assertNotNull(
            AuthValidation.validateEmailRegistration(
                fullName = "Nova Striker",
                email = "nova@arenax24.app",
                password = "password123",
                confirmPassword = "password999"
            )
        )
        assertTrue(
            AuthValidation.friendlyFirebaseAuthError(IllegalStateException("CONFIGURATION_NOT_FOUND"))
                .contains("Firebase Console", ignoreCase = true)
        )
    }
}
